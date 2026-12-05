package org.example.stock.infrastructure.adapter.`in`.rest.dto

import kotlinx.serialization.Serializable
import org.example.stock.domain.model.Product

@Serializable
data class ProductResponse(val sku: String, val name: String, val quantity: Int) {
    companion object {
        fun from(product: Product) = ProductResponse(product.sku.value, product.name, product.quantity.value)
    }
}
