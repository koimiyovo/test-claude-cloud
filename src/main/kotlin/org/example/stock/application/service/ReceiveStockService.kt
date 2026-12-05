package org.example.stock.application.service

import org.example.stock.application.port.`in`.ReceiveStockUseCase
import org.example.stock.application.port.out.ProductRepository
import org.example.stock.domain.exception.ProductNotFound
import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku

class ReceiveStockService(
    private val products: ProductRepository,
) : ReceiveStockUseCase {

    override fun receive(sku: Sku, amount: Quantity): Product {
        val product = products.findBySku(sku) ?: throw ProductNotFound(sku)
        return products.update(product.receive(amount))
    }
}
