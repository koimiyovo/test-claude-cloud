package org.example.stock.application.port.out

import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Sku

interface ProductRepository {
    fun findBySku(sku: Sku): Product?
    fun findAll(): List<Product>

    /** Insère un nouveau produit. @throws org.example.stock.domain.exception.ProductAlreadyExists si le SKU existe. */
    fun add(product: Product): Product

    /**
     * Met à jour un produit chargé auparavant (verrou optimiste) : n'écrit que si la version stockée
     * est encore celle de [product]. Retourne le produit avec sa version incrémentée.
     *
     * @throws org.example.stock.domain.exception.ConcurrentModification si le produit a changé entre-temps
     * @throws org.example.stock.domain.exception.ProductNotFound si le produit n'existe plus
     */
    fun update(product: Product): Product
}
