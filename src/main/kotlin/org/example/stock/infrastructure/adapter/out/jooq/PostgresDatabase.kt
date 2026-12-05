package org.example.stock.infrastructure.adapter.`out`.jooq

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.flywaydb.core.Flyway
import org.jooq.DSLContext
import org.jooq.SQLDialect
import org.jooq.impl.DSL

/** Pool de connexions PostgreSQL : applique les migrations Flyway puis expose un [DSLContext]. */
class PostgresDatabase(url: String, user: String, password: String) : AutoCloseable {
    private val dataSource = HikariDataSource(
        HikariConfig().apply {
            jdbcUrl = url
            username = user
            this.password = password
        },
    )

    init {
        Flyway.configure().dataSource(dataSource).load().migrate()
    }

    val dsl: DSLContext = DSL.using(dataSource, SQLDialect.POSTGRES)

    override fun close() = dataSource.close()
}
