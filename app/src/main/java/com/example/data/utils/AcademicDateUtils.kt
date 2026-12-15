package com.example.data.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object AcademicDateUtils {
    val WEEKDAYS: List<String> = listOf(
        "Monday",
        "Tuesday",
        "Wednesday",
        "Thursday",
        "Friday",
        "Saturday",
        "Sunday"
    )

    fun shortDayLabel(day: String): String = day.take(3)

    fun currentWeekdayName(): String {
        val cal = Calendar.getInstance()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Monday"
            Calendar.TUESDAY -> "Tuesday"
            Calendar.WEDNESDAY -> "Wednesday"
            Calendar.THURSDAY -> "Thursday"
            Calendar.FRIDAY -> "Friday"
            Calendar.SATURDAY -> "Saturday"
            Calendar.SUNDAY -> "Sunday"
            else -> "Monday"
        }
    }

    fun currentHourOfDay(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    fun todayIsoDate(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date())
    }

    fun todayDisplayDate(): String {
        val formatter = SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault())
        return formatter.format(Date())
    }

    fun utcMillisToIsoDate(utcMillis: Long): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return formatter.format(Date(utcMillis))
    }

    fun isoDateToDisplay(isoDate: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
            }
            val parsed = parser.parse(isoDate) ?: return isoDate
            val display = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
            display.format(parsed)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun isoDateToShortMonthAndDay(isoDate: String): Pair<String, String> {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
            }
            val parsed = parser.parse(isoDate) ?: return "---" to "--"
            val monthFmt = SimpleDateFormat("MMM", Locale.getDefault())
            val dayFmt = SimpleDateFormat("dd", Locale.US)
            monthFmt.format(parsed).uppercase(Locale.getDefault()) to dayFmt.format(parsed)
        } catch (_: Exception) {
            "---" to "--"
        }
    }

    fun isValidIsoDate(isoDate: String): Boolean {
        if (!Regex("""^\d{4}-\d{2}-\d{2}$""").matches(isoDate)) return false
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
            }
            parser.parse(isoDate) != null
        } catch (_: Exception) {
            false
        }
    }

    fun daysUntil(isoDate: String): Long? {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
            }
            val targetDate = parser.parse(isoDate) ?: return null
            val todayDate = parser.parse(todayIsoDate()) ?: return null
            val diffMillis = targetDate.time - todayDate.time
            TimeUnit.MILLISECONDS.toDays(diffMillis)
        } catch (_: Exception) {
            null
        }
    }

    fun countdownBadgeText(isoDate: String): String {
        val days = daysUntil(isoDate) ?: return ""
        return when {
            days < 0L -> if (days == -1L) "Yesterday" else "${-days}d ago"
            days == 0L -> "Today"
            days == 1L -> "Tomorrow"
            else -> "In ${days}d"
        }
    }

    fun formatTime24h(hour: Int, minute: Int): String {
        return String.format(Locale.US, "%02d:%02d", hour, minute)
    }

    fun formatTime12h(time24h: String): String {
        val parts = time24h.split(":")
        if (parts.size != 2) return time24h
        val hour = parts[0].toIntOrNull() ?: return time24h
        val minute = parts[1].toIntOrNull() ?: return time24h
        val period = if (hour < 12) "AM" else "PM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format(Locale.US, "%d:%02d %s", displayHour, minute, period)
    }

    fun timeToMinutes(time24h: String): Int? {
        val parts = time24h.split(":")
        if (parts.size != 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null
        return hour * 60 + minute
    }

    fun isEndTimeAfterStartTime(startTime24h: String, endTime24h: String): Boolean {
        val start = timeToMinutes(startTime24h) ?: return false
        val end = timeToMinutes(endTime24h) ?: return false
        return end > start
    }

    fun formatDuration(startTime24h: String, endTime24h: String): String {
        val start = timeToMinutes(startTime24h) ?: return ""
        val end = timeToMinutes(endTime24h) ?: return ""
        val diff = end - start
        if (diff <= 0) return ""
        val hours = diff / 60
        val minutes = diff % 60
        return when {
            hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
            hours > 0 -> "${hours}h"
            else -> "${minutes}m"
        }
    }

    fun isoDateTimeToEpochMillis(isoDate: String, time24h: String): Long? {
        if (!isValidIsoDate(isoDate)) return null
        val parts = time24h.split(":")
        if (parts.size != 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null

        val dateParts = isoDate.split("-")
        if (dateParts.size != 3) return null
        val year = dateParts[0].toIntOrNull() ?: return null
        val month = dateParts[1].toIntOrNull() ?: return null
        val day = dateParts[2].toIntOrNull() ?: return null

        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun defaultUpcomingTime24h(): String {
        val cal = Calendar.getInstance().apply {
            add(Calendar.MINUTE, 5)
        }
        return formatTime24h(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    }
}
