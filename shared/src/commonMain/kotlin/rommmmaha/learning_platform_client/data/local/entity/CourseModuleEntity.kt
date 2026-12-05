package rommmmaha.learning_platform_client.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
  tableName = "course_modules",
  indices = [Index("course_id")],
  foreignKeys = [
    ForeignKey(
      entity = SavedCourseEntity::class,
      parentColumns = ["course_id"],
      childColumns = ["course_id"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
)
data class CourseModuleEntity(
  @PrimaryKey
  val id: String,
  @ColumnInfo(name = "course_id")
  val courseId: Long,
  val position: Int,
  val title: String,
  @ColumnInfo(name = "lesson_count")
  val lessonCount: Int,
  @ColumnInfo(name = "duration_min")
  val durationMin: Int,
)
