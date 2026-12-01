package com.bharatlagad.productlistapp.domain.repository

import com.bharatlagad.productlistapp.domain.model.ProductLoadResult

interface ProductRepository {
    suspend fun getProducts(): ProductLoadResult
}
