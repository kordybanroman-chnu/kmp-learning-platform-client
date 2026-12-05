package rommmmaha.learning_platform_client.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow
import rommmmaha.learning_platform_client.data.local.entity.SavedCourseEntity
import rommmmaha.learning_platform_client.data.local.relation.SavedCourseWithDetail
import rommmmaha.learning_platform_client.data.local.relation.SavedCourseWithDetailAndModules
import rommmmaha.learning_platform_client.data.local.relation.SavedCourseWithModules

@Dao
interface SavedCourseDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(course: SavedCourseEntity)

  @Delete
  suspend fun delete(course: SavedCourseEntity)

  @Query("DELETE FROM saved_courses WHERE course_id = :courseId")
  suspend fun deleteById(courseId: Long): Int

  @Query("SELECT * FROM saved_courses ORDER BY saved_at DESC")
  fun observeAll(): Flow<List<SavedCourseEntity>>

  @Query("SELECT course_id FROM saved_courses")
  fun observeIds(): Flow<List<Long>>

  @Query("SELECT EXISTS(SELECT 1 FROM saved_courses WHERE course_id = :courseId)")
  suspend fun exists(courseId: Long): Boolean

  @Transaction
  @Query("SELECT * FROM saved_courses WHERE course_id = :courseId")
  fun observeCourseWithDetail(courseId: Long): Flow<SavedCourseWithDetail?>

  @Transaction
  @Query("SELECT * FROM saved_courses ORDER BY saved_at DESC")
  fun observeCourseWithModulesList(): Flow<List<SavedCourseWithModules>>

  @Transaction
  @Query("SELECT * FROM saved_courses ORDER BY saved_at DESC")
  fun observeCourseWithDetailAndModules(): Flow<List<SavedCourseWithDetailAndModules>>
}
