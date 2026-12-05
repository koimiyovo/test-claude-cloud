package org.example.stock.infrastructure.adapter.`in`.rest

import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import org.example.stock.application.service.QueryStockService
import org.example.stock.application.service.ReceiveStockService
import org.example.stock.application.service.RegisterProductService
import org.example.stock.application.service.ShipStockService
import org.example.stock.infrastructure.adapter.out.memory.InMemoryProductRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class StockRoutesTest {
    private fun withApp(block: suspend ApplicationTestBuilder.() -> Unit) = testApplication {
        val products = InMemoryProductRepository()
        application {
            stockModule(
                RegisterProductService(products),
                ReceiveStockService(products),
                ShipStockService(products),
                QueryStockService(products),
            )
        }
        block()
    }

    private suspend fun ApplicationTestBuilder.postJson(url: String, json: String) =
        client.post(url) {
            contentType(ContentType.Application.Json)
            setBody(json)
        }

    @Test
    fun `cycle complet creation reception expedition`() = withApp {
        assertEquals(HttpStatusCode.Created, postJson("/api/v1/products", """{"sku":"A1","name":"Vis"}""").status)
        postJson("/api/v1/products/A1/receive", """{"quantity":10}""")
        val shipped = postJson("/api/v1/products/A1/ship", """{"quantity":4}""")
        assertEquals(HttpStatusCode.OK, shipped.status)
        assertEquals("""{"sku":"A1","name":"Vis","quantity":6}""", shipped.bodyAsText())
        assertEquals("""{"sku":"A1","name":"Vis","quantity":6}""", client.get("/api/v1/products/A1").bodyAsText())
    }

    @Test
    fun `erreurs metier traduites en codes HTTP`() = withApp {
        assertEquals(HttpStatusCode.NotFound, client.get("/api/v1/products/ZZ").status)
        postJson("/api/v1/products", """{"sku":"A1","name":"Vis"}""")
        assertEquals(HttpStatusCode.Conflict, postJson("/api/v1/products", """{"sku":"A1","name":"Vis"}""").status)
        assertEquals(HttpStatusCode.Conflict, postJson("/api/v1/products/A1/ship", """{"quantity":1}""").status)
    }

    @Test
    fun `entrees invalides donnent 400`() = withApp {
        assertEquals(HttpStatusCode.BadRequest, postJson("/api/v1/products", """{"sku":"","name":"Vis"}""").status)
        assertEquals(HttpStatusCode.BadRequest, postJson("/api/v1/products", "pas du json").status)
        postJson("/api/v1/products", """{"sku":"A1","name":"Vis"}""")
        assertEquals(HttpStatusCode.BadRequest, postJson("/api/v1/products/A1/receive", """{"quantity":-5}""").status)
    }
}
