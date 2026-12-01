package com.bharatlagad.productlistapp.data.mapper

import com.bharatlagad.productlistapp.data.remote.dto.ProductDto
import com.bharatlagad.productlistapp.data.remote.dto.ProductDimensionsDto
import com.bharatlagad.productlistapp.data.remote.dto.ProductMetaDto
import com.bharatlagad.productlistapp.data.remote.dto.ProductReviewDto
import com.bharatlagad.productlistapp.domain.model.Product
import com.bharatlagad.productlistapp.domain.model.ProductDimensions
import com.bharatlagad.productlistapp.domain.model.ProductMeta
import com.bharatlagad.productlistapp.domain.model.ProductReview

fun ProductDto.toDomain(): Product = Product(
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
    dimensions = dimensions?.toDomain(),
    warrantyInformation = warrantyInformation,
    shippingInformation = shippingInformation,
    availabilityStatus = availabilityStatus,
    reviews = reviews.orEmpty().map(ProductReviewDto::toDomain),
    returnPolicy = returnPolicy,
    minimumOrderQuantity = minimumOrderQuantity,
    meta = meta?.toDomain(),
    images = images.orEmpty(),
    thumbnail = thumbnail
)

fun Product.toDto(): ProductDto = ProductDto(
    id = id,
    title = title,
    description = description,
    category = category,
    price = price,
    discountPercentage = discountPercentage,
    rating = rating,
    stock = stock,
    tags = tags,
    brand = brand,
    sku = sku,
    weight = weight,
    dimensions = dimensions?.toDto(),
    warrantyInformation = warrantyInformation,
    shippingInformation = shippingInformation,
    availabilityStatus = availabilityStatus,
    reviews = reviews.map(ProductReview::toDto),
    returnPolicy = returnPolicy,
    minimumOrderQuantity = minimumOrderQuantity,
    meta = meta?.toDto(),
    images = images,
    thumbnail = thumbnail
)

private fun ProductDimensionsDto.toDomain() = ProductDimensions(width, height, depth)
private fun ProductMetaDto.toDomain() = ProductMeta(createdAt, updatedAt, barcode, qrCode)
private fun ProductReviewDto.toDomain() = ProductReview(rating, comment, date, reviewerName)
private fun ProductDimensions.toDto() = ProductDimensionsDto(width, height, depth)
private fun ProductMeta.toDto() = ProductMetaDto(createdAt, updatedAt, barcode, qrCode)
private fun ProductReview.toDto() = ProductReviewDto(rating, comment, date, reviewerName)
