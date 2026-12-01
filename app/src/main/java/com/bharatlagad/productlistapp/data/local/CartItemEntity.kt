package com.bharatlagad.productlistapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Int,
    val title: String,
    val imageUrl: String,
    val unitPrice: Double,
    val quantity: Int
)
