package rommmmaha.learning_platform_client.domain.saved

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import rommmmaha.learning_platform_client.data.local.entity.CourseDetailEntity
import rommmmaha.learning_platform_client.data.local.entity.CourseModuleEntity
import rommmmaha.learning_platform_client.data.local.entity.CourseSyllabusEntity
import rommmmaha.learning_platform_client.data.local.entity.SavedCourseEntity
import rommmmaha.learning_platform_client.data.local.relation.SavedCourseWithDetailAndModules

class SavedCoursesMapperTest {

  @Test
  fun entityToCourse_mapsAllFields() {
    val course = entity(categories = "Mobile,Android").toCourse()

    assertEquals(42L, course.id)
    assertEquals("Kotlin", course.title)
    assertEquals("Instructor", course.instructor)
    assertEquals(listOf("Mobile", "Android"), course.categories)
    assertEquals(1200.0, course.price)
    assertEquals(10, course.seats)
    assertEquals(4.5, course.rating)
    assertEquals(7, course.reviewCount)
  }

  @Test
  fun entityToCourse_emptyCategoriesGiveEmptyList() {
    assertTrue(entity(categories = "").toCourse().categories.isEmpty())
  }

  @Test
  fun entityToCourse_singleCategory() {
    assertEquals(listOf("Mobile"), entity(categories = "Mobile").toCourse().categories)
  }

  @Test
  fun entityToCourse_blankSegmentsAreDropped() {
    assertEquals(
      listOf("Mobile", "Android"),
      entity(categories = "Mobile,,Android,").toCourse().categories,
    )
  }

  @Test
  fun relationToSavedCourse_mapsDetailSyllabusAndSortsModules() {
    val row = SavedCourseWithDetailAndModules(
      course = entity(),
      detail = CourseDetailEntity(courseId = 42, durationHours = 4, totalLessons = 9),
      syllabus = CourseSyllabusEntity(courseId = 42, content = "Plan"),
      modules = listOf(
        CourseModuleEntity(id = "m2", courseId = 42, position = 2, title = "Second", lessonCount = 1, durationMin = 60),
        CourseModuleEntity(id = "m1", courseId = 42, position = 1, title = "First", lessonCount = 2, durationMin = 30),
      ),
    )

    val saved = row.toSavedCourse()

    assertEquals(42L, saved.course.id)
    assertEquals("Plan", saved.syllabus)
    assertEquals(4, saved.durationHours)
    assertEquals(9, saved.totalLessons)
    assertEquals(listOf("First", "Second"), saved.modules.map { it.title })
    assertEquals(listOf(1, 2), saved.modules.map { it.order })
    assertTrue(saved.modules.all { !it.hasTest })
  }

  @Test
  fun relationToSavedCourse_withoutDetailUsesDefaults() {
    val row = SavedCourseWithDetailAndModules(
      course = entity(),
      detail = null,
      syllabus = null,
      modules = emptyList(),
    )

    val saved = row.toSavedCourse()

    assertNull(saved.syllabus)
    assertNull(saved.durationHours)
    assertEquals(0, saved.totalLessons)
    assertTrue(saved.modules.isEmpty())
  }

  private fun entity(categories: String = "Mobile") = SavedCourseEntity(
    courseId = 42,
    title = "Kotlin",
    categories = categories,
    instructor = "Instructor",
    price = 1200.0,
    seatsAvailable = 10,
    ratingAvg = 4.5,
    reviewCount = 7,
    savedAt = 100,
  )
}
