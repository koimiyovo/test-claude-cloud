package org.example.stock.infrastructure.adapter.out.memory

import org.example.stock.application.port.out.ProductRepository
import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Sku
import java.util.concurrent.ConcurrentHashMap

class InMemoryProductRepository : ProductRepository {
    private val store = ConcurrentHashMap<Sku, Product>()

    override fun findBySku(sku: Sku): Product? = store[sku]
    override fun findAll(): List<Product> = store.values.sortedBy { it.sku.value }
    override fun save(product: Product): Product = product.also { store[it.sku] = it }
}
