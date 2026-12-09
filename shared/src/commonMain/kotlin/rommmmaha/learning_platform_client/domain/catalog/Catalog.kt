package rommmmaha.learning_platform_client.domain.catalog

import rommmmaha.learning_platform_client.data.network.CatalogApi
import rommmmaha.learning_platform_client.data.network.CourseDto

data class Course(
  val id: Long,
  val title: String,
  val instructor: String,
  val categories: List<String>,
  val price: Double,
  val seats: Int,
  val rating: Double,
  val reviewCount: Int,
)

data class CoursePage(
  val courses: List<Course>,
  val hasNext: Boolean,
)

data class CourseModule(
  val id: String,
  val order: Int,
  val title: String,
  val lessonCount: Int,
  val durationMin: Int,
  val hasTest: Boolean,
)

data class CourseReview(
  val id: String,
  val author: String,
  val rating: Int,
  val text: String,
  val createdAt: String,
)

data class CourseOverview(
  val syllabus: String?,
  val durationHours: Int?,
  val totalLessons: Int,
  val modules: List<CourseModule>,
  val reviewAverage: Double,
  val reviewCount: Int,
  val reviews: List<CourseReview>,
)

interface CatalogRepository {
  suspend fun courses(page: Int, pageSize: Int, search: String?): Result<CoursePage>
  suspend fun overview(courseId: Long): Result<CourseOverview>
}

class NetworkCatalogRepository(private val api: CatalogApi) : CatalogRepository {
  override suspend fun courses(page: Int, pageSize: Int, search: String?): Result<CoursePage> =
    api.courses(page, pageSize, search).map { response ->
      CoursePage(
        courses = response.items.map { it.toCourse() },
        hasNext = response.hasNext,
      )
    }

  override suspend fun overview(courseId: Long): Result<CourseOverview> {
    val course = api.course(courseId).getOrElse { return Result.failure(it) }
    val program = api.program(courseId).getOrElse { return Result.failure(it) }
    val summary = api.reviewSummary(courseId).getOrElse { return Result.failure(it) }
    val reviews = api.reviews(courseId).getOrElse { return Result.failure(it) }
    return Result.success(
      CourseOverview(
        syllabus = course.detail?.syllabus,
        durationHours = course.detail?.durationHours,
        totalLessons = program.totalLessons,
        modules = program.modules.sortedBy { it.order }.map { module ->
          CourseModule(
            id = module.id,
            order = module.order,
            title = module.title,
            lessonCount = module.lessonCount,
            durationMin = module.durationMin,
            hasTest = module.testId != null,
          )
        },
        reviewAverage = summary.average,
        reviewCount = summary.count,
        reviews = reviews.items.map { review ->
          CourseReview(
            id = review.id,
            author = review.authorName,
            rating = review.rating,
            text = review.text,
            createdAt = review.createdAt,
          )
        },
      ),
    )
  }
}

internal fun CourseDto.toCourse(): Course = Course(
  id = id,
  title = title,
  instructor = instructorName,
  categories = categories,
  price = price,
  seats = seatsAvailable,
  rating = ratingAvg,
  reviewCount = reviewCount,
)

class LoadCoursesPageUseCase(private val repository: CatalogRepository) {
  suspend operator fun invoke(
    page: Int,
    pageSize: Int,
    search: String? = null,
  ): Result<CoursePage> = repository.courses(page, pageSize, search)
}

class LoadCourseOverviewUseCase(private val repository: CatalogRepository) {
  suspend operator fun invoke(courseId: Long): Result<CourseOverview> =
    repository.overview(courseId)
}
