package rommmmaha.learning_platform_client.data.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable

@Serializable
data class CourseDto(
  val id: Long,
  val title: String,
  val price: Double = 0.0,
  val instructorName: String = "",
  val categories: List<String> = emptyList(),
  val seatsAvailable: Int = 0,
  val ratingAvg: Double = 0.0,
  val reviewCount: Int = 0,
)

@Serializable
data class CoursePageResponse(
  val items: List<CourseDto> = emptyList(),
  val hasNext: Boolean = false,
)

@Serializable
data class CourseDetailResponse(
  val detail: CourseDetailInfo? = null,
)

@Serializable
data class CourseDetailInfo(
  val syllabus: String? = null,
  val durationHours: Int? = null,
)

@Serializable
data class CourseProgramResponse(
  val totalLessons: Int = 0,
  val modules: List<CourseModuleDto> = emptyList(),
)

@Serializable
data class CourseModuleDto(
  val id: String,
  val order: Int = 0,
  val title: String,
  val lessonCount: Int = 0,
  val durationMin: Int = 0,
  val testId: String? = null,
)

@Serializable
data class ReviewSummaryResponse(
  val average: Double = 0.0,
  val count: Int = 0,
)

@Serializable
data class ReviewsResponse(
  val items: List<ReviewDto> = emptyList(),
)

@Serializable
data class ReviewDto(
  val id: String,
  val authorName: String = "",
  val rating: Int = 0,
  val text: String = "",
  val createdAt: String = "",
)

class CatalogException(val status: Int? = null) : Exception("Catalog request failed")

interface CatalogApi {
  suspend fun courses(page: Int, pageSize: Int, search: String? = null): Result<CoursePageResponse>
  suspend fun course(courseId: Long): Result<CourseDetailResponse>
  suspend fun program(courseId: Long): Result<CourseProgramResponse>
  suspend fun reviewSummary(courseId: Long): Result<ReviewSummaryResponse>
  suspend fun reviews(courseId: Long): Result<ReviewsResponse>
}

class KtorCatalogApi(
  private val client: HttpClient,
  private val baseUrl: String,
) : CatalogApi {
  override suspend fun courses(
    page: Int,
    pageSize: Int,
    search: String?,
  ): Result<CoursePageResponse> = get(
    path = "/api/courses",
    params = arrayOf("page" to page, "pageSize" to pageSize, "search" to search),
  )

  override suspend fun course(courseId: Long): Result<CourseDetailResponse> =
    get(path = "/api/courses/$courseId")

  override suspend fun program(courseId: Long): Result<CourseProgramResponse> =
    get(path = "/api/courses/$courseId/program")

  override suspend fun reviewSummary(courseId: Long): Result<ReviewSummaryResponse> =
    get(path = "/api/reviews/summary", params = arrayOf("courseId" to courseId))

  override suspend fun reviews(courseId: Long): Result<ReviewsResponse> =
    get(path = "/api/reviews", params = arrayOf("courseId" to courseId, "pageSize" to 20))

  private suspend inline fun <reified T> get(
    path: String,
    params: Array<Pair<String, Any?>> = emptyArray(),
  ): Result<T> {
    return try {
      val response = client.get(baseUrl.trimEnd('/') + path) {
        params.forEach { (name, value) ->
          if (value != null) parameter(name, value)
        }
      }
      if (response.status == HttpStatusCode.OK) {
        Result.success(response.body())
      } else {
        Result.failure(CatalogException(response.status.value))
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(CatalogException())
    }
  }
}
