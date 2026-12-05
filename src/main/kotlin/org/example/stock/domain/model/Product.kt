package org.example.stock.domain.model

import org.example.stock.domain.exception.InsufficientStock

/** Agrégat produit : toutes les règles métier sur le stock vivent ici. */
data class Product(
    val sku: Sku,
    val name: String,
    val quantity: Quantity = Quantity.ZERO,
    /** Version de l'enregistrement persisté (verrou optimiste), incrémentée par le dépôt à chaque mise à jour. */
    val version: Long = 0,
) {
    init {
        require(name.isNotBlank()) { "Le nom du produit ne peut pas être vide" }
    }

    fun receive(amount: Quantity): Product = copy(quantity = quantity + amount)

    fun ship(amount: Quantity): Product {
        if (amount > quantity) throw InsufficientStock(sku, quantity, amount)
        return copy(quantity = quantity - amount)
    }
}
