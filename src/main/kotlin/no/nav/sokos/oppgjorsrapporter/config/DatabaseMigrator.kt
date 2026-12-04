package no.nav.sokos.oppgjorsrapporter.config

import javax.sql.DataSource
import mu.KotlinLogging
import org.flywaydb.core.api.output.MigrateOutput
import org.flywaydb.database.postgresql.PostgreSQLConfigurationExtension

private val logger = KotlinLogging.logger {}

fun migrateDatabase(dataSource: DataSource, applicationState: ApplicationState) {
    val migrationsResult =
        org.flywaydb.core.Flyway.configure()
            .apply {
                val pgConfig = getConfigurationExtension(PostgreSQLConfigurationExtension::class.java)
                pgConfig.isTransactionalLock = false
            }
            .locations("classpath:db/migration")
            .callbackLocations("classpath:db/callback") // "db/callback" finnes foreløpig kun i test-classpath
            .dataSource(dataSource)
            .lockRetryCount(-1)
            .validateMigrationNaming(true)
            .sqlMigrationSeparator("__")
            .sqlMigrationPrefix("V")
            .outOfOrder(true)
            .load()
            .migrate()
    val failed: List<MigrateOutput?> = migrationsResult.failedMigrations ?: emptyList()
    applicationState.registerSystem("Flyway") { failed.filterNotNull().map { "Failed migration: " + it.filepath + " " + it.description } }
    logger.info { "Migration finished" }
}
