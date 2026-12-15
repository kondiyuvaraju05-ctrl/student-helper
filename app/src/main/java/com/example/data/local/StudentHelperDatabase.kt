package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.ExamEntry
import com.example.data.model.ReminderEntry
import com.example.data.model.StudyMaterialEntry
import com.example.data.model.TimetableEntry

@Database(
    entities = [
        TimetableEntry::class,
        ExamEntry::class,
        ReminderEntry::class,
        StudyMaterialEntry::class
    ],
    version = 4,
    exportSchema = false
)
abstract class StudentHelperDatabase : RoomDatabase() {
    abstract fun timetableDao(): TimetableDao
    abstract fun examDao(): ExamDao
    abstract fun reminderDao(): ReminderDao
    abstract fun studyMaterialDao(): StudyMaterialDao

    companion object {
        private const val DATABASE_NAME = "student_helper.db"

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `study_materials` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `subject_name` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `file_name` TEXT NOT NULL,
                        `local_file_path` TEXT NOT NULL,
                        `mime_type` TEXT NOT NULL,
                        `file_size_bytes` INTEGER NOT NULL,
                        `added_date` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `exams` ADD COLUMN `exam_time` TEXT NOT NULL DEFAULT '09:00'"
                )
                db.execSQL(
                    "ALTER TABLE `reminders` ADD COLUMN `reminder_time` TEXT NOT NULL DEFAULT '09:00'"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `exams` ADD COLUMN `alarm_trigger_millis` INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE `exams` ADD COLUMN `is_alarm_enabled` INTEGER NOT NULL DEFAULT 1"
                )
                db.execSQL(
                    "ALTER TABLE `exams` ADD COLUMN `lead_time_minutes` INTEGER NOT NULL DEFAULT 60"
                )
                db.execSQL(
                    "ALTER TABLE `reminders` ADD COLUMN `alarm_trigger_millis` INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE `reminders` ADD COLUMN `is_alarm_enabled` INTEGER NOT NULL DEFAULT 1"
                )
                db.execSQL(
                    "ALTER TABLE `reminders` ADD COLUMN `lead_time_minutes` INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        @Volatile
        private var INSTANCE: StudentHelperDatabase? = null

        fun getInstance(context: Context): StudentHelperDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudentHelperDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
