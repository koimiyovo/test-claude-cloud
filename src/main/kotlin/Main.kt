import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import org.example.stock.application.service.QueryStockService
import org.example.stock.application.service.ReceiveStockService
import org.example.stock.application.service.RegisterProductService
import org.example.stock.application.service.ShipStockService
import org.example.stock.infrastructure.adapter.`in`.cli.StockCli
import org.example.stock.infrastructure.adapter.`in`.rest.stockModule
import org.example.stock.infrastructure.adapter.out.memory.InMemoryProductRepository

/**
 * Composition root : seul endroit qui connaît à la fois les adaptateurs et le cœur.
 * Sans argument : API REST (port 8080 ou PORT). Avec l'argument `cli` : interface en ligne de commande.
 */
fun main(args: Array<String>) {
    val products = InMemoryProductRepository()
    val register = RegisterProductService(products)
    val receive = ReceiveStockService(products)
    val ship = ShipStockService(products)
    val query = QueryStockService(products)

    if (args.firstOrNull() == "cli") {
        StockCli(register, receive, ship, query).run()
    } else {
        val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
        embeddedServer(Netty, port = port) {
            stockModule(register, receive, ship, query)
        }.start(wait = true)
    }
}
