package com.example.data.repository

import com.example.data.local.ExamDao
import com.example.data.local.ReminderDao
import com.example.data.local.StudyMaterialDao
import com.example.data.local.TimetableDao
import com.example.data.model.ExamEntry
import com.example.data.model.ReminderEntry
import com.example.data.model.StudyMaterialEntry
import com.example.data.model.TimetableEntry
import kotlinx.coroutines.flow.Flow

class AcademicRepository(
    private val timetableDao: TimetableDao,
    private val examDao: ExamDao,
    private val reminderDao: ReminderDao,
    private val studyMaterialDao: StudyMaterialDao
) {
    val allTimetableEntries: Flow<List<TimetableEntry>> = timetableDao.getAllTimetableEntries()
    val allExams: Flow<List<ExamEntry>> = examDao.getAllExamsChronological()
    val allReminders: Flow<List<ReminderEntry>> = reminderDao.getAllReminders()
    val allStudyMaterials: Flow<List<StudyMaterialEntry>> = studyMaterialDao.getAllMaterials()

    fun getTimetableForDay(day: String): Flow<List<TimetableEntry>> =
        timetableDao.getTimetableByDay(day)

    fun getStudyMaterialById(id: Int): Flow<StudyMaterialEntry?> =
        studyMaterialDao.getMaterialById(id)

    fun getReminderById(id: Int): Flow<ReminderEntry?> =
        reminderDao.getReminderById(id)

    suspend fun getAllExamsSnapshot(): List<ExamEntry> = examDao.getAllExamsSnapshot()

    suspend fun getActiveRemindersSnapshot(): List<ReminderEntry> =
        reminderDao.getActiveRemindersSnapshot()

    suspend fun addTimetableEntry(entry: TimetableEntry): Long = timetableDao.insert(entry)

    suspend fun deleteTimetableEntry(entry: TimetableEntry) = timetableDao.delete(entry)

    suspend fun addExam(exam: ExamEntry): Long = examDao.insert(exam)

    suspend fun updateExam(exam: ExamEntry) = examDao.update(exam)

    suspend fun deleteExam(exam: ExamEntry) = examDao.delete(exam)

    suspend fun addReminder(reminder: ReminderEntry): Long = reminderDao.insert(reminder)

    suspend fun updateReminder(reminder: ReminderEntry) = reminderDao.update(reminder)

    suspend fun toggleReminderCompleted(reminder: ReminderEntry) {
        reminderDao.update(reminder.copy(isCompleted = !reminder.isCompleted))
    }

    suspend fun deleteReminder(reminder: ReminderEntry) = reminderDao.delete(reminder)

    suspend fun addStudyMaterial(material: StudyMaterialEntry): Long =
        studyMaterialDao.insert(material)

    suspend fun deleteStudyMaterial(material: StudyMaterialEntry) =
        studyMaterialDao.delete(material)
}
