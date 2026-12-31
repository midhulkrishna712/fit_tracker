package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

interface DateProvider {
    fun todayKey(): String
    fun nowMillis(): Long
    fun millisUntilNextMidnight(): Long
}

class SystemDateProvider(
    private val timeZoneProvider: () -> TimeZone = { TimeZone.getDefault() },
) : DateProvider {
    override fun todayKey(): String {
        val cal = Calendar.getInstance(timeZoneProvider())
        return DateUtils.formatKey(cal)
    }

    override fun nowMillis(): Long = System.currentTimeMillis()

    override fun millisUntilNextMidnight(): Long {
        val tz = timeZoneProvider()
        val now = Calendar.getInstance(tz)
        val nextMidnight = (now.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 50)
        }
        return (nextMidnight.timeInMillis - now.timeInMillis).coerceAtLeast(1_000L)
    }
}

object DateUtils {
    private const val KEY_PATTERN = "yyyy-MM-dd"

    fun formatKey(calendar: Calendar): String {
        val sdf = SimpleDateFormat(KEY_PATTERN, Locale.ROOT).apply {
            timeZone = calendar.timeZone
            isLenient = false
        }
        return sdf.format(calendar.time)
    }

    fun parseKeyToCalendar(dateKey: String, timeZone: TimeZone = TimeZone.getDefault()): Calendar? {
        val parts = dateKey.split("-")
        if (parts.size != 3) return null
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        if (month !in 1..12 || day !in 1..31) return null
        return Calendar.getInstance(timeZone).apply {
            clear()
            isLenient = false
            set(year, month - 1, day, 12, 0, 0)
            try {
                // Trigger validation on non-lenient calendar
                timeInMillis
            } catch (_: IllegalArgumentException) {
                return null
            }
        }
    }

    fun isValidDateKey(dateKey: String): Boolean = parseKeyToCalendar(dateKey) != null

    fun shiftDays(
        dateKey: String,
        deltaDays: Int,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val cal = parseKeyToCalendar(dateKey, timeZone) ?: Calendar.getInstance(timeZone)
        cal.add(Calendar.DAY_OF_YEAR, deltaDays)
        return formatKey(cal)
    }

    /** Returns 7 local calendar date keys ordered from oldest (today - 6) to newest (today). */
    fun lastSevenDayKeys(
        todayKey: String,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): List<String> = (-6..0).map { offset -> shiftDays(todayKey, offset, timeZone) }

    fun formatFullDate(
        dateKey: String,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val cal = parseKeyToCalendar(dateKey, timeZone) ?: return dateKey
        val sdf = SimpleDateFormat("EEEE, MMM d", locale).apply { this.timeZone = timeZone }
        return sdf.format(cal.time)
    }

    fun formatShortRange(
        startKey: String,
        endKey: String,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val startCal = parseKeyToCalendar(startKey, timeZone) ?: return "$startKey – $endKey"
        val endCal = parseKeyToCalendar(endKey, timeZone) ?: return "$startKey – $endKey"
        val startFmt = SimpleDateFormat("MMM d", locale).apply { this.timeZone = timeZone }
        val endFmt = SimpleDateFormat("MMM d", locale).apply { this.timeZone = timeZone }
        return "${startFmt.format(startCal.time)} – ${endFmt.format(endCal.time)}"
    }

    fun formatDayOfWeekShort(
        dateKey: String,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val cal = parseKeyToCalendar(dateKey, timeZone) ?: return dateKey
        val sdf = SimpleDateFormat("EEE", locale).apply { this.timeZone = timeZone }
        return sdf.format(cal.time)
    }

    fun formatDayNumber(
        dateKey: String,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val cal = parseKeyToCalendar(dateKey, timeZone) ?: return ""
        val sdf = SimpleDateFormat("d", locale).apply { this.timeZone = timeZone }
        return sdf.format(cal.time)
    }
}
