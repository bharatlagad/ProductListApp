package com.bharatlagad.productlistapp.domain.model

data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val discountPercentage: Double,
    val rating: Double,
    val stock: Int,
    val tags: List<String>,
    val brand: String?,
    val sku: String,
    val weight: Double,
    val dimensions: ProductDimensions?,
    val warrantyInformation: String,
    val shippingInformation: String,
    val availabilityStatus: String,
    val reviews: List<ProductReview>,
    val returnPolicy: String,
    val minimumOrderQuantity: Int,
    val meta: ProductMeta?,
    val images: List<String>,
    val thumbnail: String
) {
    val discountedPrice: Double
        get() = price * (1.0 - discountPercentage / 100.0)

    val gallery: List<String>
        get() = (images + thumbnail).filter(String::isNotBlank).distinct()
}

data class ProductDimensions(
    val width: Double,
    val height: Double,
    val depth: Double
)

data class ProductReview(
    val rating: Int,
    val comment: String,
    val date: String,
    val reviewerName: String
)

data class ProductMeta(
    val createdAt: String,
    val updatedAt: String,
    val barcode: String,
    val qrCode: String
)

data class ProductLoadResult(
    val products: List<Product>,
    val isFromCache: Boolean = false,
    val message: String? = null
)
