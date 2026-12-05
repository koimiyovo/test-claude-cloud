package org.example.stock.domain.exception

import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku

sealed class DomainException(message: String) : RuntimeException(message)

class ProductNotFound(sku: Sku) : DomainException("Produit introuvable : $sku")

class ProductAlreadyExists(sku: Sku) : DomainException("Produit déjà existant : $sku")

class InsufficientStock(sku: Sku, available: Quantity, requested: Quantity) :
    DomainException("Stock insuffisant pour $sku : ${available.value} disponible(s), ${requested.value} demandé(s)")
