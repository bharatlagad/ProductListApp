package com.bharatlagad.productlistapp

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bharatlagad.productlistapp.domain.model.CartItem
import com.bharatlagad.productlistapp.domain.model.CartSummary
import com.bharatlagad.productlistapp.ui.cart.CartScreen
import com.bharatlagad.productlistapp.ui.theme.ProductListAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CartScreenInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun emptyCartShowsMessageAndBrowseAction() {
        var browseClicks = 0
        composeRule.setContent {
            ProductListAppTheme {
                CartScreen(
                    summary = CartSummary(),
                    onIncrement = {},
                    onDecrement = {},
                    onRemove = {},
                    onBrowseProducts = { browseClicks++ }
                )
            }
        }

        composeRule.onNodeWithText("Your cart is waiting").assertIsDisplayed()
        composeRule.onNodeWithText("Add something you love and it’ll be here.").assertIsDisplayed()
        composeRule.onNodeWithText("Browse products").assertIsDisplayed().performClick()

        assertEquals(1, browseClicks)
    }

    @Test
    fun populatedCartShowsPricesAndFiresItemCallbacks() {
        val incrementedIds = mutableListOf<Int>()
        val decrementedIds = mutableListOf<Int>()
        val removedIds = mutableListOf<Int>()
        val summary = CartSummary(
            items = listOf(
                CartItem(
                    productId = 42,
                    title = "Travel Bag",
                    imageUrl = "",
                    unitPrice = 12.5,
                    quantity = 2
                )
            )
        )

        composeRule.setContent {
            ProductListAppTheme {
                CartScreen(
                    summary = summary,
                    onIncrement = incrementedIds::add,
                    onDecrement = decrementedIds::add,
                    onRemove = removedIds::add,
                    onBrowseProducts = {}
                )
            }
        }

        composeRule.onNodeWithText("Travel Bag").assertIsDisplayed()
        composeRule.onNodeWithText("2 items").assertIsDisplayed()
        composeRule.onNodeWithText("$12.50").assertIsDisplayed()
        composeRule.onAllNodesWithText("2").assertCountEquals(2) // quantity and total units
        composeRule.onAllNodesWithText("$25.00").assertCountEquals(2) // line total and cart total

        composeRule.onNodeWithText("+").performClick()
        composeRule.onNodeWithText("−").performClick()
        composeRule.onNodeWithText("Remove").performClick()

        assertEquals(listOf(42), incrementedIds)
        assertEquals(listOf(42), decrementedIds)
        assertEquals(listOf(42), removedIds)
    }
}
