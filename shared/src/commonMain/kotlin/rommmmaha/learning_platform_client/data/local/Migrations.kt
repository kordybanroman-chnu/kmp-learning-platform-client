package rommmmaha.learning_platform_client.data.local

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec

@RenameColumn(
  tableName = "saved_courses",
  fromColumnName = "instructor_name",
  toColumnName = "instructor",
)
class Migration2To3 : AutoMigrationSpec
