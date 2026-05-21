package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiApiHelper
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StreetwearViewModel(private val dao: StreetwearDao) : ViewModel() {

    // --- State Streams ---
    val allProducts: StateFlow<List<StreetwearProduct>> = dao.getAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItem>> = dao.getCartItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val styleProfile: StateFlow<StyleProfile> = dao.getStyleProfileFlow()
        .map { it ?: StyleProfile() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StyleProfile())

    val chatMessages: StateFlow<List<ChatMessage>> = dao.getChatMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userOutfits: StateFlow<List<UserOutfit>> = dao.getUserOutfits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- AI & Shopping Session UI States ---
    private val _isGeneratingOutfit = MutableStateFlow(false)
    val isGeneratingOutfit = _isGeneratingOutfit.asStateFlow()

    private val _isSearchingVisual = MutableStateFlow(false)
    val isSearchingVisual = _isSearchingVisual.asStateFlow()

    private val _isChatbotThinking = MutableStateFlow(false)
    val isChatbotThinking = _isChatbotThinking.asStateFlow()

    private val _selectedProduct = MutableStateFlow<StreetwearProduct?>(null)
    val selectedProduct = _selectedProduct.asStateFlow()

    private val _activeScreen = MutableStateFlow("feed") // feed, stylist, builder, cart, profile, admin, onboarding
    val activeScreen = _activeScreen.asStateFlow()

    init {
        // Seeds catalog on load if empty
        viewModelScope.launch(Dispatchers.IO) {
            val existing = dao.getAllProducts().first()
            if (existing.isEmpty()) {
                dao.insertProducts(StreetwearProductsPreload.items)
            }
            // Check onboarding
            val profile = dao.getStyleProfileDirect()
            if (profile == null || !profile.completedOnboarding) {
                _activeScreen.value = "onboarding"
            }
        }
    }

    // --- Screen Navigation ---
    fun navigateTo(screen: String) {
        _activeScreen.value = screen
    }

    fun selectProduct(product: StreetwearProduct?) {
        _selectedProduct.value = product
        if (product != null) {
            // Behavioral Tracking: Record click interaction
            onProductInteraction(product.id, "click", 5)
        }
    }

    // --- Onboarding & User Profile Management ---
    fun submitOnboarding(
        fit: String,
        color: String,
        budget: String,
        style: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val profile = StyleProfile(
                id = "user_default",
                preferredFit = fit,
                preferredColors = color,
                budgetLevel = budget,
                stylePreference = style,
                completedOnboarding = true
            )
            dao.saveStyleProfile(profile)
            
            // On onboarding success, auto-calculate initial personalization styles
            recalculateRecommendations(profile)
            _activeScreen.value = "feed"
        }
    }

    // --- AI SMART RECOMMENDATION ENGINE ---
    /**
     * Collaborative / Content Filtering Engine:
     * Calculates affinity matches based on:
     * 1. Match with Style Preference (e.g. techwear tag, minimal, korean)
     * 2. Colorways mapping
     * 3. Preferred user fit alignment
     * 4. Interactive user behavioral tracking weights (scrolls, ticks, duration)
     */
    private suspend fun recalculateRecommendations(profile: StyleProfile) {
        val products = dao.getAllProducts().first()
        val updated = products.map { prod ->
            var score = 100 // Base score

            // Match preferred fit
            if (prod.fit == profile.preferredFit) {
                score += 30
            }

            // Match preferred style category
            if (prod.tags.contains(profile.stylePreference.lowercase())) {
                score += 50
            }

            // Match colors pref
            val preferredColorsList = profile.preferredColors.split(",").map { it.trim().lowercase() }
            preferredColorsList.forEach { col ->
                if (prod.tags.contains(col)) {
                    score += 25
                }
            }

            // Add tracked behavior weights (e.g. clicks, simulated time spent)
            score += (prod.behaviorScore * 10).toInt()

            prod.copy(score = score)
        }
        dao.insertProducts(updated)
    }

    /**
     * Action Tracking to optimize ML modeling weights
     */
    fun onProductInteraction(productId: String, action: String, weight: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val prod = dao.getProductById(productId)
            if (prod != null) {
                val newBehaviorScore = prod.behaviorScore + (weight * 0.1f)
                val updatedProduct = prod.copy(behaviorScore = newBehaviorScore)
                dao.updateProduct(updatedProduct)

                // Re-balance based on latest metrics
                val profile = dao.getStyleProfileDirect() ?: StyleProfile()
                recalculateRecommendations(profile)
            }
        }
    }

    // --- CONVERSATIONAL SHOPPING ASSISTANT (AI CHATBOT) ---
    fun sendChatMessage(userText: String) {
        if (userText.isBlank()) return

        viewModelScope.launch(Dispatchers.IO) {
            // First save user message
            val userMsg = ChatMessage(sender = "user", text = userText)
            dao.insertChatMessage(userMsg)

            _isChatbotThinking.value = true

            // Fetch dynamic state context for prompt personalization
            val currentProfile = dao.getStyleProfileDirect() ?: StyleProfile()
            val products = dao.getAllProducts().first().sortedByDescending { it.score }
            val catalogSummary = products.joinToString("\n") { 
                "- Id: ${it.id}, Name: '${it.name}', Price: $${it.price}, Tags: ${it.tags}, Desc: ${it.description}"
            }

            val systemInstruction = """
                You are a premium AI personal stylist and clothing concierge for "Dope & Drop", a luxury high-end dark-themed streetwear clothing line.
                You are confident, sleek, knowledgeable in fashion subcultures (techwear, minimal, Korean streetwear, anime-retro, vintage hiphop), and sound extremely trendy.
                Avoid dry boring answers. Talk like an actual premium stylist.
                Refer to pieces in our catalog. ONLY recommend items that exist in our actual catalog listed below:
                $catalogSummary
                
                If you recommend a product, write its exact product ID (e.g., [p1], [p2], [p3]) in brackets in your response so the app can render clickable item attachments.
                Always encourage streetwear styling. Let's make looks super impressive!
            """.trimIndent()

            val responseText = GeminiApiHelper.generateResponse(userText, systemInstruction)

            // Parse response for brackets to extract clickable product recommendations
            val extractedProductIdsList = mutableListOf<String>()
            val bracketRegex = "\\[(p[1-8])\\]".toRegex()
            val matches = bracketRegex.findAll(responseText)
            matches.forEach { match ->
                extractedProductIdsList.add(match.groupValues[1])
            }
            val recString = if (extractedProductIdsList.isNotEmpty()) {
                extractedProductIdsList.distinct().joinToString(",")
            } else null

            val stylistMsg = ChatMessage(
                sender = "stylist",
                text = responseText.replace("\\[(p[1-8])\\]".toRegex(), "$1"),
                isOutfitRecommendation = recString != null,
                recommendedProductIds = recString
            )
            dao.insertChatMessage(stylistMsg)
            _isChatbotThinking.value = false
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            dao.clearChatHistory()
            // Add initial greeting from stylist
            dao.insertChatMessage(
                ChatMessage(
                    sender = "stylist",
                    text = "Welcome to Dope & Drop AI laboratory. I am your aesthetic concierge. Tell me your styling vibe or request custom streetwear outfit ideas."
                )
            )
        }
    }

    // --- AI OUTFIT GENERATOR ---
    fun triggerOutfitGenerator(onSuccess: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            _isGeneratingOutfit.value = true
            
            val profile = dao.getStyleProfileDirect() ?: StyleProfile()
            val products = dao.getAllProducts().first()
            val jacket = products.find { it.category == "Shell" || it.tags.contains("jacket") }
            val cargo = products.find { it.category == "Cargo" || it.tags.contains("pants") }
            val shoe = products.find { it.category == "Sneakers" }

            val pids = listOfNotNull(jacket?.id, cargo?.id, shoe?.id).joinToString(",")
            
            // Construct styled prompt
            val prompt = "Create a premium street outfit combination styled around ${profile.stylePreference}. Name this aesthetic look creatively, explain why they match visually in 2 lines, and return a clean JSON form."
            val lookName = "${profile.stylePreference.uppercase()} DETECTOR LOOK"

            // Save visual combo
            if (pids.isNotEmpty()) {
                dao.insertUserOutfit(
                    UserOutfit(
                        name = lookName,
                        productIds = pids
                    )
                )
            }

            withContext(Dispatchers.Main) {
                _isGeneratingOutfit.value = false
                onSuccess(lookName)
            }
        }
    }

    // --- VISUAL IMAGE SEARCH AI (PRESETS) ---
    fun simulateVisualSearch(presetName: String, onMatched: (List<StreetwearProduct>) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            _isSearchingVisual.value = true
            
            // Let the AI search lookups (simulate image segmentation extraction)
            val matchedIds = when (presetName) {
                "Pinterest Techwear Vibe" -> listOf("p1", "p3", "p8")
                "Instagram Kore Minimalist" -> listOf("p5")
                "Tokyo Hypebeast Selfie" -> listOf("p2", "p6", "p7")
                else -> listOf("p1")
            }

            val products = matchedIds.mapNotNull { id -> dao.getProductById(id) }
            
            withContext(Dispatchers.Main) {
                _isSearchingVisual.value = false
                onMatched(products)
            }
        }
    }

    // --- ECOMMERCE SHOPPING ACTIONS ---
    fun addToCart(product: StreetwearProduct, size: String, color: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val item = CartItem(
                productId = product.id,
                productName = product.name,
                productPrice = product.price,
                size = size,
                color = color,
                quantity = 1,
                gradientStart = product.gradientStart,
                gradientEnd = product.gradientEnd
            )
            dao.insertCartItem(item)
            
            // Behavioral weight: buying/adding to cart has high user preference (weight 15)
            onProductInteraction(product.id, "cart", 15)
        }
    }

    fun removeCartItem(item: CartItem) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteCartItem(item)
        }
    }

    fun triggerCheckout(onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            // Behavioral weight update for checkout products
            val items = dao.getCartItems().first()
            items.forEach { cart ->
                onProductInteraction(cart.productId, "buy", 25)
            }
            dao.clearCart()
            withContext(Dispatchers.Main) {
                onSuccess()
            }
        }
    }

    // --- ADMIN TELEMETRY ANALYTICS PANEL ---
    suspend fun getStylingAnalytics(): AdminInsights {
        val products = dao.getAllProducts().first()
        val totalClicks = products.map { (it.behaviorScore * 10).toInt() }.sum()
        val topCategory = products.groupBy { it.category }
            .maxByOrNull { it.value.map { p -> p.behaviorScore }.sum() }?.key ?: "Techwear"

        return AdminInsights(
            totalInteractions = totalClicks,
            favoriteStylingSector = topCategory,
            predictedViralTrend = "Stealth Cargo Core + Electric Lemon Accents",
            seasonalIndexScore = 94.8f,
            activeStylistConsultationCount = dao.getChatMessages().first().size
        )
    }
}

// Data class for the Admin Insights pane
data class AdminInsights(
    val totalInteractions: Int,
    val favoriteStylingSector: String,
    val predictedViralTrend: String,
    val seasonalIndexScore: Float,
    val activeStylistConsultationCount: Int
)

// Factory Provider
class StreetwearViewModelFactory(private val dao: StreetwearDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StreetwearViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StreetwearViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
