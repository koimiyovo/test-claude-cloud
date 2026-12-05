package org.example.stock.infrastructure.adapter.out.memory

import org.example.stock.domain.exception.ConcurrentModification
import org.example.stock.domain.exception.ProductAlreadyExists
import org.example.stock.domain.exception.ProductNotFound
import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class InMemoryProductRepositoryTest {
    private val repository = InMemoryProductRepository()
    private val sku = Sku("A1")

    @Test
    fun `update incremente la version`() {
        repository.add(Product(sku, "Vis"))
        val loaded = repository.findBySku(sku)!!
        val updated = repository.update(loaded.receive(Quantity(5)))
        assertEquals(1, updated.version)
        assertEquals(updated, repository.findBySku(sku))
    }

    @Test
    fun `update sur une copie perimee est refuse`() {
        repository.add(Product(sku, "Vis"))
        val first = repository.findBySku(sku)!!
        val second = repository.findBySku(sku)!!
        repository.update(first.receive(Quantity(5)))
        assertFailsWith<ConcurrentModification> { repository.update(second.receive(Quantity(7))) }
        assertEquals(Quantity(5), repository.findBySku(sku)!!.quantity)
    }

    @Test
    fun `add refuse un doublon et update un produit inconnu`() {
        repository.add(Product(sku, "Vis"))
        assertFailsWith<ProductAlreadyExists> { repository.add(Product(sku, "Autre")) }
        assertFailsWith<ProductNotFound> { repository.update(Product(Sku("ZZ"), "Inconnu")) }
    }
}
