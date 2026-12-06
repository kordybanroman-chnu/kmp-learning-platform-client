package rommmmaha.learning_platform_client.data.local

import androidx.room3.Room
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
import kotlinx.coroutines.flow.first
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

  @Test
  fun migrate3To4_movesSyllabusAndKeepsRelations() = runBlocking {
    helper.createDatabase(3).apply {
      execSQL(
        "INSERT INTO saved_courses " +
          "(course_id, title, categories, instructor, price, seats_available, rating_avg, review_count, saved_at) " +
          "VALUES (1, 'Kotlin', 'Mobile', 'Instructor', 1200.0, 10, 4.5, 7, 100)",
      )
      execSQL(
        "INSERT INTO course_details (course_id, syllabus, duration_hours, total_lessons) " +
          "VALUES (1, 'Full syllabus', 3, 10)",
      )
      execSQL(
        "INSERT INTO saved_courses " +
          "(course_id, title, categories, instructor, price, seats_available, rating_avg, review_count, saved_at) " +
          "VALUES (2, 'Second', '', 'Instructor', 0.0, 0, 0.0, 0, 200)",
      )
      execSQL(
        "INSERT INTO course_details (course_id, syllabus, duration_hours, total_lessons) " +
          "VALUES (2, NULL, NULL, 0)",
      )
      execSQL(
        "INSERT INTO course_modules (id, course_id, position, title, lesson_count, duration_min) " +
          "VALUES ('m1', 1, 1, 'Module', 2, 90)",
      )
      close()
    }

    val connection = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

    connection.querySingleRow(
      "SELECT course_id, duration_hours, total_lessons FROM course_details WHERE course_id = 1",
    ) {
      assertEquals(1, getLong(0))
      assertEquals(3, getLong(1))
      assertEquals(10, getLong(2))
    }
    connection.querySingleRow(
      "SELECT duration_hours FROM course_details WHERE course_id = 2",
    ) {
      assertTrue(isNull(0))
    }
    connection.querySingleRow(
      "SELECT course_id, content FROM course_syllabi",
    ) {
      assertEquals(1, getLong(0))
      assertEquals("Full syllabus", getText(1))
      assertTrue(!step(), "Only the course with a syllabus gets a row")
    }
    connection.querySingleRow(
      "SELECT COUNT(*) FROM course_details d JOIN saved_courses c ON c.course_id = d.course_id",
    ) {
      assertEquals(2, getLong(0))
    }
    connection.querySingleRow("SELECT COUNT(*) FROM course_modules WHERE course_id = 1") {
      assertEquals(1, getLong(0))
    }
    connection.close()
  }

  @Test
  fun migrateAll_from1To4() = runBlocking {
    helper.createDatabase(1).apply {
      execSQL(
        "INSERT INTO saved_courses " +
          "(course_id, title, instructor_name, price, seats_available, rating_avg, review_count, saved_at) " +
          "VALUES (1, 'Old course', 'Old Instructor', 900.0, 3, 4.1, 5, 50)",
      )
      execSQL(
        "INSERT INTO course_details (course_id, syllabus, duration_hours, total_lessons) " +
          "VALUES (1, 'Old syllabus', 2, 8)",
      )
      execSQL(
        "INSERT INTO course_modules (id, course_id, position, title, lesson_count, duration_min) " +
          "VALUES ('m1', 1, 1, 'Old module', 1, 60)",
      )
      close()
    }

    val connection = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

    connection.querySingleRow(
      "SELECT title, categories, instructor FROM saved_courses WHERE course_id = 1",
    ) {
      assertEquals("Old course", getText(0))
      assertEquals("", getText(1))
      assertEquals("Old Instructor", getText(2))
    }
    connection.querySingleRow(
      "SELECT course_id, duration_hours, total_lessons FROM course_details WHERE course_id = 1",
    ) {
      assertEquals(1, getLong(0))
      assertEquals(2, getLong(1))
      assertEquals(8, getLong(2))
    }
    connection.querySingleRow("SELECT content FROM course_syllabi WHERE course_id = 1") {
      assertEquals("Old syllabus", getText(0))
    }
    connection.querySingleRow("SELECT COUNT(*) FROM course_modules WHERE course_id = 1") {
      assertEquals(1, getLong(0))
    }
    connection.close()
  }

  @Test
  fun appConfiguration_opensVersion1Database() = runBlocking {
    helper.createDatabase(1).apply {
      execSQL(
        "INSERT INTO saved_courses " +
          "(course_id, title, instructor_name, price, seats_available, rating_avg, review_count, saved_at) " +
          "VALUES (1, 'Old course', 'Old Instructor', 900.0, 3, 4.1, 5, 50)",
      )
      execSQL(
        "INSERT INTO course_details (course_id, syllabus, duration_hours, total_lessons) " +
          "VALUES (1, 'Old syllabus', 2, 8)",
      )
      close()
    }

    val database = getRoomDatabase(
      Room.databaseBuilder<LearningPlatformDatabase>(name = databasePath.toString()),
    )

    val course = database.savedCourseDao().observeAll().first().single()
    assertEquals("Old course", course.title)
    assertEquals("", course.categories)
    assertEquals("Old Instructor", course.instructor)

    val detail = database.courseDetailDao().observeAll().first().single()
    assertEquals(2, detail.durationHours)
    assertEquals(8, detail.totalLessons)

    val syllabus = database.courseSyllabusDao().observeAll().first().single()
    assertEquals("Old syllabus", syllabus.content)

    val withDetail = database.savedCourseDao().observeCourseWithDetail(1).first()
    assertEquals(2, withDetail?.detail?.durationHours)
    assertEquals("Old syllabus", withDetail?.syllabus?.content)

    database.close()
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
