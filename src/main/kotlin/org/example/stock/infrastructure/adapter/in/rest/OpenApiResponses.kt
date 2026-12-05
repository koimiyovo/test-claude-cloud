package org.example.stock.infrastructure.adapter.`in`.rest

import io.ktor.http.HttpStatusCode
import io.ktor.openapi.Responses
import io.ktor.openapi.jsonSchema
import org.example.stock.infrastructure.adapter.`in`.rest.dto.ErrorResponse

/** Réponse d'erreur documentée : le schéma est déduit de [ErrorResponse]. */
internal fun Responses.Builder.errorResponse(status: HttpStatusCode, text: String) {
    status {
        description = text
        schema = jsonSchema<ErrorResponse>()
    }
}
