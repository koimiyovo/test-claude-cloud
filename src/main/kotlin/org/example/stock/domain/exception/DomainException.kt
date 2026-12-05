package org.example.stock.domain.exception

sealed class DomainException(message: String) : RuntimeException(message)
