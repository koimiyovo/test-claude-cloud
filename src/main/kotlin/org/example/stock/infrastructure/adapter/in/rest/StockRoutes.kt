package org.example.stock.infrastructure.adapter.`in`.rest

import io.ktor.http.HttpStatusCode
import io.ktor.openapi.jsonSchema
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.RoutingContext
import io.ktor.server.routing.get
import io.ktor.server.routing.openapi.describe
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

private const val TAG = "products"

/**
 * Adaptateur primaire REST : traduit HTTP/JSON en appels aux use cases.
 * Chaque route est documentée par [describe] ; les schémas sont déduits des DTO.
 */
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
        }.describe {
            summary = "Enregistre un nouveau produit"
            tag(TAG)
            requestBody {
                required = true
                schema = jsonSchema<RegisterProductRequest>()
            }
            responses {
                HttpStatusCode.Created {
                    description = "Produit créé (quantité initiale à 0)"
                    schema = jsonSchema<ProductResponse>()
                }
                errorResponse(HttpStatusCode.BadRequest, "Requête invalide (JSON mal formé, SKU vide)")
                errorResponse(HttpStatusCode.Conflict, "Un produit avec ce SKU existe déjà")
            }
        }

        get {
            call.respond(query.listAll().map(ProductResponse::from))
        }.describe {
            summary = "Liste tous les produits (triés par SKU)"
            tag(TAG)
            responses {
                HttpStatusCode.OK {
                    description = "Liste des produits"
                    schema = jsonSchema<List<ProductResponse>>()
                }
            }
        }

        get("/{sku}") {
            call.respond(ProductResponse.from(query.find(sku())))
        }.describe {
            summary = "Retourne un produit"
            tag(TAG)
            parameters { skuParameter() }
            responses {
                HttpStatusCode.OK {
                    description = "Le produit"
                    schema = jsonSchema<ProductResponse>()
                }
                errorResponse(HttpStatusCode.NotFound, "Produit introuvable")
            }
        }

        post("/{sku}/receive") {
            val body = call.receive<QuantityRequest>()
            call.respond(ProductResponse.from(receive.receive(sku(), Quantity(body.quantity))))
        }.describe {
            summary = "Enregistre une entrée de stock"
            tag(TAG)
            parameters { skuParameter() }
            requestBody {
                required = true
                schema = jsonSchema<QuantityRequest>()
            }
            responses {
                HttpStatusCode.OK {
                    description = "Produit avec son nouveau stock"
                    schema = jsonSchema<ProductResponse>()
                }
                errorResponse(HttpStatusCode.BadRequest, "Requête invalide (JSON mal formé, quantité négative)")
                errorResponse(HttpStatusCode.NotFound, "Produit introuvable")
                errorResponse(HttpStatusCode.Conflict, "Modification concurrente du produit, réessayer")
            }
        }

        post("/{sku}/ship") {
            val body = call.receive<QuantityRequest>()
            call.respond(ProductResponse.from(ship.ship(sku(), Quantity(body.quantity))))
        }.describe {
            summary = "Enregistre une sortie de stock"
            tag(TAG)
            parameters { skuParameter() }
            requestBody {
                required = true
                schema = jsonSchema<QuantityRequest>()
            }
            responses {
                HttpStatusCode.OK {
                    description = "Produit avec son nouveau stock"
                    schema = jsonSchema<ProductResponse>()
                }
                errorResponse(HttpStatusCode.BadRequest, "Requête invalide (JSON mal formé, quantité négative)")
                errorResponse(HttpStatusCode.NotFound, "Produit introuvable")
                errorResponse(HttpStatusCode.Conflict, "Stock insuffisant ou modification concurrente du produit")
            }
        }
    }
}

private fun RoutingContext.sku() = Sku(call.parameters["sku"].orEmpty())
