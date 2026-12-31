package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ActivityType
import com.example.data.DEFAULT_DAILY_GOAL_MINUTES
import com.example.data.DateProvider
import com.example.data.MinutesValidation
import com.example.data.SharedPreferencesCampusFitRepository
import com.example.data.validateWholeMinutes
import com.example.ui.CampusFitViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakeDateProvider(
    var currentDate: String = "2026-12-31",
    var currentTimeMillis: Long = 1_000_000L,
) : DateProvider {
    override fun todayKey(): String = currentDate
    override fun nowMillis(): Long {
        currentTimeMillis += 1_000L
        return currentTimeMillis
    }
    override fun millisUntilNextMidnight(): Long = 60_000L
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CampusFitLogicTest {

    private lateinit var context: Context
    private lateinit var repository: SharedPreferencesCampusFitRepository
    private lateinit var fakeDate: FakeDateProvider
    private lateinit var viewModel: CampusFitViewModel

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        val prefsName = "campus_fit_test_prefs"
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()
        repository = SharedPreferencesCampusFitRepository(context, prefsName)
        fakeDate = FakeDateProvider(currentDate = "2026-12-31")
        viewModel = CampusFitViewModel(repository, fakeDate)
    }

    @Test
    fun `starts empty with 30 minute demo goal`() {
        val state = viewModel.uiState.value
        assertEquals(DEFAULT_DAILY_GOAL_MINUTES, state.dailyGoalMinutes)
        assertEquals(0, state.todayActiveMinutes)
        assertEquals(0, state.todayWaterMl)
        assertTrue(state.todayEntries.isEmpty())
        assertFalse(state.canUndoWaterToday)
        assertEquals(7, state.weekDays.size)
        assertEquals(0, state.weeklyTotalMinutes)
        assertTrue(state.isWeekEmpty)
    }

    @Test
    fun `12 min walking plus 18 min badminton reaches 30 and deleting walk leaves 18`() {
        val walk = viewModel.logActivity(ActivityType.WALKING, 12)
        val badminton = viewModel.logActivity(ActivityType.BADMINTON, 18)
        assertNotNull(walk)
        assertNotNull(badminton)

        val reached = viewModel.uiState.value
        assertEquals(30, reached.todayActiveMinutes)
        assertEquals(1f, reached.ringProgress, 0.0001f)
        assertTrue(reached.isGoalMet)
        assertEquals(2, reached.todayEntries.size)

        val deleted = viewModel.deleteActivity(walk!!.id)
        assertNotNull(deleted)

        val afterDelete = viewModel.uiState.value
        assertEquals(18, afterDelete.todayActiveMinutes)
        assertEquals(0.6f, afterDelete.ringProgress, 0.0001f)
        assertFalse(afterDelete.isGoalMet)
        assertEquals(1, afterDelete.todayEntries.size)

        viewModel.restoreActivity(deleted!!)
        assertEquals(30, viewModel.uiState.value.todayActiveMinutes)
    }

    @Test
    fun `two water taps then undo leaves 250 mL`() {
        viewModel.addWater()
        viewModel.addWater()
        assertEquals(500, viewModel.uiState.value.todayWaterMl)
        assertTrue(viewModel.uiState.value.canUndoWaterToday)

        val undone = viewModel.undoLastWaterToday()
        assertNotNull(undone)
        assertEquals(250, viewModel.uiState.value.todayWaterMl)
        assertTrue(viewModel.uiState.value.canUndoWaterToday)

        viewModel.undoLastWaterToday()
        assertEquals(0, viewModel.uiState.value.todayWaterMl)
        assertFalse(viewModel.uiState.value.canUndoWaterToday)
    }

    @Test
    fun `over goal keeps actual total while capping ring progress at 100 percent`() {
        viewModel.logActivity(ActivityType.GYM, 45)
        val state = viewModel.uiState.value
        assertEquals(45, state.todayActiveMinutes)
        assertEquals(1f, state.ringProgress, 0.0001f)
        assertEquals(150, state.ringPercent)
        assertTrue(state.isGoalMet)
    }

    @Test
    fun `validates whole minutes strictly from 1 to 1440`() {
        assertEquals(MinutesValidation.Empty, validateWholeMinutes(""))
        assertEquals(MinutesValidation.Empty, validateWholeMinutes("   "))
        assertEquals(MinutesValidation.NotWholeNumber, validateWholeMinutes("12.5"))
        assertEquals(MinutesValidation.NotWholeNumber, validateWholeMinutes("-5"))
        assertEquals(MinutesValidation.NotWholeNumber, validateWholeMinutes("abc"))
        assertEquals(MinutesValidation.OutOfRange, validateWholeMinutes("0"))
        assertEquals(MinutesValidation.OutOfRange, validateWholeMinutes("1441"))
        assertEquals(MinutesValidation.Valid(1), validateWholeMinutes("1"))
        assertEquals(MinutesValidation.Valid(1440), validateWholeMinutes("1440"))
        assertEquals(MinutesValidation.Valid(18), validateWholeMinutes(" 18 "))
    }

    @Test
    fun `persists entries and goal across fresh repository and viewModel instances`() {
        viewModel.updateDailyGoal(45)
        viewModel.logActivity(ActivityType.CYCLING, 25)
        viewModel.addWater()

        val relaunchedViewModel = CampusFitViewModel(repository, fakeDate)
        val state = relaunchedViewModel.uiState.value
        assertEquals(45, state.dailyGoalMinutes)
        assertEquals(25, state.todayActiveMinutes)
        assertEquals(250, state.todayWaterMl)
        assertEquals(1, state.todayEntries.size)
        assertEquals(ActivityType.CYCLING, state.todayEntries.first().type)
    }

    @Test
    fun `midnight rollover refreshes today and keeps previous day in week tab`() {
        viewModel.logActivity(ActivityType.WALKING, 12)
        viewModel.addWater()

        // Roll forward to next local calendar day
        fakeDate.currentDate = "2027-01-01"
        viewModel.refreshDate()

        val state = viewModel.uiState.value
        assertEquals("2027-01-01", state.todayKey)
        assertEquals(0, state.todayActiveMinutes)
        assertEquals(0, state.todayWaterMl)
        assertEquals(12, state.weeklyTotalMinutes)
        assertEquals(7, state.weekDays.size)
        assertEquals("2027-01-01", state.weekDays.last().dateKey)

        viewModel.selectWeekDay("2026-12-31")
        val selected = viewModel.uiState.value.selectedDaySummary
        assertEquals("2026-12-31", selected.dateKey)
        assertEquals(12, selected.activeMinutes)
        assertEquals(250, selected.waterMl)
        assertEquals(1, selected.entries.size)
    }

    @Test
    fun `clearAllData empties all entries and resets goal to 30`() {
        viewModel.updateDailyGoal(60)
        viewModel.logActivity(ActivityType.GYM, 40)
        viewModel.addWater()
        viewModel.clearAllData()

        val state = viewModel.uiState.value
        assertEquals(DEFAULT_DAILY_GOAL_MINUTES, state.dailyGoalMinutes)
        assertEquals(0, state.todayActiveMinutes)
        assertEquals(0, state.todayWaterMl)
        assertTrue(state.todayEntries.isEmpty())
        assertTrue(state.isWeekEmpty)
    }
}
