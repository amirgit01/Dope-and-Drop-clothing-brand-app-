package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.*
import com.example.viewmodel.StreetwearViewModel
import com.example.viewmodel.StreetwearViewModelFactory
import com.example.viewmodel.AdminInsights
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val database = StreetwearDatabase.getDatabase(this)
        val dao = database.streetwearDao()
        
        setContent {
            MyApplicationTheme {
                val viewModel: StreetwearViewModel = viewModel(
                    factory = StreetwearViewModelFactory(dao)
                )
                
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black
                ) {
                    StreetwearMainApp(viewModel)
                }
            }
        }
    }
}

@Composable
fun StreetwearMainApp(viewModel: StreetwearViewModel) {
    val activeScreen by viewModel.activeScreen.collectAsStateWithLifecycle()
    val selectedProduct by viewModel.selectedProduct.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Main Screen Router
        AnimatedContent(
            targetState = activeScreen,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
            },
            label = "ScreenTransition"
        ) { screen ->
            when (screen) {
                "onboarding" -> StyleOnboardingScreen(viewModel)
                "feed" -> PersonalisedFeedScreen(viewModel)
                "stylist" -> AIStylistChatScreen(viewModel)
                "builder" -> OutfitBuilderScreen(viewModel)
                "cart" -> ShoppingCartScreen(viewModel)
                "profile" -> UserProfileScreen(viewModel)
                "admin" -> AdminPanelScreen(viewModel)
                else -> PersonalisedFeedScreen(viewModel)
            }
        }

        // Bottom Navigation Bar (Hidden during onboarding)
        if (activeScreen != "onboarding") {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp, start = 12.dp, end = 12.dp)
            ) {
                StreetwearBottomNavigation(activeScreen) { screen ->
                    viewModel.navigateTo(screen)
                }
            }
        }

        // Expanded Product Sheet / Dialog
        selectedProduct?.let { product ->
            ProductDetailDialog(
                product = product,
                onDismiss = { viewModel.selectProduct(null) },
                onAddToCart = { size, color ->
                    viewModel.addToCart(product, size, color)
                    Toast.makeText(context, "Added ${product.name} to Cart!", Toast.LENGTH_SHORT).show()
                    viewModel.selectProduct(null)
                }
            )
        }
    }
}

