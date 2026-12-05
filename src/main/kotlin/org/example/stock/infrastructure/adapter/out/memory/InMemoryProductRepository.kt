package org.example.stock.infrastructure.adapter.out.memory

import org.example.stock.application.port.out.ProductRepository
import org.example.stock.domain.exception.ConcurrentModification
import org.example.stock.domain.exception.ProductAlreadyExists
import org.example.stock.domain.exception.ProductNotFound
import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Sku
import java.util.concurrent.ConcurrentHashMap

class InMemoryProductRepository : ProductRepository {
    private val store = ConcurrentHashMap<Sku, Product>()

    override fun findBySku(sku: Sku): Product? = store[sku]

    override fun findAll(): List<Product> = store.values.sortedBy { it.sku.value }

    override fun add(product: Product): Product {
        val stored = product.copy(version = 0)
        if (store.putIfAbsent(stored.sku, stored) != null) throw ProductAlreadyExists(product.sku)
        return stored
    }

    override fun update(product: Product): Product {
        lateinit var updated: Product
        store.compute(product.sku) { _, current ->
            if (current == null) throw ProductNotFound(product.sku)
            if (current.version != product.version) throw ConcurrentModification(product.sku)
            product.copy(version = product.version + 1).also { updated = it }
        }
        return updated
    }
}
