package io.github.dmlleto.flashcards.persistence

import liquibase.changelog.ChangeLogParameters
import liquibase.command.CommandScope
import liquibase.command.core.UpdateCommandStep
import liquibase.command.core.UpdateTestingRollbackCommandStep
import liquibase.command.core.helpers.DbUrlConnectionArgumentsCommandStep
import liquibase.database.DatabaseFactory
import liquibase.database.jvm.JdbcConnection
import liquibase.parser.ChangeLogParserFactory
import liquibase.resource.ClassLoaderResourceAccessor
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.SoftAssertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.testcontainers.postgresql.PostgreSQLContainer
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import kotlin.io.path.extension
import kotlin.io.path.isRegularFile

// Same major version as compose.yaml and prod.
private const val POSTGRES_18 = "postgres:18"
private const val CHANGELOG_DIR = "db/changelog/card-persistence"
private const val MASTER = "$CHANGELOG_DIR/db.changelog-master.yaml"

class MigrationsTest {


    @Test
    @DisplayName("every .sql file in the changelog folder is included in changelog: $MASTER")
    fun sqlFileIncludedInChangelog() {
        val accessor = ClassLoaderResourceAccessor()
        val changeLogParser = ChangeLogParserFactory.getInstance().getParser(MASTER, accessor)
        val changeLog = changeLogParser.parse(MASTER, ChangeLogParameters(), accessor)
        val changeLogDir = Path.of(javaClass.classLoader.getResource(CHANGELOG_DIR) !!.toURI())

        val filesIncludedInLiquibase: Set<String> = changeLog.changeSets
            .map { changeSet -> Path.of(changeSet.filePath) }
            .map { changeSetPath -> Path.of(CHANGELOG_DIR).relativize(changeSetPath).toString() }
            .toSet()


        val filesOnDisk: List<String> = Files.walk(changeLogDir).use { pathStream ->
            pathStream.filter { path -> path.isRegularFile() && path.extension == "sql" }
                .map { path -> changeLogDir.relativize(path).toString() }
                .toList()
        }

        val missedFilesInChangeLog = filesOnDisk.filterNot { it in filesIncludedInLiquibase }

        SoftAssertions.assertSoftly { softAssertions ->
            softAssertions.assertThat(filesIncludedInLiquibase)
                .withFailMessage { "Change sets for Liquibase not found in: $changeLogDir" }
                .isNotEmpty()


            softAssertions.assertThat(missedFilesInChangeLog)
                .withFailMessage { "Some files missed in Liquibase change log: $missedFilesInChangeLog" }
                .isEmpty()
        }
    }

    @Test
    @DisplayName("every changeset applies, rolls back and applies again on PostgreSQL")
    fun changeSetsApplyAndRollBack() {
        val stepUpdateRollbackUpdate = UpdateTestingRollbackCommandStep.COMMAND_NAME
        PostgreSQLContainer(POSTGRES_18).use { postgres ->
            postgres.start()
            DriverManager.getConnection(postgres.jdbcUrl, postgres.username, postgres.password).use { connection ->
                val database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(JdbcConnection(connection))

                CommandScope(*stepUpdateRollbackUpdate)
                    .addArgumentValue(DbUrlConnectionArgumentsCommandStep.DATABASE_ARG, database)
                    .addArgumentValue(UpdateCommandStep.CHANGELOG_FILE_ARG, MASTER)
                    .execute()
            }
        }
    }
}
