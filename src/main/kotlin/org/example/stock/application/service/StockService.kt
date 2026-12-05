package org.example.stock.application.service

import org.example.stock.application.port.`in`.QueryStockUseCase
import org.example.stock.application.port.`in`.ReceiveStockUseCase
import org.example.stock.application.port.`in`.RegisterProductUseCase
import org.example.stock.application.port.`in`.ShipStockUseCase
import org.example.stock.application.port.out.ProductRepository
import org.example.stock.domain.exception.ProductAlreadyExists
import org.example.stock.domain.exception.ProductNotFound
import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku

/** Implémente les ports entrants en orchestrant le domaine via les ports sortants. */
class StockService(
    private val products: ProductRepository,
) : RegisterProductUseCase, ReceiveStockUseCase, ShipStockUseCase, QueryStockUseCase {

    override fun register(sku: Sku, name: String): Product {
        if (products.findBySku(sku) != null) throw ProductAlreadyExists(sku)
        return products.save(Product(sku, name))
    }

    override fun receive(sku: Sku, amount: Quantity): Product =
        products.save(load(sku).receive(amount))

    override fun ship(sku: Sku, amount: Quantity): Product =
        products.save(load(sku).ship(amount))

    override fun find(sku: Sku): Product = load(sku)

    override fun listAll(): List<Product> = products.findAll()

    private fun load(sku: Sku) = products.findBySku(sku) ?: throw ProductNotFound(sku)
}
