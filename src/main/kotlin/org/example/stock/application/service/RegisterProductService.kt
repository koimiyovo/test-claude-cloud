package org.example.stock.application.service

import org.example.stock.application.port.`in`.RegisterProductUseCase
import org.example.stock.application.port.out.ProductRepository
import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Sku

class RegisterProductService(
    private val products: ProductRepository,
) : RegisterProductUseCase {

    override fun register(sku: Sku, name: String): Product = products.add(Product(sku, name))
}
