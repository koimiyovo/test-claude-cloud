package org.example.stock.application

import org.example.stock.application.service.StockService
import org.example.stock.domain.exception.InsufficientStock
import org.example.stock.domain.exception.ProductAlreadyExists
import org.example.stock.domain.exception.ProductNotFound
import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku
import org.example.stock.infrastructure.adapter.out.memory.InMemoryProductRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class StockServiceTest {
    private val service = StockService(InMemoryProductRepository())
    private val sku = Sku("A1")

    @Test
    fun `reception puis expedition met a jour le stock`() {
        service.register(sku, "Vis")
        service.receive(sku, Quantity(10))
        assertEquals(Quantity(7), service.ship(sku, Quantity(3)).quantity)
    }

    @Test
    fun `expedition au dela du stock est refusee`() {
        service.register(sku, "Vis")
        service.receive(sku, Quantity(2))
        assertFailsWith<InsufficientStock> { service.ship(sku, Quantity(5)) }
    }

    @Test
    fun `doublon et produit inconnu`() {
        service.register(sku, "Vis")
        assertFailsWith<ProductAlreadyExists> { service.register(sku, "Autre") }
        assertFailsWith<ProductNotFound> { service.find(Sku("ZZ")) }
    }
}
