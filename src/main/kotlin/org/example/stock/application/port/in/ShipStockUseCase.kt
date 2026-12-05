package org.example.stock.application.port.`in`

import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku

interface ShipStockUseCase {
    fun ship(sku: Sku, amount: Quantity): Product
}
