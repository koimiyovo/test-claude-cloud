package org.example.stock.infrastructure.adapter.`in`.rest

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.routing.routing
import org.example.stock.application.port.`in`.QueryStockUseCase
import org.example.stock.application.port.`in`.ReceiveStockUseCase
import org.example.stock.application.port.`in`.RegisterProductUseCase
import org.example.stock.application.port.`in`.ShipStockUseCase
import org.example.stock.infrastructure.adapter.`in`.rest.dto.ErrorResponse
import org.example.stock.domain.exception.DomainException
import org.example.stock.domain.exception.ConcurrentModification
import org.example.stock.domain.exception.InsufficientStock
import org.example.stock.domain.exception.ProductAlreadyExists
import org.example.stock.domain.exception.ProductNotFound

fun Application.stockModule(
    register: RegisterProductUseCase,
    receive: ReceiveStockUseCase,
    ship: ShipStockUseCase,
    query: QueryStockUseCase,
) {
    install(ContentNegotiation) { json() }
    install(StatusPages) {
        exception<DomainException> { call, cause ->
            val status = when (cause) {
                is ProductNotFound -> HttpStatusCode.NotFound
                is ProductAlreadyExists, is InsufficientStock, is ConcurrentModification -> HttpStatusCode.Conflict
            }
            call.respond(status, ErrorResponse(cause.message.orEmpty()))
        }
        exception<IllegalArgumentException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(cause.message.orEmpty()))
        }
        exception<BadRequestException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("Requête invalide"))
        }
    }
    routing {
        documentationRoutes()
        stockRoutes(register, receive, ship, query)
    }
}
