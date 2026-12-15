package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.StudentHelperDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val shouldReschedule = action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        if (!shouldReschedule) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = StudentHelperDatabase.getInstance(appContext)
                val exams = db.examDao().getAllExamsSnapshot()
                exams.forEach { exam ->
                    AcademicNotificationScheduler.scheduleExamNotifications(appContext, exam)
                }
                val activeReminders = db.reminderDao().getActiveRemindersSnapshot()
                activeReminders.forEach { reminder ->
                    AcademicNotificationScheduler.scheduleReminderNotification(appContext, reminder)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
