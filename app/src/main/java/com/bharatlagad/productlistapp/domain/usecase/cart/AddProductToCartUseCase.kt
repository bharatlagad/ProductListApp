package com.bharatlagad.productlistapp.domain.usecase.cart

import com.bharatlagad.productlistapp.domain.model.Product
import com.bharatlagad.productlistapp.domain.repository.CartRepository
import javax.inject.Inject

class AddProductToCartUseCase @Inject constructor(
    private val repository: CartRepository
) {
    suspend operator fun invoke(product: Product) = repository.addProduct(product)
}
