package rommmmaha.learning_platform_client.domain.catalog

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import rommmmaha.learning_platform_client.data.network.CatalogApi
import rommmmaha.learning_platform_client.data.network.CourseDetailInfo
import rommmmaha.learning_platform_client.data.network.CourseDetailResponse
import rommmmaha.learning_platform_client.data.network.CourseDto
import rommmmaha.learning_platform_client.data.network.CourseModuleDto
import rommmmaha.learning_platform_client.data.network.CoursePageResponse
import rommmmaha.learning_platform_client.data.network.CourseProgramResponse
import rommmmaha.learning_platform_client.data.network.ReviewDto
import rommmmaha.learning_platform_client.data.network.ReviewSummaryResponse
import rommmmaha.learning_platform_client.data.network.ReviewsResponse

class CatalogMapperTest {

  @Test
  fun courseDtoToCourse_mapsAllFields() {
    val dto = CourseDto(
      id = 7,
      title = "Kotlin",
      price = 1200.0,
      instructorName = "Instructor",
      categories = listOf("Mobile", "Android"),
      seatsAvailable = 10,
      ratingAvg = 4.5,
      reviewCount = 7,
    )

    val course = dto.toCourse()

    assertEquals(7L, course.id)
    assertEquals("Kotlin", course.title)
    assertEquals("Instructor", course.instructor)
    assertEquals(listOf("Mobile", "Android"), course.categories)
    assertEquals(1200.0, course.price)
    assertEquals(10, course.seats)
    assertEquals(4.5, course.rating)
    assertEquals(7, course.reviewCount)
  }

  @Test
  fun courseDtoToCourse_usesDefaults() {
    val course = CourseDto(id = 1, title = "Only title").toCourse()

    assertEquals("", course.instructor)
    assertTrue(course.categories.isEmpty())
    assertEquals(0.0, course.price)
    assertEquals(0, course.seats)
    assertEquals(0.0, course.rating)
    assertEquals(0, course.reviewCount)
  }

  @Test
  fun repositoryCourses_mapsPage() = runBlocking {
    val api = FakeCatalogApi(
      page = Result.success(
        CoursePageResponse(
          items = listOf(
            CourseDto(id = 1, title = "Kotlin", instructorName = "A"),
            CourseDto(id = 2, title = "Java", instructorName = "B"),
          ),
          hasNext = true,
        ),
      ),
    )
    val repository = NetworkCatalogRepository(api)

    val page = repository.courses(page = 2, pageSize = 10, search = "kot").getOrThrow()

    assertEquals(listOf(1L, 2L), page.courses.map { it.id })
    assertEquals(listOf("Kotlin", "Java"), page.courses.map { it.title })
    assertTrue(page.hasNext)
    assertEquals(2, api.lastPage)
    assertEquals("kot", api.lastSearch)
  }

  @Test
  fun repositoryOverview_mapsDetailProgramAndReviews() = runBlocking {
    val api = FakeCatalogApi(
      detail = Result.success(
        CourseDetailResponse(CourseDetailInfo(syllabus = "Plan", durationHours = 5)),
      ),
      program = Result.success(
        CourseProgramResponse(
          totalLessons = 12,
          modules = listOf(
            CourseModuleDto(id = "m2", order = 2, title = "Second", lessonCount = 3, durationMin = 60),
            CourseModuleDto(
              id = "m1",
              order = 1,
              title = "First",
              lessonCount = 2,
              durationMin = 30,
              testId = "test-1",
            ),
          ),
        ),
      ),
      summary = Result.success(ReviewSummaryResponse(average = 4.2, count = 9)),
      reviews = Result.success(
        ReviewsResponse(
          items = listOf(ReviewDto(id = "r1", authorName = "Ann", rating = 5, text = "Great", createdAt = "2026-01-01")),
        ),
      ),
    )
    val repository = NetworkCatalogRepository(api)

    val overview = repository.overview(courseId = 7).getOrThrow()

    assertEquals("Plan", overview.syllabus)
    assertEquals(5, overview.durationHours)
    assertEquals(12, overview.totalLessons)
    assertEquals(listOf("First", "Second"), overview.modules.map { it.title })
    assertEquals(listOf(true, false), overview.modules.map { it.hasTest })
    assertEquals(4.2, overview.reviewAverage)
    assertEquals(9, overview.reviewCount)
    assertEquals("Ann", overview.reviews.single().author)
    assertEquals(5, overview.reviews.single().rating)
  }

  @Test
  fun repositoryOverview_nullDetailGivesNullSyllabus() = runBlocking {
    val api = FakeCatalogApi(detail = Result.success(CourseDetailResponse(detail = null)))
    val repository = NetworkCatalogRepository(api)

    val overview = repository.overview(courseId = 7).getOrThrow()

    assertNull(overview.syllabus)
    assertNull(overview.durationHours)
  }

  @Test
  fun repositoryOverview_propagatesFailure() = runBlocking {
    val error = IllegalStateException("boom")
    val api = FakeCatalogApi(detail = Result.failure(error))
    val repository = NetworkCatalogRepository(api)

    val result = repository.overview(courseId = 7)

    assertTrue(result.isFailure)
    assertEquals(error, result.exceptionOrNull())
  }

  @Test
  fun repositoryCourses_propagatesFailure() = runBlocking {
    val api = FakeCatalogApi(page = Result.failure(IllegalStateException("boom")))
    val repository = NetworkCatalogRepository(api)

    assertTrue(repository.courses(page = 1, pageSize = 10, search = null).isFailure)
  }
}

private class FakeCatalogApi(
  private val page: Result<CoursePageResponse> = Result.success(CoursePageResponse()),
  private val detail: Result<CourseDetailResponse> = Result.success(CourseDetailResponse()),
  private val program: Result<CourseProgramResponse> = Result.success(CourseProgramResponse()),
  private val summary: Result<ReviewSummaryResponse> = Result.success(ReviewSummaryResponse()),
  private val reviews: Result<ReviewsResponse> = Result.success(ReviewsResponse()),
) : CatalogApi {
  var lastPage: Int? = null
  var lastSearch: String? = null

  override suspend fun courses(page: Int, pageSize: Int, search: String?): Result<CoursePageResponse> {
    lastPage = page
    lastSearch = search
    return this.page
  }

  override suspend fun course(courseId: Long): Result<CourseDetailResponse> = detail

  override suspend fun program(courseId: Long): Result<CourseProgramResponse> = this.program

  override suspend fun reviewSummary(courseId: Long): Result<ReviewSummaryResponse> = summary

  override suspend fun reviews(courseId: Long): Result<ReviewsResponse> = this.reviews
}
