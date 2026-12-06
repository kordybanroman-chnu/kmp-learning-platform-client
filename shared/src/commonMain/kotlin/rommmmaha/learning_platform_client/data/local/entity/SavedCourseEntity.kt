package rommmmaha.learning_platform_client.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "saved_courses")
data class SavedCourseEntity(
  @PrimaryKey
  @ColumnInfo(name = "course_id")
  val courseId: Long,
  val title: String,
  @ColumnInfo(defaultValue = "''")
  val categories: String = "",
  @ColumnInfo(name = "instructor_name")
  val instructorName: String,
  val price: Double,
  @ColumnInfo(name = "seats_available")
  val seatsAvailable: Int,
  @ColumnInfo(name = "rating_avg")
  val ratingAvg: Double,
  @ColumnInfo(name = "review_count")
  val reviewCount: Int,
  @ColumnInfo(name = "saved_at")
  val savedAt: Long,
)
