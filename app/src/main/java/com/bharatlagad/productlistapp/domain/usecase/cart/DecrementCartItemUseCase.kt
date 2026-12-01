package com.bharatlagad.productlistapp.domain.usecase.cart

import com.bharatlagad.productlistapp.domain.repository.CartRepository
import javax.inject.Inject

class DecrementCartItemUseCase @Inject constructor(
    private val repository: CartRepository
) {
    suspend operator fun invoke(productId: Int) = repository.decrementQuantity(productId)
}
