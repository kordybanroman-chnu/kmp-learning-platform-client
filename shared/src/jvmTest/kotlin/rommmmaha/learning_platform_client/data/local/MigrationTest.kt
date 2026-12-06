package rommmmaha.learning_platform_client.data.local

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import org.junit.Rule

class MigrationTest {
  private val databasePath = Files.createTempDirectory("migration-test").resolve("test.db")

  @get:Rule
  val helper = MigrationTestHelper(
    schemaDirectoryPath = Path.of("schemas"),
    databasePath = databasePath,
    driver = BundledSQLiteDriver(),
    databaseClass = LearningPlatformDatabase::class,
    databaseFactory = { LearningPlatformDatabaseConstructor.initialize() },
  )

  @Test
  fun migrate1To2_addsCategoriesWithDefault() = runBlocking {
    helper.createDatabase(1).apply {
      execSQL(
        "INSERT INTO saved_courses " +
          "(course_id, title, instructor_name, price, seats_available, rating_avg, review_count, saved_at) " +
          "VALUES (1, 'Kotlin', 'Instructor', 1200.0, 10, 4.5, 7, 100)",
      )
      close()
    }

    val connection = helper.runMigrationsAndValidate(2)

    connection.querySingleRow("SELECT categories FROM saved_courses WHERE course_id = 1") {
      assertEquals("", getText(0))
    }
    connection.close()
  }

  @Test
  fun migrate2To3_renamesInstructorColumn() = runBlocking {
    helper.createDatabase(2).apply {
      execSQL(
        "INSERT INTO saved_courses " +
          "(course_id, title, categories, instructor_name, price, seats_available, rating_avg, review_count, saved_at) " +
          "VALUES (1, 'Kotlin', 'Mobile', 'Old Instructor', 1200.0, 10, 4.5, 7, 100)",
      )
      close()
    }

    val connection = helper.runMigrationsAndValidate(3)

    connection.querySingleRow("SELECT instructor FROM saved_courses WHERE course_id = 1") {
      assertEquals("Old Instructor", getText(0))
    }
    connection.close()
  }
}

internal fun SQLiteConnection.querySingleRow(
  sql: String,
  block: SQLiteStatement.() -> Unit,
) {
  prepare(sql).use { statement ->
    assertTrue(statement.step(), "Expected a row for: $sql")
    statement.block()
  }
}
