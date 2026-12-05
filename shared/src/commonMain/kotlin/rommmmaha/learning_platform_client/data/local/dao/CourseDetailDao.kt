package rommmmaha.learning_platform_client.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import rommmmaha.learning_platform_client.data.local.entity.CourseDetailEntity

@Dao
interface CourseDetailDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(detail: CourseDetailEntity)

  @Update
  suspend fun update(detail: CourseDetailEntity)

  @Query("DELETE FROM course_details WHERE course_id = :courseId")
  suspend fun deleteById(courseId: Long): Int

  @Query("SELECT * FROM course_details")
  fun observeAll(): Flow<List<CourseDetailEntity>>
}
