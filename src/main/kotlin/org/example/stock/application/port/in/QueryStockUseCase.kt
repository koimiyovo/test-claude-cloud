package org.example.stock.application.port.`in`

import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Sku

interface QueryStockUseCase {
    fun find(sku: Sku): Product
    fun listAll(): List<Product>
}
