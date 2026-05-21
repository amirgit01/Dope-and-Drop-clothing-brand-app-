package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "streetwear_products")
data class StreetwearProduct(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // Cargo, Hoodie, Shell, Sneakers, Accessories
    val price: Double,
    val currency: String = "USD",
    val description: String,
    val gradientStart: String, // Hex string
    val gradientEnd: String, // Hex string
    val score: Int = 100, // Dynamic style personalization score
    val tags: String, // Comma separated, e.g., "techwear,oversized,black"
    val inStock: Boolean = true,
    val fit: String = "Oversized", // Oversized, Slim, Regular
    val behaviorScore: Float = 0f, // Scroll/time tracking weight
    val imagePlaceholderText: String = "🔥"
) : Serializable

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val productName: String,
    val productPrice: Double,
    val size: String,
    val color: String,
    val quantity: Int,
    val gradientStart: String,
    val gradientEnd: String
)

@Entity(tableName = "style_profiles")
data class StyleProfile(
    @PrimaryKey val id: String = "user_default",
    val preferredFit: String = "Oversized",
    val preferredColors: String = "Black, Neon Green",
    val budgetLevel: String = "Premium (100-300 USD)",
    val stylePreference: String = "Techwear", // Techwear, Minimal, Korean, Vintage
    val completedOnboarding: Boolean = false
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "user" or "stylist"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isOutfitRecommendation: Boolean = false,
    val recommendedProductIds: String? = null // Comma separated IDs
)

@Entity(tableName = "user_generated_outfits")
data class UserOutfit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val productIds: String, // Comma separated list of product IDs included in this look
    val timestamp: Long = System.currentTimeMillis()
)
