package org.example.stock.domain.model

@JvmInline
value class Sku(val value: String) {
    init {
        require(value.isNotBlank()) { "Le SKU ne peut pas être vide" }
    }

    override fun toString() = value
}
