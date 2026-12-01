package com.bharatlagad.productlistapp.domain.repository

import com.bharatlagad.productlistapp.domain.model.CartSummary
import com.bharatlagad.productlistapp.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun observeCart(): Flow<CartSummary>
    suspend fun addProduct(product: Product)
    suspend fun incrementQuantity(productId: Int)
    suspend fun decrementQuantity(productId: Int)
    suspend fun removeProduct(productId: Int)
}
