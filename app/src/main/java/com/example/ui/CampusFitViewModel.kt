package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.ActivityEntry
import com.example.data.ActivityType
import com.example.data.CampusFitData
import com.example.data.CampusFitRepository
import com.example.data.DEFAULT_DAILY_GOAL_MINUTES
import com.example.data.DateProvider
import com.example.data.DateUtils
import com.example.data.DaySummary
import com.example.data.MAX_VALID_MINUTES
import com.example.data.MIN_VALID_MINUTES
import com.example.data.WATER_INCREMENT_ML
import com.example.data.WaterEntry
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class CampusTab {
    TODAY,
    WEEK,
}

data class CampusFitUiState(
    val selectedTab: CampusTab = CampusTab.TODAY,
    val todayKey: String,
    val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
    val todayActiveMinutes: Int = 0,
    val todayWaterMl: Int = 0,
    val todayEntries: List<ActivityEntry> = emptyList(),
    val canUndoWaterToday: Boolean = false,
    val weekDays: List<DaySummary> = emptyList(),
    val weeklyTotalMinutes: Int = 0,
    val goalDaysMetCount: Int = 0,
    val selectedWeekDateKey: String = todayKey,
) {
    /** Progress fraction strictly capped at 1f for the progress ring visual. */
    val ringProgress: Float
        get() = if (dailyGoalMinutes <= 0) {
            0f
        } else {
            (todayActiveMinutes.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)
        }

    val ringPercent: Int
        get() = if (dailyGoalMinutes <= 0) {
            0
        } else {
            ((todayActiveMinutes.toFloat() / dailyGoalMinutes.toFloat()) * 100f).toInt()
        }

    val isGoalMet: Boolean
        get() = todayActiveMinutes >= dailyGoalMinutes

    val selectedDaySummary: DaySummary
        get() = weekDays.firstOrNull { it.dateKey == selectedWeekDateKey }
            ?: weekDays.lastOrNull()
            ?: DaySummary(
                dateKey = todayKey,
                activeMinutes = 0,
                waterMl = 0,
                entries = emptyList(),
                isToday = true,
            )

    val isWeekEmpty: Boolean
        get() = weeklyTotalMinutes == 0 && weekDays.all { it.entries.isEmpty() }
}

