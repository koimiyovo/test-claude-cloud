import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import org.example.stock.application.port.out.ProductRepository
import org.example.stock.application.service.QueryStockService
import org.example.stock.application.service.ReceiveStockService
import org.example.stock.application.service.RegisterProductService
import org.example.stock.application.service.ShipStockService
import org.example.stock.infrastructure.adapter.`in`.cli.StockCli
import org.example.stock.infrastructure.adapter.`in`.rest.stockModule
import org.example.stock.infrastructure.adapter.out.jooq.JooqProductRepository
import org.example.stock.infrastructure.adapter.out.jooq.PostgresDatabase
import org.example.stock.infrastructure.adapter.out.memory.InMemoryProductRepository

/**
 * Composition root : seul endroit qui connaît à la fois les adaptateurs et le cœur.
 *
 * - Persistance : PostgreSQL si `DB_URL` est défini (avec `DB_USER` et `DB_PASSWORD`), sinon mémoire.
 * - Entrée : API REST (port 8080 ou `PORT`) ; avec l'argument `cli`, interface en ligne de commande.
 */
fun main(args: Array<String>) {
    val database = System.getenv("DB_URL")?.let {
        PostgresDatabase(it, System.getenv("DB_USER").orEmpty(), System.getenv("DB_PASSWORD").orEmpty())
    }
    val products: ProductRepository = database?.let { JooqProductRepository(it.dsl) } ?: InMemoryProductRepository()
    println(if (database != null) "Persistance : PostgreSQL" else "Persistance : mémoire (DB_URL non défini)")

    val register = RegisterProductService(products)
    val receive = ReceiveStockService(products)
    val ship = ShipStockService(products)
    val query = QueryStockService(products)

    try {
        if (args.firstOrNull() == "cli") {
            StockCli(register, receive, ship, query).run()
        } else {
            val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
            embeddedServer(Netty, port = port) {
                stockModule(register, receive, ship, query)
            }.start(wait = true)
        }
    } finally {
        database?.close()
    }
}
