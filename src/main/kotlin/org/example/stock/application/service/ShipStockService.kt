package org.example.stock.application.service

import org.example.stock.application.port.`in`.ShipStockUseCase
import org.example.stock.application.port.out.ProductRepository
import org.example.stock.domain.exception.ProductNotFound
import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku

class ShipStockService(
    private val products: ProductRepository,
) : ShipStockUseCase {

    override fun ship(sku: Sku, amount: Quantity): Product {
        val product = products.findBySku(sku) ?: throw ProductNotFound(sku)
        return products.update(product.ship(amount))
    }
}
