package rommmmaha.learning_platform_client.data.local

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

@RenameColumn(
  tableName = "saved_courses",
  fromColumnName = "instructor_name",
  toColumnName = "instructor",
)
class Migration2To3 : AutoMigrationSpec

val MIGRATION_3_4 = object : Migration(3, 4) {
  override suspend fun migrate(connection: SQLiteConnection) {
    connection.execSQL(
      "CREATE TABLE IF NOT EXISTS `course_syllabi` (" +
        "`course_id` INTEGER NOT NULL, `content` TEXT NOT NULL, PRIMARY KEY(`course_id`), " +
        "FOREIGN KEY(`course_id`) REFERENCES `saved_courses`(`course_id`) " +
        "ON UPDATE NO ACTION ON DELETE CASCADE )",
    )
    connection.execSQL(
      "INSERT INTO `course_syllabi` (`course_id`, `content`) " +
        "SELECT `course_id`, `syllabus` FROM `course_details` WHERE `syllabus` IS NOT NULL",
    )
    connection.execSQL(
      "CREATE TABLE IF NOT EXISTS `course_details_new` (" +
        "`course_id` INTEGER NOT NULL, `duration_hours` INTEGER, `total_lessons` INTEGER NOT NULL, " +
        "PRIMARY KEY(`course_id`), FOREIGN KEY(`course_id`) REFERENCES `saved_courses`(`course_id`) " +
        "ON UPDATE NO ACTION ON DELETE CASCADE )",
    )
    connection.execSQL(
      "INSERT INTO `course_details_new` (`course_id`, `duration_hours`, `total_lessons`) " +
        "SELECT `course_id`, `duration_hours`, `total_lessons` FROM `course_details`",
    )
    connection.execSQL("DROP TABLE `course_details`")
    connection.execSQL("ALTER TABLE `course_details_new` RENAME TO `course_details`")
  }
}
