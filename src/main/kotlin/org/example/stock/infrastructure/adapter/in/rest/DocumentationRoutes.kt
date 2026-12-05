package org.example.stock.infrastructure.adapter.`in`.rest

import io.ktor.server.plugins.swagger.swaggerUI
import io.ktor.server.routing.Route

/** Swagger UI sur /swagger, alimenté par la spécification OpenAPI embarquée en ressource. */
fun Route.documentationRoutes() {
    swaggerUI(path = "swagger", swaggerFile = "openapi/documentation.yaml")
}
