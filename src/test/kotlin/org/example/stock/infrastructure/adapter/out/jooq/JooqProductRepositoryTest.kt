package org.example.stock.infrastructure.adapter.`out`.jooq

import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.TestInstance
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Test d'intégration contre un vrai PostgreSQL. Ignoré si `TEST_DB_URL` n'est pas défini
 * (variables : TEST_DB_URL, TEST_DB_USER, TEST_DB_PASSWORD). La table `products` est vidée avant chaque test.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class JooqProductRepositoryTest {
    private var database: PostgresDatabase? = null
    private lateinit var repository: JooqProductRepository

    @BeforeAll
    fun connect() {
        val url = System.getenv("TEST_DB_URL")
        assumeTrue(url != null, "TEST_DB_URL non défini : test PostgreSQL ignoré")
        database = PostgresDatabase(url, System.getenv("TEST_DB_USER").orEmpty(), System.getenv("TEST_DB_PASSWORD").orEmpty())
        repository = JooqProductRepository(database!!.dsl)
    }

    @AfterAll
    fun disconnect() {
        database?.close()
    }

    @BeforeEach
    fun clean() {
        database!!.dsl.execute("TRUNCATE products")
    }

    @Test
    fun `save puis findBySku restitue le produit`() {
        repository.save(Product(Sku("A1"), "Vis", Quantity(10)))
        assertEquals(Product(Sku("A1"), "Vis", Quantity(10)), repository.findBySku(Sku("A1")))
    }

    @Test
    fun `findBySku retourne null si inconnu`() {
        assertNull(repository.findBySku(Sku("ZZ")))
    }

    @Test
    fun `save met a jour un produit existant`() {
        repository.save(Product(Sku("A1"), "Vis", Quantity(10)))
        repository.save(Product(Sku("A1"), "Vis inox", Quantity(3)))
        assertEquals(Product(Sku("A1"), "Vis inox", Quantity(3)), repository.findBySku(Sku("A1")))
        assertEquals(1, repository.findAll().size)
    }

    @Test
    fun `findAll est trie par sku`() {
        repository.save(Product(Sku("B2"), "Ecrou"))
        repository.save(Product(Sku("A1"), "Vis"))
        assertEquals(listOf("A1", "B2"), repository.findAll().map { it.sku.value })
    }
}
