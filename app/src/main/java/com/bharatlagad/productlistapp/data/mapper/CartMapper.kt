package com.bharatlagad.productlistapp.data.mapper

import com.bharatlagad.productlistapp.data.local.CartItemEntity
import com.bharatlagad.productlistapp.domain.model.CartItem

fun CartItemEntity.toDomain() = CartItem(
    productId = productId,
    title = title,
    imageUrl = imageUrl,
    unitPrice = unitPrice,
    quantity = quantity
)

