package com.bharatlagad.productlistapp

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.bharatlagad.productlistapp.data.local.CartItemEntity
import com.bharatlagad.productlistapp.data.local.ProductDatabase
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CartDaoInstrumentedTest {

    @Test
    fun addIncrementDecrementAndRemoveAtOneBehaveCorrectly() = withDatabase { database ->
        val dao = database.cartDao()
        val item = CartItemEntity(42, "Travel Bag", "bag.webp", 90.0, 1)

        runSuspend { dao.addOrIncrement(item) }
        assertEquals(1, runSuspend { dao.findByProductId(42) }?.quantity)

        runSuspend { dao.addOrIncrement(item) }
        assertEquals(2, runSuspend { dao.findByProductId(42) }?.quantity)

        runSuspend { dao.increment(42) }
        assertEquals(3, runSuspend { dao.findByProductId(42) }?.quantity)

        runSuspend { dao.decrementOrDelete(42) }
        assertEquals(2, runSuspend { dao.findByProductId(42) }?.quantity)

        runSuspend { dao.decrementOrDelete(42) }
        runSuspend { dao.decrementOrDelete(42) }
        assertNull(runSuspend { dao.findByProductId(42) })
    }

    @Test
    fun cartItemPersistsAfterClosingAndReopeningDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "cart-persistence-${UUID.randomUUID()}.db"
        val item = CartItemEntity(7, "Bottle", "bottle.webp", 12.5, 4)

        try {
            val firstDatabase = createDatabase(databaseName)
            runSuspend { firstDatabase.cartDao().upsert(item) }
            firstDatabase.close()

            val reopenedDatabase = createDatabase(databaseName)
            try {
                assertEquals(item, runSuspend { reopenedDatabase.cartDao().findByProductId(7) })
            } finally {
                reopenedDatabase.close()
            }
        } finally {
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun explicitDeleteRemovesCartItem() = withDatabase { database ->
        val dao = database.cartDao()
        runSuspend { dao.upsert(CartItemEntity(9, "Mug", "mug.webp", 5.0, 1)) }

        runSuspend { dao.delete(9) }

        assertNull(runSuspend { dao.findByProductId(9) })
    }

    private fun withDatabase(block: (ProductDatabase) -> Unit) {
        val name = "cart-test-${UUID.randomUUID()}.db"
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = createDatabase(name)
        try {
            block(database)
        } finally {
            database.close()
            context.deleteDatabase(name)
        }
    }

    private fun createDatabase(name: String): ProductDatabase = Room
        .databaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            ProductDatabase::class.java,
            name
        )
        .allowMainThreadQueries()
        .build()

    private fun <T> runSuspend(block: suspend () -> T): T {
        val completed = CountDownLatch(1)
        var outcome: Result<T>? = null
        block.startCoroutine(object : Continuation<T> {
            override val context = EmptyCoroutineContext

            override fun resumeWith(result: Result<T>) {
                outcome = result
                completed.countDown()
            }
        })
        check(completed.await(5, TimeUnit.SECONDS)) { "Suspending DAO call did not complete" }
        return checkNotNull(outcome).getOrThrow()
    }
}
