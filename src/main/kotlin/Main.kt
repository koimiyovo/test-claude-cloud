import org.example.stock.application.service.StockService
import org.example.stock.infrastructure.adapter.`in`.cli.StockCli
import org.example.stock.infrastructure.adapter.out.memory.InMemoryProductRepository

/** Composition root : seul endroit qui connaît à la fois les adaptateurs et le cœur. */
fun main() {
    val service = StockService(InMemoryProductRepository())
    StockCli(register = service, receive = service, ship = service, query = service).run()
}
