package com.bharatlagad.productlistapp

import com.bharatlagad.productlistapp.data.mapper.toDomain
import com.bharatlagad.productlistapp.data.remote.dto.ProductDto
import com.bharatlagad.productlistapp.data.remote.dto.ProductDimensionsDto
import com.bharatlagad.productlistapp.data.remote.dto.ProductMetaDto
import com.bharatlagad.productlistapp.data.remote.dto.ProductReviewDto
import com.bharatlagad.productlistapp.domain.model.Product
import com.bharatlagad.productlistapp.domain.model.ProductDimensions
import com.bharatlagad.productlistapp.domain.model.ProductMeta
import com.bharatlagad.productlistapp.domain.model.ProductReview
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProductMapperTest {

    @Test
    fun mapsProductAndNestedDetailsFromDtoToDomain() {
        val dto = ProductDto(
            id = 7,
            title = "Everyday Backpack",
            description = "A durable backpack for daily use.",
            category = "accessories",
            price = 49.95,
            discountPercentage = 12.5,
            rating = 4.7,
            stock = 18,
            tags = listOf("bags", "travel"),
            brand = "Northwind",
            sku = "ACC-NOR-BAG-007",
            weight = 1.25,
            dimensions = ProductDimensionsDto(width = 30.0, height = 42.0, depth = 14.0),
            warrantyInformation = "2 year warranty",
            shippingInformation = "Ships in 2 days",
            availabilityStatus = "In Stock",
            reviews = listOf(
                ProductReviewDto(
                    rating = 5,
                    comment = "Excellent quality.",
                    date = "2025-04-30T09:41:02.053Z",
                    reviewerName = "Alex Rivera",
                    reviewerEmail = "alex@example.test"
                )
            ),
            returnPolicy = "30 days return policy",
            minimumOrderQuantity = 2,
            meta = ProductMetaDto(
                createdAt = "2025-01-01T00:00:00.000Z",
                updatedAt = "2025-02-01T00:00:00.000Z",
                barcode = "1234567890123",
                qrCode = "https://cdn.example.test/qr.png"
            ),
            images = listOf("https://cdn.example.test/backpack.webp"),
            thumbnail = "https://cdn.example.test/backpack-thumb.webp"
        )

        assertEquals(
            Product(
                id = 7,
                title = "Everyday Backpack",
                description = "A durable backpack for daily use.",
                category = "accessories",
                price = 49.95,
                discountPercentage = 12.5,
                rating = 4.7,
                stock = 18,
                tags = listOf("bags", "travel"),
                brand = "Northwind",
                sku = "ACC-NOR-BAG-007",
                weight = 1.25,
                dimensions = ProductDimensions(width = 30.0, height = 42.0, depth = 14.0),
                warrantyInformation = "2 year warranty",
                shippingInformation = "Ships in 2 days",
                availabilityStatus = "In Stock",
                reviews = listOf(
                    ProductReview(
                        rating = 5,
                        comment = "Excellent quality.",
                        date = "2025-04-30T09:41:02.053Z",
                        reviewerName = "Alex Rivera"
                    )
                ),
                returnPolicy = "30 days return policy",
                minimumOrderQuantity = 2,
                meta = ProductMeta(
                    createdAt = "2025-01-01T00:00:00.000Z",
                    updatedAt = "2025-02-01T00:00:00.000Z",
                    barcode = "1234567890123",
                    qrCode = "https://cdn.example.test/qr.png"
                ),
                images = listOf("https://cdn.example.test/backpack.webp"),
                thumbnail = "https://cdn.example.test/backpack-thumb.webp"
            ),
            dto.toDomain()
        )
    }

    @Test
    fun mapsNullOptionalDtoFieldsToDomainDefaults() {
        val product = ProductDto(
            tags = null,
            dimensions = null,
            reviews = null,
            meta = null,
            images = null,
            brand = null
        ).toDomain()

        assertEquals(emptyList<String>(), product.tags)
        assertEquals(emptyList<ProductReview>(), product.reviews)
        assertEquals(emptyList<String>(), product.images)
        assertNull(product.brand)
        assertNull(product.dimensions)
        assertNull(product.meta)
    }
}