class CampusFitViewModel(
    private val repository: CampusFitRepository,
    private val dateProvider: DateProvider,
) : ViewModel() {

    private var data: CampusFitData = repository.loadData()
    private var selectedTab: CampusTab = CampusTab.TODAY
    private var currentTodayKey: String = dateProvider.todayKey()
    private var selectedWeekDateKey: String = currentTodayKey

    private val _uiState = MutableStateFlow(buildUiState())
    val uiState: StateFlow<CampusFitUiState> = _uiState.asStateFlow()

    fun selectTab(tab: CampusTab) {
        if (selectedTab == tab) return
        selectedTab = tab
        emitState()
    }

    fun selectWeekDay(dateKey: String) {
        val validKeys = DateUtils.lastSevenDayKeys(currentTodayKey)
        if (dateKey !in validKeys) return
        selectedWeekDateKey = dateKey
        emitState()
    }

    fun millisUntilNextMidnight(): Long = dateProvider.millisUntilNextMidnight()

    /** Refreshes the active local date on resume or at midnight crossover. */
    fun refreshDate() {
        val newToday = dateProvider.todayKey()
        val previousToday = currentTodayKey
        currentTodayKey = newToday
        val validWeekKeys = DateUtils.lastSevenDayKeys(newToday)
        if (selectedWeekDateKey == previousToday || selectedWeekDateKey !in validWeekKeys) {
            selectedWeekDateKey = newToday
        }
        emitState()
    }

    fun logActivity(type: ActivityType, minutes: Int): ActivityEntry? {
        if (minutes !in MIN_VALID_MINUTES..MAX_VALID_MINUTES) return null
        refreshDateIfNeeded()
        val entry = ActivityEntry(
            id = UUID.randomUUID().toString(),
            dateKey = currentTodayKey,
            type = type,
            minutes = minutes,
            timestampMillis = dateProvider.nowMillis(),
        )
        data = data.copy(activities = data.activities + entry)
        repository.saveData(data)
        emitState()
        return entry
    }

    fun deleteActivity(entryId: String): ActivityEntry? {
        val target = data.activities.firstOrNull { it.id == entryId } ?: return null
        data = data.copy(activities = data.activities.filterNot { it.id == entryId })
        repository.saveData(data)
        emitState()
        return target
    }

    fun restoreActivity(entry: ActivityEntry) {
        if (data.activities.any { it.id == entry.id }) return
        data = data.copy(activities = data.activities + entry)
        repository.saveData(data)
        emitState()
    }

    fun addWater() {
        refreshDateIfNeeded()
        val entry = WaterEntry(
            id = UUID.randomUUID().toString(),
            dateKey = currentTodayKey,
            amountMl = WATER_INCREMENT_ML,
            timestampMillis = dateProvider.nowMillis(),
        )
        data = data.copy(waterEntries = data.waterEntries + entry)
        repository.saveData(data)
        emitState()
    }

    fun undoLastWaterToday(): WaterEntry? {
        refreshDateIfNeeded()
        val index = data.waterEntries.indexOfLast { it.dateKey == currentTodayKey }
        if (index == -1) return null
        val removed = data.waterEntries[index]
        val updated = data.waterEntries.toMutableList().apply { removeAt(index) }
        data = data.copy(waterEntries = updated)
        repository.saveData(data)
        emitState()
        return removed
    }

    fun updateDailyGoal(minutes: Int): Boolean {
        if (minutes !in MIN_VALID_MINUTES..MAX_VALID_MINUTES) return false
        data = data.copy(dailyGoalMinutes = minutes)
        repository.saveData(data)
        emitState()
        return true
    }

    fun clearAllData() {
        data = CampusFitData(
            dailyGoalMinutes = DEFAULT_DAILY_GOAL_MINUTES,
            activities = emptyList(),
            waterEntries = emptyList(),
        )
        repository.saveData(data)
        selectedWeekDateKey = currentTodayKey
        emitState()
    }

    private fun refreshDateIfNeeded() {
        val newToday = dateProvider.todayKey()
        if (newToday != currentTodayKey) {
            val previousToday = currentTodayKey
            currentTodayKey = newToday
            val validKeys = DateUtils.lastSevenDayKeys(newToday)
            if (selectedWeekDateKey == previousToday || selectedWeekDateKey !in validKeys) {
                selectedWeekDateKey = newToday
            }
        }
    }

    private fun emitState() {
        _uiState.value = buildUiState()
    }

    private fun buildUiState(): CampusFitUiState {
        val today = currentTodayKey
        val weekKeys = DateUtils.lastSevenDayKeys(today)
        val activitiesByDate = data.activities.groupBy { it.dateKey }
        val waterByDate = data.waterEntries.groupBy { it.dateKey }

        val sortNewestFirst = compareByDescending<ActivityEntry> { it.timestampMillis }
            .thenByDescending { it.id }

        val weekDays = weekKeys.map { key ->
            val dayEntries = activitiesByDate[key].orEmpty().sortedWith(sortNewestFirst)
            val dayWater = waterByDate[key].orEmpty().sumOf { it.amountMl }
            DaySummary(
                dateKey = key,
                activeMinutes = dayEntries.sumOf { it.minutes },
                waterMl = dayWater,
                entries = dayEntries,
                isToday = key == today,
            )
        }

        val todaySummary = weekDays.last()
        val todayWaterEntries = waterByDate[today].orEmpty()
        val goal = data.dailyGoalMinutes

        val resolvedSelectedDay = if (selectedWeekDateKey in weekKeys) {
            selectedWeekDateKey
        } else {
            today
        }

        return CampusFitUiState(
            selectedTab = selectedTab,
            todayKey = today,
            dailyGoalMinutes = goal,
            todayActiveMinutes = todaySummary.activeMinutes,
            todayWaterMl = todaySummary.waterMl,
            todayEntries = todaySummary.entries,
            canUndoWaterToday = todayWaterEntries.isNotEmpty(),
            weekDays = weekDays,
            weeklyTotalMinutes = weekDays.sumOf { it.activeMinutes },
            goalDaysMetCount = weekDays.count { it.activeMinutes >= goal },
            selectedWeekDateKey = resolvedSelectedDay,
        )
    }
}

class CampusFitViewModelFactory(
    private val repository: CampusFitRepository,
    private val dateProvider: DateProvider,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CampusFitViewModel::class.java)) {
            return CampusFitViewModel(repository, dateProvider) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
