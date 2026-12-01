package com.bharatlagad.productlistapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY title COLLATE NOCASE")
    fun observeAll(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    suspend fun findByProductId(productId: Int): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = quantity + 1 WHERE productId = :productId")
    suspend fun increment(productId: Int)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE productId = :productId")
    suspend fun setQuantity(productId: Int, quantity: Int)

    @Query("DELETE FROM cart_items WHERE productId = :productId")
    suspend fun delete(productId: Int)

    @Transaction
    suspend fun addOrIncrement(item: CartItemEntity) {
        val existing = findByProductId(item.productId)
        upsert(item.copy(quantity = (existing?.quantity ?: 0) + 1))
    }

    @Transaction
    suspend fun decrementOrDelete(productId: Int) {
        val existing = findByProductId(productId) ?: return
        if (existing.quantity <= 1) {
            delete(productId)
        } else {
            setQuantity(productId, existing.quantity - 1)
        }
    }
}
