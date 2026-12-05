package org.example.stock.infrastructure.adapter.`out`.jooq

import org.example.stock.domain.model.Product
import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.TestInstance
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Test d'intégration contre un vrai PostgreSQL lancé par Testcontainers (Docker requis).
 * Ignoré automatiquement si Docker n'est pas disponible. La table `products` est vidée avant chaque test.
 */
@Testcontainers(disabledWithoutDocker = true)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class JooqProductRepositoryTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    private lateinit var database: PostgresDatabase
    private lateinit var repository: JooqProductRepository

    @BeforeAll
    fun connect() {
        database = PostgresDatabase(postgres.jdbcUrl, postgres.username, postgres.password)
        repository = JooqProductRepository(database.dsl)
    }

    @AfterAll
    fun disconnect() {
        database.close()
    }

    @BeforeEach
    fun clean() {
        database.dsl.execute("TRUNCATE products")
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
