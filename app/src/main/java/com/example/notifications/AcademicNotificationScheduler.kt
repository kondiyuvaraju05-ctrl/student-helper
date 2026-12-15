package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.ExamEntry
import com.example.data.model.ReminderEntry
import com.example.data.utils.AcademicDateUtils

object AcademicNotificationScheduler {
    const val CHANNEL_EXAMS = "student_helper_exams_notifications_v2"
    const val CHANNEL_REMINDERS = "student_helper_reminders_notifications_v2"

    const val EXTRA_TYPE = "extra_alert_type"
    const val EXTRA_ITEM_ID = "extra_item_id"
    const val EXTRA_TRIGGER_MILLIS = "extra_trigger_millis"
    const val EXTRA_TITLE = "extra_alert_title"
    const val EXTRA_MESSAGE = "extra_alert_message"
    const val EXTRA_TARGET_ROUTE = "extra_target_route"

    const val TYPE_EXAM = "exam"
    const val TYPE_REMINDER = "reminder"

    private const val EXAM_REQUEST_BASE = 100_000
    private const val EXAM_LEGACY_EARLY_REQUEST_BASE = 200_000
    private const val REMINDER_REQUEST_BASE = 300_000
    private const val REMINDER_LEGACY_EARLY_REQUEST_BASE = 400_000

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notificationSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val examChannel = NotificationChannel(
            CHANNEL_EXAMS,
            "Exam Notifications",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications shown at your exact scheduled exam time"
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            enableVibration(true)
            setSound(notificationSoundUri, audioAttributes)
            setShowBadge(true)
        }

        val reminderChannel = NotificationChannel(
            CHANNEL_REMINDERS,
            "Reminder Notifications",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications shown at your exact scheduled reminder time"
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            enableVibration(true)
            setSound(notificationSoundUri, audioAttributes)
            setShowBadge(true)
        }

        manager.createNotificationChannel(examChannel)
        manager.createNotificationChannel(reminderChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun canDeliverAtExactTime(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun openExactTimingSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }
    }

    fun scheduleExamNotifications(context: Context, exam: ExamEntry) {
        createNotificationChannels(context)
        cancelExamNotifications(context, exam.id)
        if (!exam.isAlarmEnabled) return

        val triggerMillis = exam.alarmTriggerMillis.takeIf { it > 0L }
            ?: AcademicDateUtils.isoDateTimeToEpochMillis(exam.examDate, exam.examTime)
            ?: return

        if (triggerMillis <= System.currentTimeMillis()) return

        val formattedTime = AcademicDateUtils.formatTime12h(exam.examTime)
        val formattedDate = AcademicDateUtils.isoDateToDisplay(exam.examDate)
        val notesSuffix = if (exam.notes.isNotBlank()) " • ${exam.notes}" else ""

        scheduleNotificationDelivery(
            context = context,
            requestCode = EXAM_REQUEST_BASE + exam.id,
            triggerAtMillis = triggerMillis,
            type = TYPE_EXAM,
            itemId = exam.id,
            title = "Exam: ${exam.subjectName}",
            message = "Scheduled for $formattedTime ($formattedDate)$notesSuffix",
            targetRoute = "exams"
        )
    }

    fun cancelExamNotifications(context: Context, examId: Int) {
        cancelScheduledDelivery(context, EXAM_REQUEST_BASE + examId)
        cancelScheduledDelivery(context, EXAM_LEGACY_EARLY_REQUEST_BASE + examId)
        NotificationManagerCompat.from(context).cancel(10_000 + examId)
    }

    fun scheduleReminderNotification(context: Context, reminder: ReminderEntry) {
        createNotificationChannels(context)
        cancelReminderNotification(context, reminder.id)
        if (reminder.isCompleted || !reminder.isAlarmEnabled) return

        val triggerMillis = reminder.alarmTriggerMillis.takeIf { it > 0L }
            ?: AcademicDateUtils.isoDateTimeToEpochMillis(
                reminder.reminderDate,
                reminder.reminderTime
            ) ?: return

        if (triggerMillis <= System.currentTimeMillis()) return

        val formattedTime = AcademicDateUtils.formatTime12h(reminder.reminderTime)
        val formattedDate = AcademicDateUtils.isoDateToDisplay(reminder.reminderDate)

        scheduleNotificationDelivery(
            context = context,
            requestCode = REMINDER_REQUEST_BASE + reminder.id,
            triggerAtMillis = triggerMillis,
            type = TYPE_REMINDER,
            itemId = reminder.id,
            title = "Reminder: ${reminder.title}",
            message = "$formattedTime • $formattedDate",
            targetRoute = "reminders"
        )
    }

    fun cancelReminderNotification(context: Context, reminderId: Int) {
        cancelScheduledDelivery(context, REMINDER_REQUEST_BASE + reminderId)
        cancelScheduledDelivery(context, REMINDER_LEGACY_EARLY_REQUEST_BASE + reminderId)
        NotificationManagerCompat.from(context).cancel(20_000 + reminderId)
    }

    fun showNotification(
        context: Context,
        type: String,
        notificationId: Int,
        title: String,
        message: String,
        targetRoute: String
    ) {
        createNotificationChannels(context)
        if (!hasNotificationPermission(context)) return

        val channelId = if (type == TYPE_EXAM) CHANNEL_EXAMS else CHANNEL_REMINDERS
        val category = if (type == TYPE_EXAM) {
            NotificationCompat.CATEGORY_EVENT
        } else {
            NotificationCompat.CATEGORY_REMINDER
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_ROUTE, targetRoute)
        }

        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(category)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentPendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission revoked at runtime
        }
    }

    private fun scheduleNotificationDelivery(
        context: Context,
        requestCode: Int,
        triggerAtMillis: Long,
        type: String,
        itemId: Int,
        title: String,
        message: String,
        targetRoute: String
    ) {
        val scheduler = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AcademicNotificationReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, type)
            putExtra(EXTRA_ITEM_ID, itemId)
            putExtra(EXTRA_TRIGGER_MILLIS, triggerAtMillis)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
            putExtra(EXTRA_TARGET_ROUTE, targetRoute)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Internal AlarmManager scheduling only: fires BroadcastReceiver to show a normal notification
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (scheduler.canScheduleExactAlarms()) {
                    scheduler.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    scheduler.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } else {
                scheduler.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            scheduler.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun cancelScheduledDelivery(context: Context, requestCode: Int) {
        val scheduler = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AcademicNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            scheduler.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
