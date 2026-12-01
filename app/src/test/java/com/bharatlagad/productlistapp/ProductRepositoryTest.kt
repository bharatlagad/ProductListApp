package com.bharatlagad.productlistapp

import com.bharatlagad.productlistapp.data.ProductRepositoryImpl
import com.bharatlagad.productlistapp.data.local.ProductDao
import com.bharatlagad.productlistapp.data.local.ProductEntity
import com.bharatlagad.productlistapp.data.remote.ProductsApi
import com.bharatlagad.productlistapp.data.remote.dto.ProductDto
import com.bharatlagad.productlistapp.data.remote.dto.ProductResponseDto
import com.bharatlagad.productlistapp.domain.model.Product
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine

class ProductRepositoryTest {

    @Test
    fun returnsMappedProductsAndCachesThemWhenApiSucceeds() {
        val dto = sampleProductDto()
        val dao = FakeProductDao()
        val repository = ProductRepositoryImpl(
            api = FakeProductsApi(ProductResponseDto(products = listOf(dto))),
            productDao = dao,
            gson = Gson()
        )

        val result = runSuspend { repository.getProducts() }

        assertEquals(listOf(dto.toExpectedProduct()), result.products)
        assertFalse(result.isFromCache)
        assertEquals(1, dao.storedEntities.size)
        assertEquals(dto, Gson().fromJson(dao.storedEntities.single().payload, ProductDto::class.java))
    }

    @Test
    fun successfulEmptyApiResponseReturnsEmptyProductsAndClearsCache() {
        val dao = FakeProductDao(listOf(ProductEntity(id = 99, payload = "{}")))
        val repository = ProductRepositoryImpl(
            api = FakeProductsApi(ProductResponseDto()),
            productDao = dao,
            gson = Gson()
        )

        val result = runSuspend { repository.getProducts() }

        assertEquals(emptyList<Product>(), result.products)
        assertFalse(result.isFromCache)
        assertTrue(dao.storedEntities.isEmpty())
    }

    @Test
    fun apiFailureReturnsMappedCachedProducts() {
        val gson = Gson()
        val dto = sampleProductDto()
        val dao = FakeProductDao(
            listOf(ProductEntity(id = dto.id, payload = gson.toJson(dto)))
        )
        val repository = ProductRepositoryImpl(
            api = FakeProductsApi(error = IOException("offline")),
            productDao = dao,
            gson = gson
        )

        val result = runSuspend { repository.getProducts() }

        assertEquals(listOf(dto.toExpectedProduct()), result.products)
        assertTrue(result.isFromCache)
        assertEquals("You're offline. Showing your saved collection.", result.message)
    }

    private class FakeProductsApi(
        private val response: ProductResponseDto = ProductResponseDto(),
        private val error: Exception? = null
    ) : ProductsApi {
        override suspend fun getProducts(): ProductResponseDto {
            error?.let { throw it }
            return response
        }
    }

    private class FakeProductDao(
        initialEntities: List<ProductEntity> = emptyList()
    ) : ProductDao {
        var storedEntities: List<ProductEntity> = initialEntities
            private set

        override suspend fun getAll(): List<ProductEntity> = storedEntities

        override suspend fun insertAll(products: List<ProductEntity>) {
            storedEntities = storedEntities + products
        }

        override suspend fun clear() {
            storedEntities = emptyList()
        }

        override suspend fun replaceAll(products: List<ProductEntity>) {
            storedEntities = products
        }
    }

    private fun sampleProductDto() = ProductDto(
        id = 7,
        title = "Everyday Backpack",
        description = "A durable backpack for daily use.",
        category = "accessories",
        price = 49.95,
        discountPercentage = 12.5,
        rating = 4.7,
        stock = 18,
        tags = listOf("bags", "travel"),
        brand = "Northwind",
        sku = "ACC-NOR-BAG-007",
        weight = 1.25,
        warrantyInformation = "2 year warranty",
        shippingInformation = "Ships in 2 days",
        availabilityStatus = "In Stock",
        returnPolicy = "30 days return policy",
        minimumOrderQuantity = 2,
        images = listOf("https://cdn.example.test/backpack.webp"),
        thumbnail = "https://cdn.example.test/backpack-thumb.webp"
    )

    private fun ProductDto.toExpectedProduct() = Product(
        id = id,
        title = title,
        description = description,
        category = category,
        price = price,
        discountPercentage = discountPercentage,
        rating = rating,
        stock = stock,
        tags = tags.orEmpty(),
        brand = brand,
        sku = sku,
        weight = weight,
        dimensions = null,
        warrantyInformation = warrantyInformation,
        shippingInformation = shippingInformation,
        availabilityStatus = availabilityStatus,
        reviews = emptyList(),
        returnPolicy = returnPolicy,
        minimumOrderQuantity = minimumOrderQuantity,
        meta = null,
        images = images.orEmpty(),
        thumbnail = thumbnail
    )

    private fun <T> runSuspend(block: suspend () -> T): T {
        var outcome: Result<T>? = null
        block.startCoroutine(object : Continuation<T> {
            override val context = EmptyCoroutineContext

            override fun resumeWith(result: Result<T>) {
                outcome = result
            }
        })
        return checkNotNull(outcome).getOrThrow()
    }
}
