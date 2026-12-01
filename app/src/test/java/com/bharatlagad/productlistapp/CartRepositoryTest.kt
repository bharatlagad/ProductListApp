package com.bharatlagad.productlistapp

import com.bharatlagad.productlistapp.data.cart.CartRepositoryImpl
import com.bharatlagad.productlistapp.data.local.CartDao
import com.bharatlagad.productlistapp.data.local.CartItemEntity
import com.bharatlagad.productlistapp.domain.model.CartItem
import com.bharatlagad.productlistapp.domain.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine

class CartRepositoryTest {

    @Test
    fun addProductMapsDiscountedPriceAndProductImageToDaoEntity() {
        val dao = FakeCartDao()
        val repository = CartRepositoryImpl(dao)
        val product = sampleProduct()

        runSuspend { repository.addProduct(product) }

        assertEquals(
            CartItemEntity(
                productId = 42,
                title = "Travel Bag",
                imageUrl = "bag-thumb.webp",
                unitPrice = 90.0,
                quantity = 1
            ),
            dao.addedOrIncremented.single()
        )
    }

    @Test
    fun addProductFallsBackToFirstGalleryImageWhenThumbnailIsBlank() {
        val dao = FakeCartDao()

        runSuspend { CartRepositoryImpl(dao).addProduct(sampleProduct(thumbnail = "")) }

        assertEquals("bag.webp", dao.addedOrIncremented.single().imageUrl)
    }

    @Test
    fun observeCartMapsDaoRowsToItemsAndSummaryTotals() {
        val dao = FakeCartDao(
            listOf(
                CartItemEntity(1, "Bag", "bag.webp", 8.5, 2),
                CartItemEntity(2, "Bottle", "bottle.webp", 20.0, 1)
            )
        )

        val summary = runSuspend { CartRepositoryImpl(dao).observeCart().first() }

        assertEquals(
            listOf(
                CartItem(1, "Bag", "bag.webp", 8.5, 2),
                CartItem(2, "Bottle", "bottle.webp", 20.0, 1)
            ),
            summary.items
        )
        assertEquals(3, summary.totalUnits)
        assertEquals(37.0, summary.totalPrice, 0.001)
    }

    @Test
    fun quantityAndRemoveOperationsDelegateToDao() {
        val dao = FakeCartDao()
        val repository = CartRepositoryImpl(dao)

        runSuspend {
            repository.incrementQuantity(42)
            repository.decrementQuantity(42)
            repository.removeProduct(42)
        }

        assertEquals(listOf(42), dao.incrementedIds)
        assertEquals(listOf(42), dao.decrementedIds)
        assertEquals(listOf(42), dao.deletedIds)
    }

    private class FakeCartDao(initialItems: List<CartItemEntity> = emptyList()) : CartDao {
        private val items = MutableStateFlow(initialItems)
        val addedOrIncremented = mutableListOf<CartItemEntity>()
        val incrementedIds = mutableListOf<Int>()
        val decrementedIds = mutableListOf<Int>()
        val deletedIds = mutableListOf<Int>()

        override fun observeAll(): Flow<List<CartItemEntity>> = items
        override suspend fun findByProductId(productId: Int): CartItemEntity? =
            items.value.firstOrNull { it.productId == productId }
        override suspend fun upsert(item: CartItemEntity) = Unit
        override suspend fun increment(productId: Int) { incrementedIds += productId }
        override suspend fun setQuantity(productId: Int, quantity: Int) = Unit
        override suspend fun delete(productId: Int) { deletedIds += productId }
        override suspend fun addOrIncrement(item: CartItemEntity) { addedOrIncremented += item }
        override suspend fun decrementOrDelete(productId: Int) { decrementedIds += productId }
    }

    private fun sampleProduct(thumbnail: String = "bag-thumb.webp") = Product(
        id = 42,
        title = "Travel Bag",
        description = "A carry-on bag.",
        category = "accessories",
        price = 100.0,
        discountPercentage = 10.0,
        rating = 4.5,
        stock = 8,
        tags = emptyList(),
        brand = "Northwind",
        sku = "BAG-042",
        weight = 1.0,
        dimensions = null,
        warrantyInformation = "1 year",
        shippingInformation = "Ships in 2 days",
        availabilityStatus = "In Stock",
        reviews = emptyList(),
        returnPolicy = "30 days",
        minimumOrderQuantity = 1,
        meta = null,
        images = listOf("bag.webp"),
        thumbnail = thumbnail
    )

    private fun <T> runSuspend(block: suspend () -> T): T {
        var outcome: Result<T>? = null
        block.startCoroutine(object : Continuation<T> {
            override val context = EmptyCoroutineContext
            override fun resumeWith(result: Result<T>) { outcome = result }
        })
        return checkNotNull(outcome).getOrThrow()
    }
}
