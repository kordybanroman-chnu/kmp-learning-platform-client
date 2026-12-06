package rommmmaha.learning_platform_client.data.local

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import rommmmaha.learning_platform_client.data.local.dao.CourseDetailDao
import rommmmaha.learning_platform_client.data.local.dao.CourseModuleDao
import rommmmaha.learning_platform_client.data.local.dao.CourseSyllabusDao
import rommmmaha.learning_platform_client.data.local.dao.SavedCourseDao
import rommmmaha.learning_platform_client.data.local.entity.CourseDetailEntity
import rommmmaha.learning_platform_client.data.local.entity.CourseModuleEntity
import rommmmaha.learning_platform_client.data.local.entity.CourseSyllabusEntity
import rommmmaha.learning_platform_client.data.local.entity.SavedCourseEntity

const val DATABASE_FILE_NAME = "learning_platform.db"

@Database(
  entities = [
    SavedCourseEntity::class,
    CourseDetailEntity::class,
    CourseSyllabusEntity::class,
    CourseModuleEntity::class,
  ],
  version = 4,
  exportSchema = true,
  autoMigrations = [
    AutoMigration(from = 1, to = 2),
    AutoMigration(from = 2, to = 3, spec = Migration2To3::class),
  ],
)
@ConstructedBy(LearningPlatformDatabaseConstructor::class)
abstract class LearningPlatformDatabase : RoomDatabase() {
  abstract fun savedCourseDao(): SavedCourseDao
  abstract fun courseDetailDao(): CourseDetailDao
  abstract fun courseSyllabusDao(): CourseSyllabusDao
  abstract fun courseModuleDao(): CourseModuleDao
}

@Suppress("KotlinNoActualForExpect")
expect object LearningPlatformDatabaseConstructor :
  RoomDatabaseConstructor<LearningPlatformDatabase> {
  override fun initialize(): LearningPlatformDatabase
}

fun getRoomDatabase(
  builder: RoomDatabase.Builder<LearningPlatformDatabase>,
): LearningPlatformDatabase =
  builder
    .addMigrations(MIGRATION_3_4)
    .setDriver(BundledSQLiteDriver())
    .setQueryCoroutineContext(Dispatchers.IO)
    .build()
