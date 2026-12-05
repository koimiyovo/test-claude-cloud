package org.example.stock.application

import org.example.stock.application.service.QueryStockService
import org.example.stock.application.service.ReceiveStockService
import org.example.stock.application.service.RegisterProductService
import org.example.stock.application.service.ShipStockService
import org.example.stock.domain.exception.InsufficientStock
import org.example.stock.domain.exception.ProductAlreadyExists
import org.example.stock.domain.exception.ProductNotFound
import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku
import org.example.stock.infrastructure.adapter.out.memory.InMemoryProductRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class StockUseCasesTest {
    private val products = InMemoryProductRepository()
    private val register = RegisterProductService(products)
    private val receive = ReceiveStockService(products)
    private val ship = ShipStockService(products)
    private val query = QueryStockService(products)
    private val sku = Sku("A1")

    @Test
    fun `reception puis expedition met a jour le stock`() {
        register.register(sku, "Vis")
        receive.receive(sku, Quantity(10))
        assertEquals(Quantity(7), ship.ship(sku, Quantity(3)).quantity)
    }

    @Test
    fun `expedition au dela du stock est refusee`() {
        register.register(sku, "Vis")
        receive.receive(sku, Quantity(2))
        assertFailsWith<InsufficientStock> { ship.ship(sku, Quantity(5)) }
    }

    @Test
    fun `doublon et produit inconnu`() {
        register.register(sku, "Vis")
        assertFailsWith<ProductAlreadyExists> { register.register(sku, "Autre") }
        assertFailsWith<ProductNotFound> { query.find(Sku("ZZ")) }
    }
}
