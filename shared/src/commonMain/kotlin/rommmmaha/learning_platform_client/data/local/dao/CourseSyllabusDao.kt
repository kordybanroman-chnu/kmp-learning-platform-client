package rommmmaha.learning_platform_client.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import rommmmaha.learning_platform_client.data.local.entity.CourseSyllabusEntity

@Dao
interface CourseSyllabusDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(syllabus: CourseSyllabusEntity)

  @Update
  suspend fun update(syllabus: CourseSyllabusEntity)

  @Query("DELETE FROM course_syllabi WHERE course_id = :courseId")
  suspend fun deleteById(courseId: Long): Int

  @Query("SELECT * FROM course_syllabi")
  fun observeAll(): Flow<List<CourseSyllabusEntity>>
}
