package org.example.stock.infrastructure.adapter.`in`.rest

import io.ktor.http.ContentType
import io.ktor.openapi.OpenApiInfo
import io.ktor.server.plugins.swagger.swaggerUI
import io.ktor.server.routing.Route
import io.ktor.server.routing.openapi.OpenApiDocSource
import io.ktor.server.routing.routingRoot

/**
 * Swagger UI sur /swagger. La spec OpenAPI est générée à chaque lecture depuis les blocs
 * `describe` des routes ; les schémas sont déduits des DTO `@Serializable`.
 */
fun Route.documentationRoutes() {
    swaggerUI("swagger") {
        info = OpenApiInfo(
            title = "API de gestion de stock",
            version = "1.0.0",
            description = "Enregistrement de produits, réceptions et expéditions de stock.",
        )
        source = OpenApiDocSource.Routing(ContentType.Application.Json) { routingRoot.descendants() }
    }
}
