package rommmmaha.learning_platform_client.ui.saved

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import rommmmaha.learning_platform_client.FakeSavedCoursesRepository
import rommmmaha.learning_platform_client.domain.catalog.Course
import rommmmaha.learning_platform_client.domain.saved.ObserveSavedCoursesUseCase
import rommmmaha.learning_platform_client.domain.saved.RemoveSavedCourseUseCase
import rommmmaha.learning_platform_client.domain.saved.SavedCourse

@OptIn(ExperimentalCoroutinesApi::class)
class SavedCoursesViewModelTest {
  private val testDispatcher = StandardTestDispatcher()

  @BeforeTest
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @AfterTest
  fun tearDown() {
    Dispatchers.resetMain()
  }

  private fun savedCourse(id: Long) = SavedCourse(
    course = Course(
      id = id,
      title = "Course $id",
      instructor = "Instructor",
      categories = emptyList(),
      price = 0.0,
      seats = 1,
      rating = 0.0,
      reviewCount = 0,
    ),
    syllabus = null,
    durationHours = null,
    totalLessons = 0,
    modules = emptyList(),
  )

  @Test
  fun coursesMirrorRepositoryFlow() = runTest(testDispatcher) {
    val repo = FakeSavedCoursesRepository(listOf(savedCourse(1), savedCourse(2)))
    val vm = SavedCoursesViewModel(
      observeSavedCourses = ObserveSavedCoursesUseCase(repo),
      removeSavedCourse = RemoveSavedCourseUseCase(repo),
    )

    advanceUntilIdle()

    assertEquals(listOf(1L, 2L), vm.courses.value.map { it.course.id })
  }

  @Test
  fun removeDeletesCourseFromState() = runTest(testDispatcher) {
    val repo = FakeSavedCoursesRepository(listOf(savedCourse(1), savedCourse(2)))
    val vm = SavedCoursesViewModel(
      observeSavedCourses = ObserveSavedCoursesUseCase(repo),
      removeSavedCourse = RemoveSavedCourseUseCase(repo),
    )
    advanceUntilIdle()

    vm.remove(1)
    advanceUntilIdle()

    assertEquals(1L, repo.lastRemovedId)
    assertEquals(listOf(2L), vm.courses.value.map { it.course.id })
  }

  @Test
  fun emptyRepositoryGivesEmptyState() = runTest(testDispatcher) {
    val repo = FakeSavedCoursesRepository()
    val vm = SavedCoursesViewModel(
      observeSavedCourses = ObserveSavedCoursesUseCase(repo),
      removeSavedCourse = RemoveSavedCourseUseCase(repo),
    )

    advanceUntilIdle()

    assertTrue(vm.courses.value.isEmpty())
  }
}