// --- Style Onboarding Screen ---
@Composable
fun StyleOnboardingScreen(viewModel: StreetwearViewModel) {
    var step by remember { mutableIntStateOf(1) }
    var selectedFit by remember { mutableStateOf("Oversized") }
    var selectedStyle by remember { mutableStateOf("Techwear") }
    var selectedColor by remember { mutableStateOf("Black, Neon") }
    var selectedBudget by remember { mutableStateOf("Premium ($100-$300)") }

    val totalSteps = 4

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp)
            .testTag("onboarding_screen"),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header info
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "DOPE & DROP",
                color = Color.White,
                fontSize = 28.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            Text(
                text = "AI LABORATORY STYLE PROFILE SETUP",
                color = AcidGreen,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(30.dp))

            // Step Indicator lines
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (i in 1..totalSteps) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(if (i <= step) AcidGreen else MidnightSleek)
                    )
                }
            }
        }

        // Main choices area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(targetState = step, label = "OnboardingStep") { curStep ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (curStep) {
                        1 -> {
                            Text(
                                text = "DEFINE YOUR PREFERRED FIT",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            listOf("Oversized", "Relaxed", "Regular", "Slim").forEach { fit ->
                                OnboardingChoiceButton(
                                    text = fit.uppercase(),
                                    isSelected = selectedFit == fit,
                                    onClick = { selectedFit = fit }
                                )
                            }
                        }
                        2 -> {
                            Text(
                                text = "SELECT PRIMARY STREET AESTHETIC",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            listOf("Techwear", "Minimalist", "Korean Streetwear", "Vintage / Hip-Hop").forEach { style ->
                                OnboardingChoiceButton(
                                    text = style.uppercase(),
                                    isSelected = selectedStyle == style,
                                    onClick = { selectedStyle = style }
                                )
                            }
                        }
                        3 -> {
                            Text(
                                text = "CHOOSE DOMINANT COLORWAY ACCENT",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            listOf("Black, Charcoal", "Black, Neon Green", "Stealth Grey, White", "Industrial Orange, Crimson").forEach { col ->
                                OnboardingChoiceButton(
                                    text = col.uppercase(),
                                    isSelected = selectedColor == col,
                                    onClick = { selectedColor = col }
                                )
                            }
                        }
                        4 -> {
                            Text(
                                text = "CHOOSE SPENDING CLASSIFICATION",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            listOf("Affordable (< $100)", "Premium ($100-$300)", "Luxury ($300+)").forEach { budget ->
                                OnboardingChoiceButton(
                                    text = budget.uppercase(),
                                    isSelected = selectedBudget == budget,
                                    onClick = { selectedBudget = budget }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Navigation Footer
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (step > 1) {
                OutlinedButton(
                    onClick = { step-- },
                    border = BorderStroke(1.dp, MidnightSleek),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier.testTag("onboarding_back_button")
                ) {
                    Text("BACK", fontFamily = FontFamily.Monospace)
                }
            } else {
                Spacer(modifier = Modifier.width(80.dp))
            }

            Button(
                onClick = {
                    if (step < totalSteps) {
                        step++
                    } else {
                        viewModel.submitOnboarding(
                            fit = selectedFit,
                            color = selectedColor,
                            budget = selectedBudget,
                            style = selectedStyle
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AcidGreen, contentColor = Color.Black),
                modifier = Modifier.testTag("onboarding_next_button")
            ) {
                Text(
                    text = if (step == totalSteps) "ENTER AI LAB" else "NEXT",
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun OnboardingChoiceButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) AcidGreen else DarkCharcoal)
            .border(1.dp, if (isSelected) AcidGreen else MidnightSleek, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(16.dp)
            .testTag("onboarding_choice_$text")
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.Black else Color.White,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

// --- Home Personalized Feed Screen ---
@Composable
fun PersonalisedFeedScreen(viewModel: StreetwearViewModel) {
    val products by viewModel.allProducts.collectAsStateWithLifecycle()
    var selectedCat by remember { mutableStateOf("All") }
    val categories = listOf("All", "Cargo", "Hoodie", "Shell", "Sneakers", "Accessories")

    val filteredProducts = remember(products, selectedCat) {
        if (selectedCat == "All") products else products.filter { it.category == selectedCat }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(bottom = 76.dp) // Bottom navigation padding
            .testTag("personalised_feed_screen")
    ) {
        StreetwearHeader(
            title = "Dope & Drop",
            subtitle = "Aesthetic Personalised Stylist Engine",
            trailingIcon = Icons.Default.Analytics,
            onTrailingClick = { viewModel.navigateTo("admin") }
        )

        StreetwearCategories(
            categories = categories,
            selectedCategory = selectedCat,
            onCategorySelected = { selectedCat = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredProducts.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Style,
                        contentDescription = "Empty",
                        tint = MutedGrey,
                        modifier = Modifier.size(50.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "PREPARING STREET DROP...",
                        color = MutedGrey,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredProducts) { item ->
                    StreetwearCard(product = item) {
                        viewModel.selectProduct(item)
                    }
                }
            }
        }
    }
}

// --- AI Stylist Chat Screen ---
@Composable
fun AIStylistChatScreen(viewModel: StreetwearViewModel) {
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isThinking by viewModel.isChatbotThinking.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearchingVisual.collectAsStateWithLifecycle()
    val products by viewModel.allProducts.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberScrollState()

    // Interactive Pre-Seeded Style Tags
    val querySuggestions = listOf(
        "I need black techwear accessories under $100",
        "Give me college outfit ideas in minimal white",
        "Suggest technical oversized streetwear looks"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(bottom = 76.dp)
            .testTag("ai_stylist_screen")
    ) {
        StreetwearHeader(
            title = "Aesthetic Chat",
            subtitle = "Personal Streetwear AI Stylist",
            trailingIcon = Icons.Default.AutoAwesome,
            onTrailingClick = { viewModel.clearChatHistory() }
        )

        // Visual Search Integration Nodes
        Text(
            text = "AI VISUAL SEGMENTATION SEARCH preset",
            color = AcidGreen,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 4.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            VisualPresetCard(
                name = "Pinterest Techwear",
                imageDesc = "Screenshot of cargo style",
                emoji = "📐"
            ) {
                viewModel.simulateVisualSearch("Pinterest Techwear Vibe") { matches ->
                    Toast.makeText(context, "Visual AI Segment Match: Found ${matches.size} similar items!", Toast.LENGTH_LONG).show()
                    viewModel.navigateTo("feed")
                }
            }
            VisualPresetCard(
                name = "Instagram Minimalist",
                imageDesc = "Korean trench vibes",
                emoji = "🧥"
            ) {
                viewModel.simulateVisualSearch("Instagram Kore Minimalist") { matches ->
                    Toast.makeText(context, "Visual AI Segment Match: Found ${matches.size} similar items!", Toast.LENGTH_LONG).show()
                    viewModel.navigateTo("feed")
                }
            }
            VisualPresetCard(
                name = "Tokyo Hypebeast",
                imageDesc = "Shibuya colorful street look",
                emoji = "🚥"
            ) {
                viewModel.simulateVisualSearch("Tokyo Hypebeast Selfie") { matches ->
                    Toast.makeText(context, "Visual AI Segment Match: Found ${matches.size} similar items!", Toast.LENGTH_LONG).show()
                    viewModel.navigateTo("feed")
                }
            }
        }

        Divider(color = MidnightSleek, modifier = Modifier.padding(top = 8.dp))

        // Chats Thread
        Box(modifier = Modifier.weight(1f)) {
            if (messages.isEmpty()) {
                // Initialize default greeting if empty inside database
                LaunchedEffect(Unit) {
                    viewModel.clearChatHistory()
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                messages.forEach { msg ->
                    val isUser = msg.sender == "user"
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 12.dp,
                                        topEnd = 12.dp,
                                        bottomStart = if (isUser) 12.dp else 0.dp,
                                        bottomEnd = if (isUser) 0.dp else 12.dp
                                    )
                                )
                                .background(if (isUser) Color.White else DarkCharcoal)
                                .border(
                                    1.dp,
                                    if (isUser) Color.White else MidnightSleek,
                                    RoundedCornerShape(
                                        topStart = 12.dp,
                                        topEnd = 12.dp,
                                        bottomStart = if (isUser) 12.dp else 0.dp,
                                        bottomEnd = if (isUser) 0.dp else 12.dp
                                    )
                                )
                                .padding(12.dp)
                        ) {
                            Text(
                                text = msg.text,
                                color = if (isUser) Color.Black else Color.White,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 18.sp
                            )
                        }

                        // Attach recommended products underneath the stylist's messages if present
                        if (!isUser && msg.isOutfitRecommendation && !msg.recommendedProductIds.isNullOrBlank()) {
                            val matchingProducts = msg.recommendedProductIds.split(",").mapNotNull { pId ->
                                products.find { it.id == pId }
                            }
                            if (matchingProducts.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "TAP ITEM TO VIEW DESIGN DETAILS:",
                                    color = AcidGreen,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    matchingProducts.forEach { p ->
                                        Row(
                                            modifier = Modifier
                                                .border(1.dp, MidnightSleek, RoundedCornerShape(8.dp))
                                                .background(DarkCharcoal, RoundedCornerShape(8.dp))
                                                .clickable { viewModel.selectProduct(p) }
                                                .padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(p.imagePlaceholderText, fontSize = 24.sp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Column {
                                                Text(
                                                    p.name,
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    "$${p.price.toInt()}",
                                                    color = AcidGreen,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // AI Thinking block
                if (isThinking) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkCharcoal)
                            .border(1.dp, MidnightSleek, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = AcidGreen,
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Aesthetic Engine generating custom styles...",
                            color = MutedGrey,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // Suggestion Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            querySuggestions.forEach { suggestion ->
                Box(
                    modifier = Modifier
                        .border(1.dp, MidnightSleek, RoundedCornerShape(16.dp))
                        .background(Color.Black)
                        .clickable {
                            inputText = suggestion
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        suggestion,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Chat input pane
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = {
                    Text(
                        "Ask: Suggest an oversized techwear fit...",
                        color = MutedGrey,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, MidnightSleek, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("chat_input_field"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = DarkCharcoal,
                    unfocusedContainerColor = DarkCharcoal,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                maxLines = 2
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        viewModel.sendChatMessage(inputText)
                        inputText = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AcidGreen)
                    .testTag("chat_send_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// --- Outfit Generator / Lookbook Screen ---
@Composable
fun OutfitBuilderScreen(viewModel: StreetwearViewModel) {
    val outfits by viewModel.userOutfits.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGeneratingOutfit.collectAsStateWithLifecycle()
    val products by viewModel.allProducts.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(bottom = 76.dp)
            .testTag("outfit_builder_screen")
    ) {
        StreetwearHeader(
            title = "Aesthetic Synth",
            subtitle = "Generative Street Outfit Synthesizer"
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Synthetic Controller Call Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkCharcoal)
                        .border(1.dp, AcidGreen, RoundedCornerShape(16.dp))
                        .padding(20.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "AI CLOSET SYNTHESIZER",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Synthesizer leverages content clustering & personal style genotype records to fuse outfits matching perfectly across outerwear, streetwear shells, and technical boots.",
                            color = MutedGrey,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        if (isGenerating) {
                            CircularProgressIndicator(color = AcidGreen)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Fusing high-fashion compounds...",
                                color = AcidGreen,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        } else {
                            Button(
                                onClick = {
                                    viewModel.triggerOutfitGenerator { name ->
                                        Toast.makeText(context, "AI Outfit Created: $name!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AcidGreen, contentColor = Color.Black),
                                modifier = Modifier.fillMaxWidth().testTag("generator_fuse_button")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.Black)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "COMPILE LOOKBOOK",
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // Historic synthesized lookbooks list
            item {
                Text(
                    text = "MY GENERATED LOOKBOOKS",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            if (outfits.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "NO CLOSET SYNTHESIZED YET",
                            color = MutedGrey,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            } else {
                items(outfits) { look ->
                    val productIds = look.productIds.split(",")
                    val matchingProducts = productIds.mapNotNull { pId ->
                        products.find { it.id == pId }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkCharcoal)
                            .border(1.dp, MidnightSleek, RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    look.name,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier
                                        .background(MidnightSleek, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        "AI PERFECT COUPLING",
                                        color = AcidGreen,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                matchingProducts.forEach { p ->
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(1.3.dp, MidnightSleek, RoundedCornerShape(8.dp))
                                            .background(Color.Black.copy(alpha = 0.5f))
                                            .clickable { viewModel.selectProduct(p) }
                                            .padding(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(p.imagePlaceholderText, fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            p.name,
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Shopping Cart Screen ---
@Composable
fun ShoppingCartScreen(viewModel: StreetwearViewModel) {
    val cart by viewModel.cartItems.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val totalPrice = remember(cart) {
        cart.sumOf { it.productPrice * it.quantity }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(bottom = 76.dp)
            .testTag("shopping_cart_screen")
    ) {
        StreetwearHeader(title = "Shopping Cart", subtitle = "Secure Checkout Corridor")

        if (cart.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = null,
                        tint = MutedGrey,
                        modifier = Modifier.size(50.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "YOUR SHIPPING CARIDOR IS EMPTY",
                        color = MutedGrey,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cart) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(DarkCharcoal)
                                .border(1.dp, MidnightSleek, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = item.gradientStart.replace("FF", "🎨"),
                                fontSize = 24.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    item.productName,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "Size: ${item.size} / Qty: ${item.quantity}",
                                    color = MutedGrey,
                                    fontSize = 10.sp
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "$${item.productPrice.toInt()}",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Remove",
                                    color = StreetOrange,
                                    fontSize = 10.sp,
                                    modifier = Modifier.clickable { viewModel.removeCartItem(item) }
                                )
                            }
                        }
                    }
                }

                // Calculations
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal", color = MutedGrey, fontSize = 12.sp)
                        Text("$${totalPrice.toInt()}", color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Aesthetic Insured Logistics", color = MutedGrey, fontSize = 12.sp)
                        Text("FREE", color = AcidGreen, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    }
                    Divider(color = MidnightSleek, modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("TOTAL COST", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
                        Text("$${totalPrice.toInt()}", color = AcidGreen, fontWeight = FontWeight.Black, fontSize = 15.sp, fontFamily = FontFamily.Monospace)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Premium Sliding Swipe-to-checkout control
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        SlideToBuy {
                            viewModel.triggerCheckout {
                                Toast.makeText(context, "TRANSACTION SUCCESS: Checkout complete!", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- User Profile Screen ---
@Composable
fun UserProfileScreen(viewModel: StreetwearViewModel) {
    val profile by viewModel.styleProfile.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(bottom = 76.dp)
            .testTag("user_profile_screen")
    ) {
        StreetwearHeader(
            title = "Style Genotype",
            subtitle = "Active AI Streetwear Preferences Log"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Visual genotype avatar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(AcidGreen.copy(alpha = 0.2f), Color.Black),
                            radius = 400f
                        )
                    )
                    .border(1.dp, MidnightSleek, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .border(1.5.dp, AcidGreen, CircleShape)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "D&D STREET AGENT INITIATE",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Text(
                "SAVED COMPILER PROFILE WEIGHTS",
                color = Color.White,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )

            // Dynamic specifications calculated during onboarding
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminStatBadge(title = "Calculated Fit Preferred", value = profile.preferredFit)
                AdminStatBadge(title = "Primary Style Aesthetic", value = profile.stylePreference)
                AdminStatBadge(title = "Target Spending Cluster", value = profile.budgetLevel)
                AdminStatBadge(title = "Aesthetic Color Accents", value = profile.preferredColors)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.navigateTo("onboarding") },
                border = BorderStroke(1.dp, AcidGreen),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = AcidGreen),
                modifier = Modifier.fillMaxWidth().testTag("profile_recalibrate_button")
            ) {
                Text(
                    "RECALIBRATE STYLE GENOTYPE",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// --- Admin Panel Screen ---
@Composable
fun AdminPanelScreen(viewModel: StreetwearViewModel) {
    var insights by remember { mutableStateOf<AdminInsights?>(null) }

    LaunchedEffect(Unit) {
        insights = viewModel.getStylingAnalytics()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(bottom = 76.dp)
            .testTag("admin_panel_screen")
    ) {
        StreetwearHeader(
            title = "Aesthetic Admin",
            subtitle = "Active Telemetry on User Style Trends & Analytics",
            trailingIcon = Icons.Default.Close,
            onTrailingClick = { viewModel.navigateTo("feed") }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkCharcoal)
                        .border(1.dp, MidnightSleek, RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            "STYLING TREND INDEX",
                            color = AcidGreen,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Real-time cluster tracking compiles and maps client browsing, duration tracking, and styling inquiries directly to identify seasonal spikes.",
                            color = MutedGrey,
                            fontSize = 10.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            insights?.let { data ->
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminStatBadge("Total Behavioral Interaction Weights", "${data.totalInteractions} pts", true)
                        AdminStatBadge("Favorite Styling Sector", data.favoriteStylingSector)
                        AdminStatBadge("Forecasted Viral Colorway Accents", data.predictedViralTrend, true)
                        AdminStatBadge("Seasonal Style Score (M3 Analytics)", "${data.seasonalIndexScore}%")
                        AdminStatBadge("AI Stylist Consultation Inquiries", "${data.activeStylistConsultationCount} chat turns")
                    }
                }
            } ?: item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AcidGreen)
                }
            }
        }
    }
}

// --- Dynamic Expanded Product Sheet / Dialog ---
@Composable
fun ProductDetailDialog(
    product: StreetwearProduct,
    onDismiss: () -> Unit,
    onAddToCart: (size: String, color: String) -> Unit
) {
    var selectedSize by remember { mutableStateOf("M") }
    var selectedColor by remember { mutableStateOf("Default Carbon Black") }

    val sizes = listOf("S", "M", "L", "XL")
    val colors = listOf("Default Carbon Black", "Stealth Lime Glow", "Acid Cyber Orange")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MidnightSleek, RoundedCornerShape(16.dp))
                .testTag("product_detail_dialog"),
            colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Large visual banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(product.gradientStart.toLong(16)),
                                    Color(product.gradientEnd.toLong(16))
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(product.imagePlaceholderText, fontSize = 64.sp)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        product.name,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "$${product.price.toInt()}",
                        color = AcidGreen,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Text(
                    "AI MATCH MATCH: ${product.score}% MATCH WITH YOUR GENOTYPE",
                    color = AcidGreen,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    product.description,
                    color = MutedGrey,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Size Picker
                Text("SELECT SIZE", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    sizes.forEach { s ->
                        val isSel = s == selectedSize
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSel) AcidGreen else Color.Black)
                                .border(1.dp, if (isSel) AcidGreen else MidnightSleek, RoundedCornerShape(4.dp))
                                .clickable { selectedSize = s }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(s, color = if (isSel) Color.Black else Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Color Picker
                Text("CHOOSE COLORWAY", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    colors.forEach { col ->
                        val isSel = col == selectedColor
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSel) AcidGreen else Color.Black)
                                .border(1.dp, if (isSel) AcidGreen else MidnightSleek, RoundedCornerShape(6.dp))
                                .clickable { selectedColor = col }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(col, color = if (isSel) Color.Black else Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { onAddToCart(selectedSize, selectedColor) },
                    colors = ButtonDefaults.buttonColors(containerColor = AcidGreen, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth().testTag("add_to_cart_action_button")
                ) {
                    Text("ADD TO BAG", fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, MidnightSleek),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("CLOSE", fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

// --- Sleek Custom Bottom Navigation Menu ---
@Composable
fun StreetwearBottomNavigation(activeScreen: String, onScreenSelected: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(DarkCharcoal.copy(alpha = 0.95f))
            .border(1.dp, MidnightSleek, RoundedCornerShape(32.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val navItems = listOf(
                NavigationItem("feed", "Discover", Icons.Default.Style, Icons.Outlined.Style),
                NavigationItem("stylist", "Stylist", Icons.Default.ChatBubble, Icons.Outlined.ChatBubble),
                NavigationItem("builder", "Synth", Icons.Default.AutoAwesome, Icons.Outlined.AutoAwesome),
                NavigationItem("cart", "Bag", Icons.Default.ShoppingBag, Icons.Outlined.ShoppingBag),
                NavigationItem("profile", "Genotype", Icons.Default.Person, Icons.Outlined.Person)
            )

            navItems.forEach { item ->
                val isSelected = activeScreen == item.screen
                val size = if (isSelected) 44.dp else 40.dp
                Box(
                    modifier = Modifier
                        .size(size)
                        .clip(CircleShape)
                        .background(if (isSelected) AcidGreen else Color.Transparent)
                        .clickable { onScreenSelected(item.screen) }
                        .testTag("nav_item_${item.screen}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSelected) item.activeIcon else item.inactiveIcon,
                        contentDescription = item.label,
                        tint = if (isSelected) Color.Black else MutedGrey,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

data class NavigationItem(
    val screen: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)
