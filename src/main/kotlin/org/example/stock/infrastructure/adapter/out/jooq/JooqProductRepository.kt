package org.example.stock.infrastructure.adapter.`out`.jooq

import org.example.stock.infrastructure.adapter.`out`.jooq.generated.tables.records.ProductsRecord
import org.example.stock.infrastructure.adapter.`out`.jooq.generated.tables.references.PRODUCTS
import org.example.stock.application.port.out.ProductRepository
import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku
import org.jooq.DSLContext

/** Adaptateur secondaire : persiste les produits dans PostgreSQL via jOOQ. */
class JooqProductRepository(
    private val dsl: DSLContext,
) : ProductRepository {

    override fun findBySku(sku: Sku): Product? =
        dsl.selectFrom(PRODUCTS)
            .where(PRODUCTS.SKU.eq(sku.value))
            .fetchOne()
            ?.toDomain()

    override fun findAll(): List<Product> =
        dsl.selectFrom(PRODUCTS)
            .orderBy(PRODUCTS.SKU)
            .fetch()
            .map { it.toDomain() }

    override fun save(product: Product): Product {
        dsl.insertInto(PRODUCTS)
            .set(PRODUCTS.SKU, product.sku.value)
            .set(PRODUCTS.NAME, product.name)
            .set(PRODUCTS.QUANTITY, product.quantity.value)
            .onConflict(PRODUCTS.SKU)
            .doUpdate()
            .set(PRODUCTS.NAME, product.name)
            .set(PRODUCTS.QUANTITY, product.quantity.value)
            .execute()
        return product
    }

    private fun ProductsRecord.toDomain() = Product(Sku(sku), name, Quantity(quantity ?: 0))
}
