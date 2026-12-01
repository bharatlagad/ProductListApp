package com.bharatlagad.productlistapp.data.remote.dto

data class ProductResponseDto(
    val products: List<ProductDto> = emptyList(),
    val total: Int = 0,
    val skip: Int = 0,
    val limit: Int = 0
)

data class ProductDto(
    val id: Int = 0,
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val price: Double = 0.0,
    val discountPercentage: Double = 0.0,
    val rating: Double = 0.0,
    val stock: Int = 0,
    val tags: List<String>? = emptyList(),
    val brand: String? = null,
    val sku: String = "",
    val weight: Double = 0.0,
    val dimensions: ProductDimensionsDto? = null,
    val warrantyInformation: String = "",
    val shippingInformation: String = "",
    val availabilityStatus: String = "",
    val reviews: List<ProductReviewDto>? = emptyList(),
    val returnPolicy: String = "",
    val minimumOrderQuantity: Int = 1,
    val meta: ProductMetaDto? = null,
    val images: List<String>? = emptyList(),
    val thumbnail: String = ""
)

data class ProductDimensionsDto(
    val width: Double = 0.0,
    val height: Double = 0.0,
    val depth: Double = 0.0
)

data class ProductReviewDto(
    val rating: Int = 0,
    val comment: String = "",
    val date: String = "",
    val reviewerName: String = "",
    val reviewerEmail: String? = null
)

data class ProductMetaDto(
    val createdAt: String = "",
    val updatedAt: String = "",
    val barcode: String = "",
    val qrCode: String = ""
)
