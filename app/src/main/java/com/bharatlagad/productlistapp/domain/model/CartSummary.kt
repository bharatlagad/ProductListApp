package com.bharatlagad.productlistapp.domain.model

data class CartItem(
    val productId: Int,
    val title: String,
    val imageUrl: String,
    val unitPrice: Double,
    val quantity: Int
) {
    val lineTotal: Double
        get() = unitPrice * quantity
}

data class CartSummary(
    val items: List<CartItem> = emptyList()
) {
    val totalUnits: Int
        get() = items.sumOf(CartItem::quantity)

    val totalPrice: Double
        get() = items.sumOf(CartItem::lineTotal)

    val isEmpty: Boolean
        get() = items.isEmpty()
}
