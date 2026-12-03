package io.github.dmlleto.flashcards

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import javax.sql.DataSource

private const val CONNECTION_TIMEOUT_SEC_CHECK = 3

// Full context on a fresh PostgreSQL: every changeset is applied
@Import(TestcontainersConfiguration::class)
@SpringBootTest
class ApplicationSmokeTest(@Autowired private val dataSource: DataSource) {


    @Test
    @DisplayName("check that context starts, connects to the database and runs migrations")
    fun startConnectsAndAppliesMigrations() {
        val applied = dataSource.connection.use { connection ->
            connection.isValid(CONNECTION_TIMEOUT_SEC_CHECK)
        }
        assertThat(applied).isTrue
    }
}
