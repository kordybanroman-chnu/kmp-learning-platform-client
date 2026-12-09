package rommmmaha.learning_platform_client

import androidx.room3.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import rommmmaha.learning_platform_client.data.local.LearningPlatformDatabase
import rommmmaha.learning_platform_client.data.local.entity.CourseDetailEntity
import rommmmaha.learning_platform_client.data.local.entity.CourseModuleEntity
import rommmmaha.learning_platform_client.data.local.entity.CourseSyllabusEntity
import rommmmaha.learning_platform_client.data.local.entity.SavedCourseEntity

@RunWith(AndroidJUnit4::class)
class LearningPlatformDatabaseInstrumentedTest {
  private lateinit var database: LearningPlatformDatabase

  @Before
  fun setUp() {
    val context = InstrumentationRegistry.getInstrumentation().targetContext
    database = Room.inMemoryDatabaseBuilder<LearningPlatformDatabase>(context)
      .allowMainThreadQueries()
      .build()
  }

  @After
  fun tearDown() {
    database.close()
  }

  private fun course(title: String = "Kotlin") = SavedCourseEntity(
    courseId = 42,
    title = title,
    categories = "Mobile",
    instructor = "Instructor",
    price = 1200.0,
    seatsAvailable = 10,
    ratingAvg = 4.5,
    reviewCount = 7,
    savedAt = 100,
  )

  private suspend fun insertCourseWithChildren() {
    database.savedCourseDao().insert(course())
    database.courseDetailDao().insert(
      CourseDetailEntity(courseId = 42, durationHours = 4, totalLessons = 9),
    )
    database.courseSyllabusDao().insert(
      CourseSyllabusEntity(courseId = 42, content = "Plan"),
    )
    database.courseModuleDao().insert(
      listOf(
        CourseModuleEntity(id = "m2", courseId = 42, position = 2, title = "Second", lessonCount = 1, durationMin = 60),
        CourseModuleEntity(id = "m1", courseId = 42, position = 1, title = "First", lessonCount = 2, durationMin = 30),
      ),
    )
  }

  @Test
  fun insertAndReadRelations() = runBlocking {
    insertCourseWithChildren()

    val rows = database.savedCourseDao().observeCourseWithDetailAndModules().first()
    val row = rows.single()
    assertEquals("Kotlin", row.course.title)
    assertEquals(4, row.detail?.durationHours)
    assertEquals(9, row.detail?.totalLessons)
    assertEquals("Plan", row.syllabus?.content)
    assertEquals(setOf("First", "Second"), row.modules.map { it.title }.toSet())

    val modules = database.courseModuleDao().observeAll().first()
    assertEquals(listOf("First", "Second"), modules.map { it.title })

    assertTrue(database.savedCourseDao().exists(42))
    assertEquals(listOf(42L), database.savedCourseDao().observeIds().first())
  }

  @Test
  fun deleteCourseCascadesToChildren() = runBlocking {
    insertCourseWithChildren()

    val deleted = database.savedCourseDao().deleteById(42)

    assertEquals(1, deleted)
    assertFalse(database.savedCourseDao().exists(42))
    assertTrue(database.courseDetailDao().observeAll().first().isEmpty())
    assertTrue(database.courseSyllabusDao().observeAll().first().isEmpty())
    assertTrue(database.courseModuleDao().observeAll().first().isEmpty())
  }

  @Test
  fun insertReplaceUpdatesSingleRow() = runBlocking {
    database.savedCourseDao().insert(course())
    database.savedCourseDao().insert(course(title = "Kotlin 2").copy(price = 900.0))

    val saved = database.savedCourseDao().observeAll().first()

    assertEquals(1, saved.size)
    assertEquals("Kotlin 2", saved.single().title)
    assertEquals(900.0, saved.single().price, 0.0)
  }

  @Test
  fun detailUpdateChangesStoredRow() = runBlocking {
    insertCourseWithChildren()

    database.courseDetailDao().update(
      CourseDetailEntity(courseId = 42, durationHours = 6, totalLessons = 12),
    )

    val detail = database.courseDetailDao().observeAll().first().single()
    assertEquals(6, detail.durationHours)
    assertEquals(12, detail.totalLessons)
  }
}
