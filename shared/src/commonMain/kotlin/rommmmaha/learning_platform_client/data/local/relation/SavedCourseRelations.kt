package rommmmaha.learning_platform_client.data.local.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import rommmmaha.learning_platform_client.data.local.entity.CourseDetailEntity
import rommmmaha.learning_platform_client.data.local.entity.CourseModuleEntity
import rommmmaha.learning_platform_client.data.local.entity.SavedCourseEntity

data class SavedCourseWithDetail(
  @Embedded
  val course: SavedCourseEntity,
  @Relation(parentColumns = ["course_id"], entityColumns = ["course_id"])
  val detail: CourseDetailEntity?,
)

data class SavedCourseWithModules(
  @Embedded
  val course: SavedCourseEntity,
  @Relation(parentColumns = ["course_id"], entityColumns = ["course_id"])
  val modules: List<CourseModuleEntity>,
)

data class SavedCourseWithDetailAndModules(
  @Embedded
  val course: SavedCourseEntity,
  @Relation(parentColumns = ["course_id"], entityColumns = ["course_id"])
  val detail: CourseDetailEntity?,
  @Relation(parentColumns = ["course_id"], entityColumns = ["course_id"])
  val modules: List<CourseModuleEntity>,
)
