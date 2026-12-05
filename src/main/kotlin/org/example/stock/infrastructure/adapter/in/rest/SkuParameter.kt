package org.example.stock.infrastructure.adapter.`in`.rest

import io.ktor.openapi.Parameters
import io.ktor.openapi.jsonSchema

/** Paramètre de chemin {sku} commun aux routes d'un produit. */
internal fun Parameters.Builder.skuParameter() {
    path("sku") {
        description = "Référence unique du produit (Stock Keeping Unit)"
        schema = jsonSchema<String>()
    }
}
