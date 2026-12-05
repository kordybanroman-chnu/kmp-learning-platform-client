package rommmmaha.learning_platform_client.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import java.io.File

fun getDatabaseBuilder(): RoomDatabase.Builder<LearningPlatformDatabase> {
  val dbFile = File(appDataDir(), DATABASE_FILE_NAME)
  return Room.databaseBuilder<LearningPlatformDatabase>(name = dbFile.absolutePath)
}

private fun appDataDir(): File {
  val os = System.getProperty("os.name").lowercase()
  val home = System.getProperty("user.home")
  val dir = when {
    "win" in os -> File(System.getenv("APPDATA") ?: home, "LearningPlatformClient")
    "mac" in os -> File(home, "Library/Application Support/LearningPlatformClient")
    else -> File(home, ".local/share/LearningPlatformClient")
  }
  return dir.apply { mkdirs() }
}
