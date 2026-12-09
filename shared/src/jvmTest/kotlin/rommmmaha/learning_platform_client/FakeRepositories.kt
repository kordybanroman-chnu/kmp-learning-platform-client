package rommmmaha.learning_platform_client

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import rommmmaha.learning_platform_client.domain.auth.AuthRepository
import rommmmaha.learning_platform_client.domain.auth.AuthUser
import rommmmaha.learning_platform_client.domain.catalog.Course
import rommmmaha.learning_platform_client.domain.catalog.CourseOverview
import rommmmaha.learning_platform_client.domain.catalog.CoursePage
import rommmmaha.learning_platform_client.domain.catalog.CatalogRepository
import rommmmaha.learning_platform_client.domain.onboarding.OnboardingRepository
import rommmmaha.learning_platform_client.domain.saved.SavedCourse
import rommmmaha.learning_platform_client.domain.saved.SavedCourseDetail
import rommmmaha.learning_platform_client.domain.saved.SavedCoursesRepository

class FakeOnboardingRepository(completed: Boolean = false) : OnboardingRepository {
  var stored: Boolean = completed
  val setCompletedCalls = mutableListOf<Boolean>()

  override fun isCompleted(): Boolean = stored

  override fun setCompleted(completed: Boolean) {
    setCompletedCalls += completed
    stored = completed
  }
}

class FakeAuthRepository(
  var user: AuthUser? = null,
  var signInResult: Result<AuthUser> = Result.success(AuthUser("1", "a@b.c", "User")),
) : AuthRepository {
  val authorized = MutableStateFlow(user != null)
  var lastEmail: String? = null
  var lastPassword: String? = null
  var refreshCalls = 0
  var signOutCalls = 0

  override val isAuthorized = authorized

  override suspend fun signIn(email: String, password: String): Result<AuthUser> {
    lastEmail = email
    lastPassword = password
    return signInResult.onSuccess {
      user = it
      authorized.value = true
    }
  }

  override suspend fun refreshIfNeeded() {
    refreshCalls++
  }

  override suspend fun signOut() {
    signOutCalls++
    user = null
    authorized.value = false
  }

  override fun currentUser(): AuthUser? = user
}

class FakeCatalogRepository : CatalogRepository {
  var pageResult: Result<CoursePage> = Result.success(CoursePage(emptyList(), hasNext = false))
  var overviewResult: Result<CourseOverview> =
    Result.success(CourseOverview(null, null, 0, emptyList(), 0.0, 0, emptyList()))
  var lastPage: Int? = null
  var lastPageSize: Int? = null
  var lastSearch: String? = null
  var lastCourseId: Long? = null

  override suspend fun courses(page: Int, pageSize: Int, search: String?): Result<CoursePage> {
    lastPage = page
    lastPageSize = pageSize
    lastSearch = search
    return pageResult
  }

  override suspend fun overview(courseId: Long): Result<CourseOverview> {
    lastCourseId = courseId
    return overviewResult
  }
}

class FakeSavedCoursesRepository(initial: List<SavedCourse> = emptyList()) : SavedCoursesRepository {
  private val courses = MutableStateFlow(initial)
  var lastSavedOverview: CourseOverview? = null
  var lastRemovedId: Long? = null
  var saveCalls = 0

  override fun observeSavedCourses(): Flow<List<SavedCourse>> = courses

  override fun observeSavedCourse(courseId: Long): Flow<SavedCourseDetail?> =
    courses.map { list ->
      list.firstOrNull { it.course.id == courseId }?.let {
        SavedCourseDetail(it.course, it.syllabus, it.durationHours, it.totalLessons)
      }
    }

  override fun observeSavedIds(): Flow<Set<Long>> =
    courses.map { list -> list.map { it.course.id }.toSet() }

  override suspend fun isSaved(courseId: Long): Boolean =
    courses.value.any { it.course.id == courseId }

  override suspend fun save(course: Course, overview: CourseOverview?) {
    saveCalls++
    lastSavedOverview = overview
    val saved = SavedCourse(
      course = course,
      syllabus = overview?.syllabus,
      durationHours = overview?.durationHours,
      totalLessons = overview?.totalLessons ?: 0,
      modules = overview?.modules?.sortedBy { it.order } ?: emptyList(),
    )
    courses.value = courses.value.filterNot { it.course.id == course.id } + saved
  }

  override suspend fun remove(courseId: Long) {
    lastRemovedId = courseId
    courses.value = courses.value.filterNot { it.course.id == courseId }
  }

  fun snapshot(): List<SavedCourse> = courses.value
}
