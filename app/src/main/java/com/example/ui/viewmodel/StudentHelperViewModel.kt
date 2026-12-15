package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.StudentHelperDatabase
import com.example.data.model.ExamEntry
import com.example.data.model.ReminderEntry
import com.example.data.model.StudyMaterialEntry
import com.example.data.model.TimetableEntry
import com.example.data.repository.AcademicRepository
import com.example.data.utils.AcademicDateUtils
import com.example.data.utils.StudyMaterialFileManager
import com.example.notifications.AcademicNotificationScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardSummary(
    val todayWeekday: String = AcademicDateUtils.currentWeekdayName(),
    val todayClasses: List<TimetableEntry> = emptyList(),
    val totalClassesCount: Int = 0,
    val upcomingExams: List<ExamEntry> = emptyList(),
    val nextExam: ExamEntry? = null,
    val activeRemindersCount: Int = 0,
    val totalRemindersCount: Int = 0,
    val nextReminder: ReminderEntry? = null,
    val studyMaterialsCount: Int = 0,
    val latestMaterial: StudyMaterialEntry? = null
)

class StudentHelperViewModel(application: Application) : AndroidViewModel(application) {

    private val database = StudentHelperDatabase.getInstance(application)
    private val repository = AcademicRepository(
        timetableDao = database.timetableDao(),
        examDao = database.examDao(),
        reminderDao = database.reminderDao(),
        studyMaterialDao = database.studyMaterialDao()
    )

    private val _selectedDay = MutableStateFlow(AcademicDateUtils.currentWeekdayName())
    val selectedDay: StateFlow<String> = _selectedDay.asStateFlow()

