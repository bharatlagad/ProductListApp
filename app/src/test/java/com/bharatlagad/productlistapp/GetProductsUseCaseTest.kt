package com.bharatlagad.productlistapp

import com.bharatlagad.productlistapp.domain.model.ProductLoadResult
import com.bharatlagad.productlistapp.domain.repository.ProductRepository
import com.bharatlagad.productlistapp.domain.usecase.GetProductsUseCase
import org.junit.Assert.assertSame
import org.junit.Test
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine

class GetProductsUseCaseTest {

    @Test
    fun returnsProductLoadResultFromRepository() {
        val expected = ProductLoadResult(products = emptyList(), isFromCache = true, message = "Cached")
        val useCase = GetProductsUseCase(FakeProductRepository(expected))

        assertSame(expected, runSuspend { useCase() })
    }

    private class FakeProductRepository(
        private val result: ProductLoadResult
    ) : ProductRepository {
        override suspend fun getProducts(): ProductLoadResult = result
    }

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
