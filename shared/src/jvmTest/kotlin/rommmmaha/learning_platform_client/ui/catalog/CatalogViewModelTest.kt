package rommmmaha.learning_platform_client.ui.catalog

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
import kotlin.test.assertNull
import kotlin.test.assertTrue
import rommmmaha.learning_platform_client.FakeCatalogRepository
import rommmmaha.learning_platform_client.FakeSavedCoursesRepository
import rommmmaha.learning_platform_client.domain.catalog.Course
import rommmmaha.learning_platform_client.domain.catalog.CourseOverview
import rommmmaha.learning_platform_client.domain.catalog.LoadCourseOverviewUseCase
import rommmmaha.learning_platform_client.domain.catalog.LoadCoursesPageUseCase
import rommmmaha.learning_platform_client.domain.saved.IsCourseSavedUseCase
import rommmmaha.learning_platform_client.domain.saved.ObserveSavedIdsUseCase
import rommmmaha.learning_platform_client.domain.saved.RemoveSavedCourseUseCase
import rommmmaha.learning_platform_client.domain.saved.SaveCourseUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModelTest {
  private val testDispatcher = StandardTestDispatcher()
  private val catalogRepo = FakeCatalogRepository()
  private val savedRepo = FakeSavedCoursesRepository()

  @BeforeTest
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @AfterTest
  fun tearDown() {
    Dispatchers.resetMain()
  }

  private fun viewModel(): CatalogViewModel = CatalogViewModel(
    loadCoursesPage = LoadCoursesPageUseCase(catalogRepo),
    loadCourseOverview = LoadCourseOverviewUseCase(catalogRepo),
    observeSavedIds = ObserveSavedIdsUseCase(savedRepo),
    isCourseSaved = IsCourseSavedUseCase(savedRepo),
    saveCourse = SaveCourseUseCase(savedRepo),
    removeSavedCourse = RemoveSavedCourseUseCase(savedRepo),
  )

  private fun course(id: Long = 1) = Course(
    id = id,
    title = "Kotlin",
    instructor = "Instructor",
    categories = listOf("Mobile"),
    price = 1200.0,
    seats = 10,
    rating = 4.5,
    reviewCount = 7,
  )

  private fun overview() = CourseOverview(
    syllabus = "Plan",
    durationHours = 4,
    totalLessons = 9,
    modules = emptyList(),
    reviewAverage = 4.5,
    reviewCount = 7,
    reviews = emptyList(),
  )

  @Test
  fun searchUpdatesQuery() = runTest(testDispatcher) {
    val vm = viewModel()

    vm.search("  kot  ")

    assertEquals("  kot  ", vm.query.value)
  }

  @Test
  fun openCourseLoadsOverview() = runTest(testDispatcher) {
    catalogRepo.overviewResult = Result.success(overview())
    val vm = viewModel()

    vm.openCourse(1)
    assertEquals(CourseOverviewState.Loading, vm.overview.value)

    advanceUntilIdle()

    assertEquals(CourseOverviewState.Loaded(overview()), vm.overview.value)
    assertEquals(1L, catalogRepo.lastCourseId)
  }

  @Test
  fun openCourseFailureShowsError() = runTest(testDispatcher) {
    catalogRepo.overviewResult = Result.failure(IllegalStateException("boom"))
    val vm = viewModel()

    vm.openCourse(1)
    advanceUntilIdle()

    assertEquals(CourseOverviewState.Error, vm.overview.value)
  }

  @Test
  fun toggleSavedSavesCourseWithoutOverview() = runTest(testDispatcher) {
    val vm = viewModel()

    vm.toggleSaved(course())
    advanceUntilIdle()

    assertEquals(1, savedRepo.saveCalls)
    assertNull(savedRepo.lastSavedOverview)
    assertEquals(setOf(1L), vm.savedCourseIds.value)
  }

  @Test
  fun toggleSavedSavesLoadedOverviewOfSameCourse() = runTest(testDispatcher) {
    catalogRepo.overviewResult = Result.success(overview())
    val vm = viewModel()
    vm.openCourse(1)
    advanceUntilIdle()

    vm.toggleSaved(course())
    advanceUntilIdle()

    assertEquals(overview(), savedRepo.lastSavedOverview)
  }

  @Test
  fun toggleSavedIgnoresOverviewOfOtherCourse() = runTest(testDispatcher) {
    catalogRepo.overviewResult = Result.success(overview())
    val vm = viewModel()
    vm.openCourse(2)
    advanceUntilIdle()

    vm.toggleSaved(course(id = 1))
    advanceUntilIdle()

    assertNull(savedRepo.lastSavedOverview)
    assertEquals(setOf(1L), vm.savedCourseIds.value)
  }

  @Test
  fun toggleSavedRemovesSavedCourse() = runTest(testDispatcher) {
    val vm = viewModel()
    vm.toggleSaved(course())
    advanceUntilIdle()

    vm.toggleSaved(course())
    advanceUntilIdle()

    assertEquals(1L, savedRepo.lastRemovedId)
    assertTrue(vm.savedCourseIds.value.isEmpty())
  }
}
