package rommmmaha.learning_platform_client.data.local

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import java.nio.file.Files
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import rommmmaha.learning_platform_client.domain.catalog.Course
import rommmmaha.learning_platform_client.domain.catalog.CourseModule
import rommmmaha.learning_platform_client.domain.catalog.CourseOverview
import rommmmaha.learning_platform_client.domain.saved.RoomSavedCoursesRepository

class SavedCoursesRepositoryTest {
  private lateinit var database: LearningPlatformDatabase
  private lateinit var repository: RoomSavedCoursesRepository

  @BeforeTest
  fun setUp() {
    database = Room.inMemoryDatabaseBuilder<LearningPlatformDatabase>()
      .setDriver(BundledSQLiteDriver())
      .build()
    repository = database.savedCourseRepository()
  }

  @AfterTest
  fun tearDown() {
    database.close()
  }

  @Test
  fun saveAndRemoveCourseWithRelations() = runBlocking {
    repository.save(course(), overview())

    assertEquals(setOf(COURSE_ID), repository.observeSavedIds().first())
    assertTrue(repository.isSaved(COURSE_ID))

    val saved = repository.observeSavedCourses().first().single()
    assertEquals(COURSE_ID, saved.course.id)
    assertEquals("Syllabus", saved.syllabus)
    assertEquals(4, saved.durationHours)
    assertEquals(2, saved.totalLessons)
    assertEquals(listOf("First", "Second"), saved.modules.map { it.title })

    val detail = repository.observeSavedCourse(COURSE_ID).first()
    assertNotNull(detail)
    assertEquals("Syllabus", detail.syllabus)
    assertEquals(2, detail.totalLessons)

    repository.remove(COURSE_ID)

    assertFalse(repository.isSaved(COURSE_ID))
    assertTrue(repository.observeSavedCourses().first().isEmpty())
    assertNull(repository.observeSavedCourse(COURSE_ID).first())
    assertTrue(database.courseModuleDao().observeAll().first().isEmpty())
  }

  @Test
  fun savedCourseSurvivesReopen() = runBlocking {
    val dbFile = Files.createTempDirectory("learning-platform").resolve("test.db").toFile()
    try {
      openFileDatabase(dbFile.absolutePath).let { db ->
        db.savedCourseRepository().save(course(), null)
        db.close()
      }

      openFileDatabase(dbFile.absolutePath).let { db ->
        val saved = db.savedCourseRepository().observeSavedCourses().first().single()
        assertEquals(COURSE_ID, saved.course.id)
        assertEquals("Kotlin", saved.course.title)
        db.close()
      }
    } finally {
      dbFile.delete()
      dbFile.parentFile?.delete()
    }
  }

  private fun openFileDatabase(path: String): LearningPlatformDatabase =
    Room.databaseBuilder<LearningPlatformDatabase>(name = path)
      .setDriver(BundledSQLiteDriver())
      .build()

  private fun LearningPlatformDatabase.savedCourseRepository() = RoomSavedCoursesRepository(
    database = this,
    savedCourseDao = savedCourseDao(),
    courseDetailDao = courseDetailDao(),
    courseSyllabusDao = courseSyllabusDao(),
    courseModuleDao = courseModuleDao(),
  )

  private fun course() = Course(
    id = COURSE_ID,
    title = "Kotlin",
    instructor = "Instructor",
    categories = listOf("Mobile"),
    price = 1200.0,
    seats = 10,
    rating = 4.5,
    reviewCount = 7,
  )

  private fun overview() = CourseOverview(
    syllabus = "Syllabus",
    durationHours = 4,
    totalLessons = 2,
    modules = listOf(
      CourseModule("m2", 2, "Second", 1, 60, false),
      CourseModule("m1", 1, "First", 1, 45, false),
    ),
    reviewAverage = 4.5,
    reviewCount = 7,
    reviews = emptyList(),
  )

  private companion object {
    const val COURSE_ID = 42L
  }
}
