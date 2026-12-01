package com.bharatlagad.productlistapp.domain.usecase.cart

import com.bharatlagad.productlistapp.domain.model.CartSummary
import com.bharatlagad.productlistapp.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCartUseCase @Inject constructor(
    private val repository: CartRepository
) {
    operator fun invoke(): Flow<CartSummary> = repository.observeCart()
}
