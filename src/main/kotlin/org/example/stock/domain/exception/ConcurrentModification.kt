package org.example.stock.domain.exception

import org.example.stock.domain.model.Sku

class ConcurrentModification(sku: Sku) :
    DomainException("Le produit $sku a été modifié par une autre opération, veuillez réessayer")
