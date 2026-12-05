package org.example.stock.infrastructure.adapter.`in`.rest

import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.RoutingContext
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import org.example.stock.application.port.`in`.QueryStockUseCase
import org.example.stock.application.port.`in`.ReceiveStockUseCase
import org.example.stock.application.port.`in`.RegisterProductUseCase
import org.example.stock.application.port.`in`.ShipStockUseCase
import org.example.stock.infrastructure.adapter.`in`.rest.dto.ProductResponse
import org.example.stock.infrastructure.adapter.`in`.rest.dto.QuantityRequest
import org.example.stock.infrastructure.adapter.`in`.rest.dto.RegisterProductRequest
import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku

/** Adaptateur primaire REST : traduit HTTP/JSON en appels aux use cases. */
fun Route.stockRoutes(
    register: RegisterProductUseCase,
    receive: ReceiveStockUseCase,
    ship: ShipStockUseCase,
    query: QueryStockUseCase,
) {
    route("/api/v1/products") {
        post {
            val body = call.receive<RegisterProductRequest>()
            val product = register.register(Sku(body.sku), body.name)
            call.respond(HttpStatusCode.Created, ProductResponse.from(product))
        }
        get {
            call.respond(query.listAll().map(ProductResponse::from))
        }
        get("/{sku}") {
            call.respond(ProductResponse.from(query.find(sku())))
        }
        post("/{sku}/receive") {
            val body = call.receive<QuantityRequest>()
            call.respond(ProductResponse.from(receive.receive(sku(), Quantity(body.quantity))))
        }
        post("/{sku}/ship") {
            val body = call.receive<QuantityRequest>()
            call.respond(ProductResponse.from(ship.ship(sku(), Quantity(body.quantity))))
        }
    }
}

private fun RoutingContext.sku() = Sku(call.parameters["sku"].orEmpty())
