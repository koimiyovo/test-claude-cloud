package org.example.stock.domain.exception

import org.example.stock.domain.model.Sku

class ProductNotFound(sku: Sku) : DomainException("Produit introuvable : $sku")
