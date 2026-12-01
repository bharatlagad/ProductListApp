package com.bharatlagad.productlistapp.data.remote

import com.bharatlagad.productlistapp.data.remote.dto.ProductResponseDto
import retrofit2.http.GET

interface ProductsApi {
    @GET("products")
    suspend fun getProducts(): ProductResponseDto
}
