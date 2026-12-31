package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.DateProvider
import com.example.data.SharedPreferencesCampusFitRepository
import com.example.ui.CampusFitApp
import com.example.ui.CampusFitViewModel
import com.example.ui.theme.CampusFitTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class UiFakeDateProvider(
    private val date: String = "2026-12-31",
) : DateProvider {
    private var tick = 10_000L
    override fun todayKey(): String = date
    override fun nowMillis(): Long {
        tick += 500L
        return tick
    }
    override fun millisUntilNextMidnight(): Long = 60_000L
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class CampusFitUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var viewModel: CampusFitViewModel

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = "campus_fit_ui_test_prefs"
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()
        val repository = SharedPreferencesCampusFitRepository(context, prefsName)
        viewModel = CampusFitViewModel(repository, UiFakeDateProvider("2026-12-31"))

        composeTestRule.setContent {
            CampusFitTheme {
                CampusFitApp(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `log 12 walking plus 18 badminton reaches 30 and deleting walk leaves 18`() {
        // Log 12 min walking
        composeTestRule.onNodeWithTag("log_activity_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("activity_chip_walking").performClick()
        composeTestRule.onNodeWithTag("minutes_input").performTextInput("12")
        composeTestRule.onNodeWithTag("save_activity_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("today_active_minutes_value", useUnmergedTree = true)
            .assertTextEquals("12")

        // Log 18 min badminton
        composeTestRule.onNodeWithTag("log_activity_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("activity_chip_badminton").performClick()
        composeTestRule.onNodeWithTag("minutes_input").performTextInput("18")
        composeTestRule.onNodeWithTag("save_activity_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("today_active_minutes_value", useUnmergedTree = true)
            .assertTextEquals("30")
        composeTestRule.onNodeWithText("Goal reached").assertIsDisplayed()

        // Scroll to walking entry and delete it -> leaves 18
        composeTestRule.onNodeWithTag("today_screen_list")
            .performScrollToNode(hasTestTag("entry_row_walking_12"))
        composeTestRule.onNodeWithTag("delete_entry_walking_12").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("today_screen_list")
            .performScrollToNode(hasTestTag("today_date_text"))
        composeTestRule.onNodeWithTag("today_active_minutes_value", useUnmergedTree = true)
            .assertTextEquals("18")

        // Tap Undo on the delete snackbar -> restores 30
        composeTestRule.onNode(hasText("Undo") and hasTestTag("undo_water_button").not())
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("today_active_minutes_value", useUnmergedTree = true)
            .assertTextEquals("30")
    }

    @Test
    fun `two water taps then undo leaves 250 mL`() {
        composeTestRule.onNodeWithTag("today_water_value").assertTextEquals("0 mL")

        composeTestRule.onNodeWithTag("add_water_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("add_water_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("today_water_value").assertTextEquals("500 mL")

        composeTestRule.onNodeWithTag("undo_water_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("today_water_value").assertTextEquals("250 mL")
    }

    @Test
    fun `invalid minutes rejected inline in log sheet`() {
        composeTestRule.onNodeWithTag("log_activity_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("minutes_input").performTextInput("0")
        composeTestRule.onNodeWithTag("save_activity_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Enter a value from 1 to 1440 minutes.").assertIsDisplayed()

        composeTestRule.onNodeWithTag("minutes_input").performTextClearance()
        composeTestRule.onNodeWithTag("minutes_input").performTextInput("12.5")
        composeTestRule.onNodeWithTag("save_activity_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Enter a whole number only (no decimals or symbols).")
            .assertIsDisplayed()
    }

    @Test
    fun `week tab shows empty note then reflects logged activity and water on tapped day`() {
        composeTestRule.onNodeWithTag("nav_week").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("week_total_minutes_value").assertTextEquals("0")
        composeTestRule.onNodeWithTag("week_empty_note").assertIsDisplayed()

        // Go back to Today, log water + activity, return to Week
        composeTestRule.onNodeWithTag("nav_today").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("add_water_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("log_activity_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("minutes_input").performTextInput("20")
        composeTestRule.onNodeWithTag("save_activity_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_week").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("week_total_minutes_value").assertTextEquals("20")
        composeTestRule.onNodeWithTag("week_day_bar_2026-12-31").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("selected_day_minutes_text").assertTextEquals("20 min active")
        composeTestRule.onNodeWithTag("selected_day_water_text").assertTextEquals("250 mL water")
    }
}
