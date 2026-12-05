package org.example.stock.domain.exception

import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku

class InsufficientStock(sku: Sku, available: Quantity, requested: Quantity) :
    DomainException("Stock insuffisant pour $sku : ${available.value} disponible(s), ${requested.value} demandé(s)")
