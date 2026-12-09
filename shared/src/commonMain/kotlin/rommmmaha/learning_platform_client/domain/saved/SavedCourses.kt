package rommmmaha.learning_platform_client.domain.saved

import androidx.room3.withWriteTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import rommmmaha.learning_platform_client.data.local.LearningPlatformDatabase
import rommmmaha.learning_platform_client.data.local.dao.CourseDetailDao
import rommmmaha.learning_platform_client.data.local.dao.CourseModuleDao
import rommmmaha.learning_platform_client.data.local.dao.CourseSyllabusDao
import rommmmaha.learning_platform_client.data.local.dao.SavedCourseDao
import rommmmaha.learning_platform_client.data.local.entity.CourseDetailEntity
import rommmmaha.learning_platform_client.data.local.entity.CourseModuleEntity
import rommmmaha.learning_platform_client.data.local.entity.CourseSyllabusEntity
import rommmmaha.learning_platform_client.data.local.entity.SavedCourseEntity
import rommmmaha.learning_platform_client.data.local.relation.SavedCourseWithDetailAndModules
import rommmmaha.learning_platform_client.domain.catalog.Course
import rommmmaha.learning_platform_client.domain.catalog.CourseModule
import rommmmaha.learning_platform_client.domain.catalog.CourseOverview
import rommmmaha.learning_platform_client.platform.nowMillis

data class SavedCourse(
  val course: Course,
  val syllabus: String?,
  val durationHours: Int?,
  val totalLessons: Int,
  val modules: List<CourseModule>,
)

data class SavedCourseDetail(
  val course: Course,
  val syllabus: String?,
  val durationHours: Int?,
  val totalLessons: Int,
)

interface SavedCoursesRepository {
  fun observeSavedCourses(): Flow<List<SavedCourse>>
  fun observeSavedCourse(courseId: Long): Flow<SavedCourseDetail?>
  fun observeSavedIds(): Flow<Set<Long>>
  suspend fun isSaved(courseId: Long): Boolean
  suspend fun save(course: Course, overview: CourseOverview?)
  suspend fun remove(courseId: Long)
}

class RoomSavedCoursesRepository(
  private val database: LearningPlatformDatabase,
  private val savedCourseDao: SavedCourseDao,
  private val courseDetailDao: CourseDetailDao,
  private val courseSyllabusDao: CourseSyllabusDao,
  private val courseModuleDao: CourseModuleDao,
) : SavedCoursesRepository {

  override fun observeSavedCourses(): Flow<List<SavedCourse>> =
    savedCourseDao.observeCourseWithDetailAndModules().map { rows ->
      rows.map { it.toSavedCourse() }
    }

  override fun observeSavedCourse(courseId: Long): Flow<SavedCourseDetail?> =
    savedCourseDao.observeCourseWithDetail(courseId).map { row ->
      row?.let {
        SavedCourseDetail(
          course = it.course.toCourse(),
          syllabus = it.syllabus?.content,
          durationHours = it.detail?.durationHours,
          totalLessons = it.detail?.totalLessons ?: 0,
        )
      }
    }

  override fun observeSavedIds(): Flow<Set<Long>> =
    savedCourseDao.observeIds().map { it.toSet() }

  override suspend fun isSaved(courseId: Long): Boolean =
    savedCourseDao.exists(courseId)

  override suspend fun save(course: Course, overview: CourseOverview?) {
    database.withWriteTransaction {
      savedCourseDao.insert(
        SavedCourseEntity(
          courseId = course.id,
          title = course.title,
          categories = course.categories.joinToString(","),
          instructor = course.instructor,
          price = course.price,
          seatsAvailable = course.seats,
          ratingAvg = course.rating,
          reviewCount = course.reviewCount,
          savedAt = nowMillis(),
        ),
      )
      if (overview != null) {
        courseDetailDao.insert(
          CourseDetailEntity(
            courseId = course.id,
            durationHours = overview.durationHours,
            totalLessons = overview.totalLessons,
          ),
        )
        val syllabus = overview.syllabus
        if (syllabus.isNullOrBlank()) {
          courseSyllabusDao.deleteById(course.id)
        } else {
          courseSyllabusDao.insert(CourseSyllabusEntity(course.id, syllabus))
        }
        courseModuleDao.deleteByCourseId(course.id)
        courseModuleDao.insert(
          overview.modules.map { module ->
            CourseModuleEntity(
              id = module.id,
              courseId = course.id,
              position = module.order,
              title = module.title,
              lessonCount = module.lessonCount,
              durationMin = module.durationMin,
            )
          },
        )
      } else {
        courseDetailDao.deleteById(course.id)
        courseSyllabusDao.deleteById(course.id)
        courseModuleDao.deleteByCourseId(course.id)
      }
    }
  }

  override suspend fun remove(courseId: Long) {
    database.withWriteTransaction {
      courseModuleDao.deleteByCourseId(courseId)
      courseSyllabusDao.deleteById(courseId)
      courseDetailDao.deleteById(courseId)
      savedCourseDao.deleteById(courseId)
    }
  }
}

class ObserveSavedCoursesUseCase(private val repository: SavedCoursesRepository) {
  operator fun invoke(): Flow<List<SavedCourse>> = repository.observeSavedCourses()
}

class ObserveSavedCourseUseCase(private val repository: SavedCoursesRepository) {
  operator fun invoke(courseId: Long): Flow<SavedCourseDetail?> =
    repository.observeSavedCourse(courseId)
}

class ObserveSavedIdsUseCase(private val repository: SavedCoursesRepository) {
  operator fun invoke(): Flow<Set<Long>> = repository.observeSavedIds()
}

class IsCourseSavedUseCase(private val repository: SavedCoursesRepository) {
  suspend operator fun invoke(courseId: Long): Boolean = repository.isSaved(courseId)
}

class SaveCourseUseCase(private val repository: SavedCoursesRepository) {
  suspend operator fun invoke(course: Course, overview: CourseOverview? = null) =
    repository.save(course, overview)
}

class RemoveSavedCourseUseCase(private val repository: SavedCoursesRepository) {
  suspend operator fun invoke(courseId: Long) = repository.remove(courseId)
}

internal fun SavedCourseWithDetailAndModules.toSavedCourse(): SavedCourse = SavedCourse(
  course = course.toCourse(),
  syllabus = syllabus?.content,
  durationHours = detail?.durationHours,
  totalLessons = detail?.totalLessons ?: 0,
  modules = modules
    .sortedBy { it.position }
    .map { module ->
      CourseModule(
        id = module.id,
        order = module.position,
        title = module.title,
        lessonCount = module.lessonCount,
        durationMin = module.durationMin,
        hasTest = false,
      )
    },
)

internal fun SavedCourseEntity.toCourse(): Course = Course(
  id = courseId,
  title = title,
  instructor = instructor,
  categories = categories.split(",").filter { it.isNotBlank() },
  price = price,
  seats = seatsAvailable,
  rating = ratingAvg,
  reviewCount = reviewCount,
)
