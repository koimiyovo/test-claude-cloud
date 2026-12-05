package org.example.stock.domain.exception

import org.example.stock.domain.model.Sku

class ProductAlreadyExists(sku: Sku) : DomainException("Produit déjà existant : $sku")
