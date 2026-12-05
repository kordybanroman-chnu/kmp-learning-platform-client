package rommmmaha.learning_platform_client.data.local

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<LearningPlatformDatabase> {
  val appContext = context.applicationContext
  val dbFile = appContext.getDatabasePath(DATABASE_FILE_NAME)
  return Room.databaseBuilder<LearningPlatformDatabase>(
    context = appContext,
    name = dbFile.absolutePath,
  )
}
