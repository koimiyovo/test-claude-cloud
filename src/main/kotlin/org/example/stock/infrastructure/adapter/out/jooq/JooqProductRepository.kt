package org.example.stock.infrastructure.adapter.`out`.jooq

import org.example.stock.infrastructure.adapter.`out`.jooq.generated.tables.records.ProductsRecord
import org.example.stock.infrastructure.adapter.`out`.jooq.generated.tables.references.PRODUCTS
import org.example.stock.application.port.out.ProductRepository
import org.example.stock.domain.exception.ConcurrentModification
import org.example.stock.domain.exception.ProductAlreadyExists
import org.example.stock.domain.exception.ProductNotFound
import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku
import org.jooq.DSLContext

/** Adaptateur secondaire : persiste les produits dans PostgreSQL via jOOQ, avec verrou optimiste. */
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

    override fun add(product: Product): Product {
        val inserted = dsl.insertInto(PRODUCTS)
            .set(PRODUCTS.SKU, product.sku.value)
            .set(PRODUCTS.NAME, product.name)
            .set(PRODUCTS.QUANTITY, product.quantity.value)
            .set(PRODUCTS.VERSION, 0L)
            .onConflictDoNothing()
            .execute()
        if (inserted == 0) throw ProductAlreadyExists(product.sku)
        return product.copy(version = 0)
    }

    /** Un seul UPDATE conditionnel par la version : atomique, sans transaction explicite. */
    override fun update(product: Product): Product {
        val updated = dsl.update(PRODUCTS)
            .set(PRODUCTS.NAME, product.name)
            .set(PRODUCTS.QUANTITY, product.quantity.value)
            .set(PRODUCTS.VERSION, PRODUCTS.VERSION.plus(1))
            .where(PRODUCTS.SKU.eq(product.sku.value))
            .and(PRODUCTS.VERSION.eq(product.version))
            .execute()
        if (updated == 0) {
            val exists = dsl.fetchExists(PRODUCTS, PRODUCTS.SKU.eq(product.sku.value))
            throw if (exists) ConcurrentModification(product.sku) else ProductNotFound(product.sku)
        }
        return product.copy(version = product.version + 1)
    }

    private fun ProductsRecord.toDomain() = Product(Sku(sku), name, Quantity(quantity ?: 0), version ?: 0)
}
