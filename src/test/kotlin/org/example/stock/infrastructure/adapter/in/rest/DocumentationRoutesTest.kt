package org.example.stock.infrastructure.adapter.`in`.rest

import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import org.example.stock.application.service.QueryStockService
import org.example.stock.application.service.ReceiveStockService
import org.example.stock.application.service.RegisterProductService
import org.example.stock.application.service.ShipStockService
import org.example.stock.infrastructure.adapter.out.memory.InMemoryProductRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DocumentationRoutesTest {
    @Test
    fun `swagger UI et specification OpenAPI sont servis`() = testApplication {
        val products = InMemoryProductRepository()
        application {
            stockModule(
                RegisterProductService(products),
                ReceiveStockService(products),
                ShipStockService(products),
                QueryStockService(products),
            )
        }
        val ui = client.get("/swagger")
        assertEquals(HttpStatusCode.OK, ui.status)
        assertTrue(ui.bodyAsText().contains("swagger", ignoreCase = true))

        val spec = client.get("/swagger/documentation.yaml")
        assertEquals(HttpStatusCode.OK, spec.status)
        val body = spec.bodyAsText()
        assertTrue(body.contains("/api/v1/products/{sku}/ship"))
        // Les schémas sont déduits des DTO : chaque champ doit apparaître dans la spec.
        listOf("sku", "name", "quantity", "error").forEach { field ->
            assertTrue(body.contains("\"$field\""), "champ '$field' absent de la spec")
        }
    }
}
