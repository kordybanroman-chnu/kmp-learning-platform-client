package rommmmaha.learning_platform_client.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import rommmmaha.learning_platform_client.data.local.entity.CourseModuleEntity

@Dao
interface CourseModuleDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(modules: List<CourseModuleEntity>)

  @Update
  suspend fun update(module: CourseModuleEntity)

  @Query("DELETE FROM course_modules WHERE id = :id")
  suspend fun deleteById(id: String): Int

  @Query("DELETE FROM course_modules WHERE course_id = :courseId")
  suspend fun deleteByCourseId(courseId: Long): Int

  @Query("SELECT * FROM course_modules ORDER BY position")
  fun observeAll(): Flow<List<CourseModuleEntity>>
}
