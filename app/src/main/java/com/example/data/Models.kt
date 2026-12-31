package com.example.data

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

const val DEFAULT_DAILY_GOAL_MINUTES = 30
const val MIN_VALID_MINUTES = 1
const val MAX_VALID_MINUTES = 1440
const val WATER_INCREMENT_ML = 250

enum class ActivityType(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    WALKING(R.string.activity_walking, Icons.AutoMirrored.Rounded.DirectionsWalk),
    CYCLING(R.string.activity_cycling, Icons.AutoMirrored.Rounded.DirectionsBike),
    BADMINTON(R.string.activity_badminton, Icons.Rounded.SportsTennis),
    GYM(R.string.activity_gym, Icons.Rounded.FitnessCenter),
    OTHER(R.string.activity_other, Icons.Rounded.MoreHoriz);

    companion object {
        fun fromNameOrOther(name: String?): ActivityType =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: OTHER
    }
}

data class ActivityEntry(
    val id: String,
    val dateKey: String,
    val type: ActivityType,
    val minutes: Int,
    val timestampMillis: Long,
)

data class WaterEntry(
    val id: String,
    val dateKey: String,
    val amountMl: Int,
    val timestampMillis: Long,
)

data class DaySummary(
    val dateKey: String,
    val activeMinutes: Int,
    val waterMl: Int,
    val entries: List<ActivityEntry>,
    val isToday: Boolean,
)

data class CampusFitData(
    val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
    val activities: List<ActivityEntry> = emptyList(),
    val waterEntries: List<WaterEntry> = emptyList(),
)

sealed interface MinutesValidation {
    data class Valid(val minutes: Int) : MinutesValidation
    data object Empty : MinutesValidation
    data object NotWholeNumber : MinutesValidation
    data object OutOfRange : MinutesValidation
}

fun validateWholeMinutes(rawInput: String): MinutesValidation {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) return MinutesValidation.Empty
    // Reject decimals, signs, spaces, or letters strictly — whole digits only.
    if (!trimmed.all { it in '0'..'9' }) return MinutesValidation.NotWholeNumber
    val parsed = trimmed.toLongOrNull() ?: return MinutesValidation.OutOfRange
    if (parsed < MIN_VALID_MINUTES || parsed > MAX_VALID_MINUTES) return MinutesValidation.OutOfRange
    return MinutesValidation.Valid(parsed.toInt())
}
