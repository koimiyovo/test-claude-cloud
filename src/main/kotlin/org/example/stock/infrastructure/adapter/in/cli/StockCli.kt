package org.example.stock.infrastructure.adapter.`in`.cli

import org.example.stock.application.port.`in`.QueryStockUseCase
import org.example.stock.application.port.`in`.ReceiveStockUseCase
import org.example.stock.application.port.`in`.RegisterProductUseCase
import org.example.stock.application.port.`in`.ShipStockUseCase
import org.example.stock.domain.exception.DomainException
import org.example.stock.domain.model.Quantity
import org.example.stock.domain.model.Sku

/** Adaptateur primaire : traduit des commandes texte en appels aux use cases. */
class StockCli(
    private val register: RegisterProductUseCase,
    private val receive: ReceiveStockUseCase,
    private val ship: ShipStockUseCase,
    private val query: QueryStockUseCase,
) {
    fun run(input: () -> String? = ::readLine, output: (String) -> Unit = ::println) {
        output("Commandes : add <sku> <nom> | in <sku> <qté> | out <sku> <qté> | show <sku> | list | quit")
        while (true) {
            val line = input()?.trim() ?: return
            if (line == "quit") return
            if (line.isEmpty()) continue
            try {
                output(handle(line.split(Regex("\\s+"), limit = 3)))
            } catch (e: DomainException) {
                output("Erreur : ${e.message}")
            } catch (e: IllegalArgumentException) {
                output("Entrée invalide : ${e.message}")
            }
        }
    }

    private fun handle(args: List<String>): String = when (args[0]) {
        "add" -> register.register(Sku(args[1]), args[2]).let { "Créé : ${it.sku} (${it.name})" }
        "in" -> receive.receive(Sku(args[1]), Quantity(args[2].toInt())).let { "${it.sku} : ${it.quantity.value}" }
        "out" -> ship.ship(Sku(args[1]), Quantity(args[2].toInt())).let { "${it.sku} : ${it.quantity.value}" }
        "show" -> query.find(Sku(args[1])).let { "${it.sku} ${it.name} : ${it.quantity.value}" }
        "list" -> query.listAll().joinToString("\n") { "${it.sku} ${it.name} : ${it.quantity.value}" }
            .ifEmpty { "(aucun produit)" }
        else -> "Commande inconnue : ${args[0]}"
    }
}
