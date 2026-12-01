package com.bharatlagad.productlistapp

import com.bharatlagad.productlistapp.domain.model.CartItem
import com.bharatlagad.productlistapp.domain.model.CartSummary
import com.bharatlagad.productlistapp.domain.model.Product
import com.bharatlagad.productlistapp.domain.repository.CartRepository
import com.bharatlagad.productlistapp.domain.usecase.cart.AddProductToCartUseCase
import com.bharatlagad.productlistapp.domain.usecase.cart.DecrementCartItemUseCase
import com.bharatlagad.productlistapp.domain.usecase.cart.IncrementCartItemUseCase
import com.bharatlagad.productlistapp.domain.usecase.cart.ObserveCartUseCase
import com.bharatlagad.productlistapp.domain.usecase.cart.RemoveCartItemUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine

class CartUseCasesTest {

    @Test
    fun cartMutationUseCasesDelegateToRepository() {
        val product = sampleProduct()
        val repository = FakeCartRepository()

        runSuspend { AddProductToCartUseCase(repository)(product) }
        runSuspend { IncrementCartItemUseCase(repository)(product.id) }
        runSuspend { DecrementCartItemUseCase(repository)(product.id) }
        runSuspend { RemoveCartItemUseCase(repository)(product.id) }

        assertEquals(listOf(product), repository.addedProducts)
        assertEquals(listOf(product.id), repository.incrementedIds)
        assertEquals(listOf(product.id), repository.decrementedIds)
        assertEquals(listOf(product.id), repository.removedIds)
    }

    @Test
    fun observeUseCaseReturnsRepositoryCartFlow() {
        val expected = CartSummary(listOf(CartItem(1, "Bag", "bag.webp", 12.5, 2)))
        val repository = FakeCartRepository(expected)
        val flow = repository.observeCart()

        assertSame(flow, ObserveCartUseCase(repository)())
        assertEquals(expected, runSuspend { ObserveCartUseCase(repository)().first() })
    }

    @Test
    fun summaryCalculatesUnitsAndTotalsAndSupportsEmptyCart() {
        val empty = CartSummary()
        assertTrue(empty.isEmpty)
        assertEquals(0, empty.totalUnits)
        assertEquals(0.0, empty.totalPrice, 0.0)

        val summary = CartSummary(
            listOf(
                CartItem(productId = 1, title = "Bag", imageUrl = "bag.webp", unitPrice = 8.5, quantity = 2),
                CartItem(productId = 2, title = "Bottle", imageUrl = "bottle.webp", unitPrice = 20.0, quantity = 1)
            )
        )

        assertFalse(summary.isEmpty)
        assertEquals(3, summary.totalUnits)
        assertEquals(17.0, summary.items.first().lineTotal, 0.001)
        assertEquals(37.0, summary.totalPrice, 0.001)
    }

    private class FakeCartRepository(
        initialSummary: CartSummary = CartSummary()
    ) : CartRepository {
        private val cart = MutableStateFlow(initialSummary)
        val addedProducts = mutableListOf<Product>()
        val incrementedIds = mutableListOf<Int>()
        val decrementedIds = mutableListOf<Int>()
        val removedIds = mutableListOf<Int>()

        override fun observeCart(): Flow<CartSummary> = cart
        override suspend fun addProduct(product: Product) { addedProducts += product }
        override suspend fun incrementQuantity(productId: Int) { incrementedIds += productId }
        override suspend fun decrementQuantity(productId: Int) { decrementedIds += productId }
        override suspend fun removeProduct(productId: Int) { removedIds += productId }
    }

    private fun sampleProduct() = Product(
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
        thumbnail = "bag.webp"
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
