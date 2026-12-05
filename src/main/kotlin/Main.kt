import org.example.stock.application.service.QueryStockService
import org.example.stock.application.service.ReceiveStockService
import org.example.stock.application.service.RegisterProductService
import org.example.stock.application.service.ShipStockService
import org.example.stock.infrastructure.adapter.`in`.cli.StockCli
import org.example.stock.infrastructure.adapter.out.memory.InMemoryProductRepository

/** Composition root : seul endroit qui connaît à la fois les adaptateurs et le cœur. */
fun main() {
    val products = InMemoryProductRepository()
    StockCli(
        register = RegisterProductService(products),
        receive = ReceiveStockService(products),
        ship = ShipStockService(products),
        query = QueryStockService(products),
    ).run()
}
