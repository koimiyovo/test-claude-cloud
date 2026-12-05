package org.example.stock.application.port.out

import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Sku

interface ProductRepository {
    fun findBySku(sku: Sku): Product?
    fun findAll(): List<Product>
    fun save(product: Product): Product
}
