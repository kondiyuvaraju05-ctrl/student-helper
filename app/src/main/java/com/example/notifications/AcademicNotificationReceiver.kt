package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.StudentHelperDatabase
import com.example.data.utils.AcademicDateUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AcademicNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(AcademicNotificationScheduler.EXTRA_TYPE)
            ?: AcademicNotificationScheduler.TYPE_REMINDER
        val itemId = intent.getIntExtra(AcademicNotificationScheduler.EXTRA_ITEM_ID, -1)
        val expectedTriggerMillis = intent.getLongExtra(
            AcademicNotificationScheduler.EXTRA_TRIGGER_MILLIS,
            0L
        )
        val fallbackTitle = intent.getStringExtra(AcademicNotificationScheduler.EXTRA_TITLE)
            ?: "Student Helper"
        val fallbackMessage = intent.getStringExtra(AcademicNotificationScheduler.EXTRA_MESSAGE)
            ?: "You have a scheduled item."
        val targetRoute = intent.getStringExtra(AcademicNotificationScheduler.EXTRA_TARGET_ROUTE)
            ?: if (type == AcademicNotificationScheduler.TYPE_EXAM) "exams" else "reminders"

        if (itemId <= 0) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = StudentHelperDatabase.getInstance(appContext)
                if (type == AcademicNotificationScheduler.TYPE_REMINDER) {
                    val reminder = db.reminderDao().getReminderByIdOnce(itemId) ?: return@launch
                    if (reminder.isCompleted || !reminder.isAlarmEnabled) return@launch
                    val savedTrigger = reminder.alarmTriggerMillis.takeIf { it > 0L }
                        ?: AcademicDateUtils.isoDateTimeToEpochMillis(
                            reminder.reminderDate,
                            reminder.reminderTime
                        ) ?: 0L
                    if (expectedTriggerMillis > 0L && savedTrigger > 0L && savedTrigger != expectedTriggerMillis) {
                        // Reminder was edited to a new time; ignore stale broadcast
                        return@launch
                    }

                    val formattedTime = AcademicDateUtils.formatTime12h(reminder.reminderTime)
                    val formattedDate = AcademicDateUtils.isoDateToDisplay(reminder.reminderDate)
                    AcademicNotificationScheduler.showNotification(
                        context = appContext,
                        type = AcademicNotificationScheduler.TYPE_REMINDER,
                        notificationId = 20_000 + reminder.id,
                        title = "Reminder: ${reminder.title}",
                        message = "$formattedTime • $formattedDate",
                        targetRoute = targetRoute
                    )
                } else {
                    val exam = db.examDao().getExamByIdOnce(itemId) ?: return@launch
                    if (!exam.isAlarmEnabled) return@launch
                    val savedTrigger = exam.alarmTriggerMillis.takeIf { it > 0L }
                        ?: AcademicDateUtils.isoDateTimeToEpochMillis(exam.examDate, exam.examTime)
                        ?: 0L
                    if (expectedTriggerMillis > 0L && savedTrigger > 0L && savedTrigger != expectedTriggerMillis) {
                        return@launch
                    }

                    val formattedTime = AcademicDateUtils.formatTime12h(exam.examTime)
                    val formattedDate = AcademicDateUtils.isoDateToDisplay(exam.examDate)
                    val notesSuffix = if (exam.notes.isNotBlank()) " • ${exam.notes}" else ""
                    AcademicNotificationScheduler.showNotification(
                        context = appContext,
                        type = AcademicNotificationScheduler.TYPE_EXAM,
                        notificationId = 10_000 + exam.id,
                        title = "Exam: ${exam.subjectName}",
                        message = "Scheduled for $formattedTime ($formattedDate)$notesSuffix",
                        targetRoute = targetRoute
                    )
                }
            } catch (_: Exception) {
                AcademicNotificationScheduler.showNotification(
                    context = appContext,
                    type = type,
                    notificationId = if (type == AcademicNotificationScheduler.TYPE_EXAM) {
                        10_000 + itemId
                    } else {
                        20_000 + itemId
                    },
                    title = fallbackTitle,
                    message = fallbackMessage,
                    targetRoute = targetRoute
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
