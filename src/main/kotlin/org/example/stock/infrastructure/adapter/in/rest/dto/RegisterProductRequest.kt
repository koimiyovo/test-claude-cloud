package org.example.stock.infrastructure.adapter.`in`.rest.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterProductRequest(val sku: String, val name: String)
