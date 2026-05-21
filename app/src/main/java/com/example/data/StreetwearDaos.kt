package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StreetwearDao {
    @Query("SELECT * FROM streetwear_products")
    fun getAllProducts(): Flow<List<StreetwearProduct>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<StreetwearProduct>)

    @Update
    suspend fun updateProduct(product: StreetwearProduct)

    @Query("SELECT * FROM streetwear_products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: String): StreetwearProduct?

    // Cart Items
    @Query("SELECT * FROM cart_items")
    fun getCartItems(): Flow<List<CartItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItem)

    @Delete
    suspend fun deleteCartItem(item: CartItem)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // Style Profile
    @Query("SELECT * FROM style_profiles WHERE id = :id LIMIT 1")
    fun getStyleProfileFlow(id: String = "user_default"): Flow<StyleProfile?>

    @Query("SELECT * FROM style_profiles WHERE id = :id LIMIT 1")
    suspend fun getStyleProfileDirect(id: String = "user_default"): StyleProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveStyleProfile(profile: StyleProfile)

    // Chat Messages
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getChatMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatHistory()

    // Saved Outfits
    @Query("SELECT * FROM user_generated_outfits ORDER BY timestamp DESC")
    fun getUserOutfits(): Flow<List<UserOutfit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserOutfit(outfit: UserOutfit)

    @Delete
    suspend fun deleteUserOutfit(outfit: UserOutfit)
}
