package com.bharatlagad.productlistapp.data

import com.google.gson.Gson
import com.bharatlagad.productlistapp.data.local.ProductDao
import com.bharatlagad.productlistapp.data.local.ProductEntity
import com.bharatlagad.productlistapp.data.mapper.toDomain
import com.bharatlagad.productlistapp.data.mapper.toDto
import com.bharatlagad.productlistapp.data.remote.ProductsApi
import com.bharatlagad.productlistapp.data.remote.dto.ProductDto
import com.bharatlagad.productlistapp.domain.model.ProductLoadResult
import com.bharatlagad.productlistapp.domain.repository.ProductRepository
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val api: ProductsApi,
    private val productDao: ProductDao,
    private val gson: Gson
) : ProductRepository {

    override suspend fun getProducts(): ProductLoadResult {
        val response = try {
            api.getProducts()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: IOException) {
            return cachedOrFailure("Check your connection and try again.")
        } catch (error: HttpException) {
            return cachedOrFailure("We couldn't refresh products right now.")
        } catch (error: Exception) {
            return cachedOrFailure("Something went wrong while loading products.")
        }

        val products = response.products.map(ProductDto::toDomain)
        return try {
            productDao.replaceAll(products.map { product ->
                ProductEntity(id = product.id, payload = gson.toJson(product.toDto()))
            })
            ProductLoadResult(products = products)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            ProductLoadResult(
                products = products,
                message = "Products loaded, but the offline copy could not be updated."
            )
        }
    }

    private suspend fun cachedOrFailure(message: String): ProductLoadResult {
        val cachedProducts = try {
            productDao.getAll().mapNotNull { entity ->
                runCatching {
                    gson.fromJson(entity.payload, ProductDto::class.java).toDomain()
                }.getOrNull()
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            emptyList()
        }

        return if (cachedProducts.isNotEmpty()) {
            ProductLoadResult(
                products = cachedProducts,
                isFromCache = true,
                message = "You're offline. Showing your saved collection."
            )
        } else {
            ProductLoadResult(products = emptyList(), message = message)
        }
    }
}
