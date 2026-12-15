package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ExamEntry
import com.example.data.model.ReminderEntry
import com.example.data.model.StudyMaterialEntry
import com.example.data.model.TimetableEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface TimetableDao {
    @Query("SELECT * FROM timetable ORDER BY start_time ASC, id ASC")
    fun getAllTimetableEntries(): Flow<List<TimetableEntry>>

    @Query("SELECT * FROM timetable WHERE day = :day ORDER BY start_time ASC, id ASC")
    fun getTimetableByDay(day: String): Flow<List<TimetableEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: TimetableEntry): Long

    @Update
    suspend fun update(entry: TimetableEntry)

    @Delete
    suspend fun delete(entry: TimetableEntry)

    @Query("DELETE FROM timetable WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface ExamDao {
    @Query("SELECT * FROM exams ORDER BY exam_date ASC, exam_time ASC, id ASC")
    fun getAllExamsChronological(): Flow<List<ExamEntry>>

    @Query("SELECT * FROM exams ORDER BY exam_date ASC, exam_time ASC, id ASC")
    suspend fun getAllExamsSnapshot(): List<ExamEntry>

    @Query("SELECT * FROM exams WHERE id = :id LIMIT 1")
    suspend fun getExamByIdOnce(id: Int): ExamEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exam: ExamEntry): Long

    @Update
    suspend fun update(exam: ExamEntry)

    @Delete
    suspend fun delete(exam: ExamEntry)

    @Query("DELETE FROM exams WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY is_completed ASC, reminder_date ASC, reminder_time ASC, id DESC")
    fun getAllReminders(): Flow<List<ReminderEntry>>

    @Query("SELECT * FROM reminders WHERE is_completed = 0 ORDER BY reminder_date ASC, reminder_time ASC")
    suspend fun getActiveRemindersSnapshot(): List<ReminderEntry>

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    fun getReminderById(id: Int): Flow<ReminderEntry?>

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    suspend fun getReminderByIdOnce(id: Int): ReminderEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: ReminderEntry): Long

    @Update
    suspend fun update(reminder: ReminderEntry)

    @Delete
    suspend fun delete(reminder: ReminderEntry)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface StudyMaterialDao {
    @Query("SELECT * FROM study_materials ORDER BY id DESC")
    fun getAllMaterials(): Flow<List<StudyMaterialEntry>>

    @Query("SELECT * FROM study_materials WHERE id = :id LIMIT 1")
    fun getMaterialById(id: Int): Flow<StudyMaterialEntry?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(material: StudyMaterialEntry): Long

    @Delete
    suspend fun delete(material: StudyMaterialEntry)
}
