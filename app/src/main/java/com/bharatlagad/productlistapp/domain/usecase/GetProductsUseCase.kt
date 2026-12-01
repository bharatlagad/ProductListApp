package com.bharatlagad.productlistapp.domain.usecase

import com.bharatlagad.productlistapp.domain.model.ProductLoadResult
import com.bharatlagad.productlistapp.domain.repository.ProductRepository
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(): ProductLoadResult = repository.getProducts()
}
