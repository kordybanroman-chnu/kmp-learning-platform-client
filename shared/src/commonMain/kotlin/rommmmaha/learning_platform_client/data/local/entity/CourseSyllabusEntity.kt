package rommmmaha.learning_platform_client.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey

@Entity(
  tableName = "course_syllabi",
  foreignKeys = [
    ForeignKey(
      entity = SavedCourseEntity::class,
      parentColumns = ["course_id"],
      childColumns = ["course_id"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
)
data class CourseSyllabusEntity(
  @PrimaryKey
  @ColumnInfo(name = "course_id")
  val courseId: Long,
  val content: String,
)