    val allTimetableEntries: StateFlow<List<TimetableEntry>> = repository.allTimetableEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val selectedDayClasses: StateFlow<List<TimetableEntry>> = combine(
        allTimetableEntries,
        selectedDay
    ) { entries, day ->
        entries.filter { it.day.equals(day, ignoreCase = true) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val classCountsByDay: StateFlow<Map<String, Int>> = allTimetableEntries
        .combine(_selectedDay) { entries, _ ->
            AcademicDateUtils.WEEKDAYS.associateWith { day ->
                entries.count { it.day.equals(day, ignoreCase = true) }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    val exams: StateFlow<List<ExamEntry>> = repository.allExams
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val reminders: StateFlow<List<ReminderEntry>> = repository.allReminders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val studyMaterials: StateFlow<List<StudyMaterialEntry>> = repository.allStudyMaterials
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val dashboardSummary: StateFlow<DashboardSummary> = combine(
        allTimetableEntries,
        exams,
        reminders,
        studyMaterials
    ) { timetableList, examList, reminderList, materialList ->
        val todayName = AcademicDateUtils.currentWeekdayName()
        val todayIso = AcademicDateUtils.todayIsoDate()
        val todayClasses = timetableList.filter { it.day.equals(todayName, ignoreCase = true) }
        val upcomingExams = examList.filter { it.examDate >= todayIso }
        val activeReminders = reminderList.filter { !it.isCompleted }

        DashboardSummary(
            todayWeekday = todayName,
            todayClasses = todayClasses,
            totalClassesCount = timetableList.size,
            upcomingExams = upcomingExams,
            nextExam = upcomingExams.firstOrNull() ?: examList.firstOrNull(),
            activeRemindersCount = activeReminders.size,
            totalRemindersCount = reminderList.size,
            nextReminder = activeReminders.firstOrNull(),
            studyMaterialsCount = materialList.size,
            latestMaterial = materialList.firstOrNull()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardSummary()
    )

    fun getStudyMaterialById(id: Int): Flow<StudyMaterialEntry?> =
        repository.getStudyMaterialById(id)

    fun getReminderById(id: Int): Flow<ReminderEntry?> =
        repository.getReminderById(id)

    fun selectDay(day: String) {
        if (day in AcademicDateUtils.WEEKDAYS) {
            _selectedDay.value = day
        }
    }

    fun addTimetableEntry(
        subjectName: String,
        day: String,
        startTime24h: String,
        endTime24h: String,
        room: String = "",
        onSaved: () -> Unit = {}
    ) {
        val trimmedSubject = subjectName.trim()
        if (trimmedSubject.isEmpty()) return
        if (day !in AcademicDateUtils.WEEKDAYS) return
        if (!AcademicDateUtils.isEndTimeAfterStartTime(startTime24h, endTime24h)) return

        viewModelScope.launch {
            repository.addTimetableEntry(
                TimetableEntry(
                    subjectName = trimmedSubject,
                    day = day,
                    startTime = startTime24h,
                    endTime = endTime24h,
                    room = room.trim()
                )
            )
            _selectedDay.value = day
            onSaved()
        }
    }

    fun deleteTimetableEntry(entry: TimetableEntry) {
        viewModelScope.launch {
            repository.deleteTimetableEntry(entry)
        }
    }

    fun restoreTimetableEntry(entry: TimetableEntry) {
        viewModelScope.launch {
            repository.addTimetableEntry(entry.copy(id = 0))
        }
    }

    fun addExam(
        subjectName: String,
        examDateIso: String,
        examTime24h: String,
        notes: String = "",
        onSaved: () -> Unit = {}
    ) {
        val trimmedSubject = subjectName.trim()
        if (trimmedSubject.isEmpty()) return
        if (!AcademicDateUtils.isValidIsoDate(examDateIso)) return
        val triggerMillis = AcademicDateUtils.isoDateTimeToEpochMillis(examDateIso, examTime24h) ?: return
        if (triggerMillis <= System.currentTimeMillis()) return

        viewModelScope.launch {
            val entry = ExamEntry(
                subjectName = trimmedSubject,
                examDate = examDateIso,
                examTime = examTime24h,
                alarmTriggerMillis = triggerMillis,
                isAlarmEnabled = true,
                leadTimeMinutes = 0,
                notes = notes.trim()
            )
            val insertedId = repository.addExam(entry).toInt()
            AcademicNotificationScheduler.scheduleExamNotifications(
                context = getApplication(),
                exam = entry.copy(id = insertedId)
            )
            onSaved()
        }
    }

    fun toggleExamAlarm(exam: ExamEntry) {
        viewModelScope.launch {
            val triggerMillis = exam.alarmTriggerMillis.takeIf { it > 0L }
                ?: AcademicDateUtils.isoDateTimeToEpochMillis(exam.examDate, exam.examTime)
                ?: 0L
            val updated = exam.copy(
                isAlarmEnabled = !exam.isAlarmEnabled,
                alarmTriggerMillis = triggerMillis
            )
            repository.updateExam(updated)
            if (updated.isAlarmEnabled) {
                com.example.notifications.AcademicNotificationScheduler.scheduleExamNotifications(
                    context = getApplication(),
                    exam = updated
                )
            } else {
                com.example.notifications.AcademicNotificationScheduler.cancelExamNotifications(
                    context = getApplication(),
                    examId = updated.id
                )
            }
        }
    }

    fun deleteExam(exam: ExamEntry) {
        viewModelScope.launch {
            com.example.notifications.AcademicNotificationScheduler.cancelExamNotifications(
                context = getApplication(),
                examId = exam.id
            )
            repository.deleteExam(exam)
        }
    }

    fun restoreExam(exam: ExamEntry) {
        viewModelScope.launch {
            val insertedId = repository.addExam(exam.copy(id = 0)).toInt()
            com.example.notifications.AcademicNotificationScheduler.scheduleExamNotifications(
                context = getApplication(),
                exam = exam.copy(id = insertedId)
            )
        }
    }

    fun addReminder(
        title: String,
        reminderDateIso: String,
        reminderTime24h: String,
        onSaved: () -> Unit = {}
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return
        if (!AcademicDateUtils.isValidIsoDate(reminderDateIso)) return
        val triggerMillis = AcademicDateUtils.isoDateTimeToEpochMillis(reminderDateIso, reminderTime24h) ?: return
        if (triggerMillis <= System.currentTimeMillis()) return

        viewModelScope.launch {
            val entry = ReminderEntry(
                title = trimmedTitle,
                reminderDate = reminderDateIso,
                reminderTime = reminderTime24h,
                alarmTriggerMillis = triggerMillis,
                isAlarmEnabled = true,
                leadTimeMinutes = 0
            )
            val insertedId = repository.addReminder(entry).toInt()
            AcademicNotificationScheduler.scheduleReminderNotification(
                context = getApplication(),
                reminder = entry.copy(id = insertedId)
            )
            onSaved()
        }
    }

    fun updateReminder(
        existing: ReminderEntry,
        title: String,
        reminderDateIso: String,
        reminderTime24h: String,
        onSaved: () -> Unit = {}
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return
        if (!AcademicDateUtils.isValidIsoDate(reminderDateIso)) return
        val triggerMillis = AcademicDateUtils.isoDateTimeToEpochMillis(reminderDateIso, reminderTime24h) ?: return
        if (triggerMillis <= System.currentTimeMillis()) return

        viewModelScope.launch {
            AcademicNotificationScheduler.cancelReminderNotification(
                context = getApplication(),
                reminderId = existing.id
            )
            val updated = existing.copy(
                title = trimmedTitle,
                reminderDate = reminderDateIso,
                reminderTime = reminderTime24h,
                alarmTriggerMillis = triggerMillis,
                isAlarmEnabled = true,
                leadTimeMinutes = 0,
                isCompleted = false
            )
            repository.updateReminder(updated)
            AcademicNotificationScheduler.scheduleReminderNotification(
                context = getApplication(),
                reminder = updated
            )
            onSaved()
        }
    }

    fun rescheduleAllActiveNotifications() {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val examsSnapshot = repository.getAllExamsSnapshot()
            val remindersSnapshot = repository.getActiveRemindersSnapshot()
            examsSnapshot.forEach { exam ->
                AcademicNotificationScheduler.scheduleExamNotifications(context, exam)
            }
            remindersSnapshot.forEach { reminder ->
                AcademicNotificationScheduler.scheduleReminderNotification(context, reminder)
            }
        }
    }

    fun toggleReminderAlarm(reminder: ReminderEntry) {
        viewModelScope.launch {
            val triggerMillis = reminder.alarmTriggerMillis.takeIf { it > 0L }
                ?: AcademicDateUtils.isoDateTimeToEpochMillis(reminder.reminderDate, reminder.reminderTime)
                ?: 0L
            val updated = reminder.copy(
                isAlarmEnabled = !reminder.isAlarmEnabled,
                alarmTriggerMillis = triggerMillis
            )
            repository.updateReminder(updated)
            if (updated.isAlarmEnabled && !updated.isCompleted) {
                com.example.notifications.AcademicNotificationScheduler.scheduleReminderNotification(
                    context = getApplication(),
                    reminder = updated
                )
            } else {
                com.example.notifications.AcademicNotificationScheduler.cancelReminderNotification(
                    context = getApplication(),
                    reminderId = updated.id
                )
            }
        }
    }

    fun toggleReminder(reminder: ReminderEntry) {
        viewModelScope.launch {
            val updated = reminder.copy(isCompleted = !reminder.isCompleted)
            repository.toggleReminderCompleted(reminder)
            if (updated.isCompleted) {
                com.example.notifications.AcademicNotificationScheduler.cancelReminderNotification(
                    context = getApplication(),
                    reminderId = reminder.id
                )
            } else {
                com.example.notifications.AcademicNotificationScheduler.scheduleReminderNotification(
                    context = getApplication(),
                    reminder = updated
                )
            }
        }
    }

    fun deleteReminder(reminder: ReminderEntry) {
        viewModelScope.launch {
            com.example.notifications.AcademicNotificationScheduler.cancelReminderNotification(
                context = getApplication(),
                reminderId = reminder.id
            )
            repository.deleteReminder(reminder)
        }
    }

    fun restoreReminder(reminder: ReminderEntry) {
        viewModelScope.launch {
            val insertedId = repository.addReminder(reminder.copy(id = 0)).toInt()
            if (!reminder.isCompleted) {
                com.example.notifications.AcademicNotificationScheduler.scheduleReminderNotification(
                    context = getApplication(),
                    reminder = reminder.copy(id = insertedId)
                )
            }
        }
    }

    fun uploadStudyMaterial(
        sourceUri: Uri,
        title: String,
        subjectName: String,
        category: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val trimmedTitle = title.trim()
        val trimmedSubject = subjectName.trim()
        if (trimmedTitle.isEmpty() || trimmedSubject.isEmpty()) return

        viewModelScope.launch {
            val copyResult = StudyMaterialFileManager.copyUriToPrivateStorage(
                context = getApplication(),
                sourceUri = sourceUri
            )
            copyResult.fold(
                onSuccess = { copied ->
                    repository.addStudyMaterial(
                        StudyMaterialEntry(
                            title = trimmedTitle,
                            subjectName = trimmedSubject,
                            category = category,
                            fileName = copied.fileName,
                            localFilePath = copied.localFilePath,
                            mimeType = copied.mimeType,
                            fileSizeBytes = copied.fileSizeBytes,
                            addedDate = AcademicDateUtils.todayIsoDate()
                        )
                    )
                    onSuccess()
                },
                onFailure = { error ->
                    onError(error.message ?: "Could not save the selected file.")
                }
            )
        }
    }

    fun deleteStudyMaterial(material: StudyMaterialEntry, deleteFileFromDisk: Boolean = true) {
        viewModelScope.launch {
            repository.deleteStudyMaterial(material)
            if (deleteFileFromDisk) {
                StudyMaterialFileManager.deleteLocalFile(material.localFilePath)
            }
        }
    }

    fun restoreStudyMaterial(material: StudyMaterialEntry) {
        viewModelScope.launch {
            repository.addStudyMaterial(material.copy(id = 0))
        }
    }
}
