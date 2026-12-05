package org.example.stock.application.port.`in`

import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku

interface RegisterProductUseCase {
    fun register(sku: Sku, name: String): Product
}

interface ReceiveStockUseCase {
    fun receive(sku: Sku, amount: Quantity): Product
}

interface ShipStockUseCase {
    fun ship(sku: Sku, amount: Quantity): Product
}

interface QueryStockUseCase {
    fun find(sku: Sku): Product
    fun listAll(): List<Product>
}
