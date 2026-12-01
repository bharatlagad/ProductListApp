package com.bharatlagad.productlistapp.data.cart

import com.bharatlagad.productlistapp.data.local.CartDao
import com.bharatlagad.productlistapp.data.local.CartItemEntity
import com.bharatlagad.productlistapp.data.mapper.toDomain
import com.bharatlagad.productlistapp.domain.model.CartSummary
import com.bharatlagad.productlistapp.domain.model.Product
import com.bharatlagad.productlistapp.domain.repository.CartRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CartRepositoryImpl @Inject constructor(
    private val cartDao: CartDao
) : CartRepository {
    override fun observeCart(): Flow<CartSummary> = cartDao.observeAll().map { rows ->
        CartSummary(rows.map(CartItemEntity::toDomain))
    }

    override suspend fun addProduct(product: Product) {
        val image = product.thumbnail.takeIf(String::isNotBlank)
            ?: product.gallery.firstOrNull().orEmpty()
        cartDao.addOrIncrement(
            CartItemEntity(
                productId = product.id,
                title = product.title,
                imageUrl = image,
                unitPrice = product.discountedPrice,
                quantity = 1
            )
        )
    }

    override suspend fun incrementQuantity(productId: Int) = cartDao.increment(productId)
    override suspend fun decrementQuantity(productId: Int) = cartDao.decrementOrDelete(productId)
    override suspend fun removeProduct(productId: Int) = cartDao.delete(productId)
}
