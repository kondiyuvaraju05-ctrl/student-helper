package com.example.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "timetable")
data class TimetableEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "subject_name")
    val subjectName: String,
    @ColumnInfo(name = "day")
    val day: String,
    @ColumnInfo(name = "start_time")
    val startTime: String,
    @ColumnInfo(name = "end_time")
    val endTime: String,
    @ColumnInfo(name = "room")
    val room: String = ""
)

@Entity(tableName = "exams")
data class ExamEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "subject_name")
    val subjectName: String,
    @ColumnInfo(name = "exam_date")
    val examDate: String,
    @ColumnInfo(name = "exam_time")
    val examTime: String = "09:00",
    @ColumnInfo(name = "alarm_trigger_millis")
    val alarmTriggerMillis: Long = 0L,
    @ColumnInfo(name = "is_alarm_enabled")
    val isAlarmEnabled: Boolean = true,
    @ColumnInfo(name = "lead_time_minutes")
    val leadTimeMinutes: Int = 60,
    @ColumnInfo(name = "notes")
    val notes: String = ""
)

@Entity(tableName = "reminders")
data class ReminderEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "reminder_date")
    val reminderDate: String,
    @ColumnInfo(name = "reminder_time")
    val reminderTime: String = "09:00",
    @ColumnInfo(name = "alarm_trigger_millis")
    val alarmTriggerMillis: Long = 0L,
    @ColumnInfo(name = "is_alarm_enabled")
    val isAlarmEnabled: Boolean = true,
    @ColumnInfo(name = "lead_time_minutes")
    val leadTimeMinutes: Int = 0,
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false
)

@Entity(tableName = "study_materials")
data class StudyMaterialEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "subject_name")
    val subjectName: String,
    @ColumnInfo(name = "category")
    val category: String,
    @ColumnInfo(name = "file_name")
    val fileName: String,
    @ColumnInfo(name = "local_file_path")
    val localFilePath: String,
    @ColumnInfo(name = "mime_type")
    val mimeType: String,
    @ColumnInfo(name = "file_size_bytes")
    val fileSizeBytes: Long,
    @ColumnInfo(name = "added_date")
    val addedDate: String
)
