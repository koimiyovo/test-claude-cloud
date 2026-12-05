package org.example.stock.infrastructure.adapter.`out`.jooq

import org.example.stock.application.service.ShipStockService
import org.example.stock.domain.exception.ConcurrentModification
import org.example.stock.domain.exception.ProductAlreadyExists
import org.example.stock.domain.exception.ProductNotFound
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
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Test d'intégration contre un vrai PostgreSQL lancé par Testcontainers.
 * Docker est requis : sans lui, le test échoue. La table `products` est vidée avant chaque test.
 */
@Testcontainers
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
    fun `add puis findBySku restitue le produit`() {
        repository.add(Product(Sku("A1"), "Vis", Quantity(10)))
        assertEquals(Product(Sku("A1"), "Vis", Quantity(10), version = 0), repository.findBySku(Sku("A1")))
    }

    @Test
    fun `findBySku retourne null si inconnu`() {
        assertNull(repository.findBySku(Sku("ZZ")))
    }

    @Test
    fun `add refuse un doublon`() {
        repository.add(Product(Sku("A1"), "Vis"))
        assertFailsWith<ProductAlreadyExists> { repository.add(Product(Sku("A1"), "Autre")) }
        assertEquals("Vis", repository.findBySku(Sku("A1"))!!.name)
    }

    @Test
    fun `update ecrit les changements et incremente la version`() {
        repository.add(Product(Sku("A1"), "Vis", Quantity(10)))
        val loaded = repository.findBySku(Sku("A1"))!!
        val updated = repository.update(loaded.copy(name = "Vis inox", quantity = Quantity(3)))
        assertEquals(1, updated.version)
        assertEquals(Product(Sku("A1"), "Vis inox", Quantity(3), version = 1), repository.findBySku(Sku("A1")))
        assertEquals(1, repository.findAll().size)
    }

    @Test
    fun `update sur une copie perimee est refuse sans rien ecraser`() {
        repository.add(Product(Sku("A1"), "Vis", Quantity(10)))
        val first = repository.findBySku(Sku("A1"))!!
        val second = repository.findBySku(Sku("A1"))!!
        repository.update(first.receive(Quantity(5)))
        assertFailsWith<ConcurrentModification> { repository.update(second.ship(Quantity(10))) }
        assertEquals(Quantity(15), repository.findBySku(Sku("A1"))!!.quantity)
    }

    @Test
    fun `update d'un produit inconnu leve ProductNotFound`() {
        assertFailsWith<ProductNotFound> { repository.update(Product(Sku("ZZ"), "Inconnu")) }
    }

    @Test
    fun `expeditions concurrentes ne perdent aucune mise a jour`() {
        val total = 20
        repository.add(Product(Sku("A1"), "Vis", Quantity(total)))
        val shipService = ShipStockService(repository)
        val pool = Executors.newFixedThreadPool(total)
        val start = CountDownLatch(1)
        val outcomes = (1..total).map {
            pool.submit(Callable {
                start.await()
                runCatching { shipService.ship(Sku("A1"), Quantity(1)) }
            })
        }
        start.countDown()
        val results = outcomes.map { it.get(30, TimeUnit.SECONDS) }
        pool.shutdown()

        val successes = results.count { it.isSuccess }
        // Chaque échec est un conflit de version, jamais une mise à jour silencieusement perdue.
        assertTrue(results.filter { it.isFailure }.all { it.exceptionOrNull() is ConcurrentModification })
        assertEquals(total - successes, repository.findBySku(Sku("A1"))!!.quantity.value)
    }

    @Test
    fun `findAll est trie par sku`() {
        repository.add(Product(Sku("B2"), "Ecrou"))
        repository.add(Product(Sku("A1"), "Vis"))
        assertEquals(listOf("A1", "B2"), repository.findAll().map { it.sku.value })
    }
}
