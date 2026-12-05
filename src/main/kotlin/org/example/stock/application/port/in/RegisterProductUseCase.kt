package org.example.stock.application.port.`in`

import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Sku

interface RegisterProductUseCase {
    fun register(sku: Sku, name: String): Product
}
