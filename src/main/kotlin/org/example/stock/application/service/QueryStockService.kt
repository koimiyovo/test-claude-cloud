package org.example.stock.application.service

import org.example.stock.application.port.`in`.QueryStockUseCase
import org.example.stock.application.port.out.ProductRepository
import org.example.stock.domain.exception.ProductNotFound
import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Sku

class QueryStockService(
    private val products: ProductRepository,
) : QueryStockUseCase {

    override fun find(sku: Sku): Product = products.findBySku(sku) ?: throw ProductNotFound(sku)

    override fun listAll(): List<Product> = products.findAll()
}
