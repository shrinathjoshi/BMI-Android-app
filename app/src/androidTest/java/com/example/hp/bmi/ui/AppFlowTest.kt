package com.example.hp.bmi.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.hp.bmi.MainActivity
import com.example.hp.bmi.data.BmiDatabase
import com.example.hp.bmi.data.BmiRepository
import com.example.hp.bmi.data.ProfileRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppFlowTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null

    @Before
    fun clearData() {
        clearPreferences()
        val helper = BmiDatabase(context)
        helper.writableDatabase.execSQL("DELETE FROM ${BmiDatabase.TABLE_NAME}")
        helper.close()
    }

    @After
    fun tearDown() {
        scenario?.close()
        scenario = null
        clearData()
    }

    @Test
    fun registration_calculation_save_and_history_work_end_to_end() {
        launchApp()

        composeRule.onNodeWithTag("register_button").performScrollTo().performClick()
        composeRule.onNodeWithText("Name cannot be empty").assertIsDisplayed()
        composeRule.onNodeWithText("Enter an age between 1 and 120").assertIsDisplayed()
        composeRule.onNodeWithText("Enter a 10-digit phone number").assertIsDisplayed()
        composeRule.onNodeWithText("Choose an option").assertIsDisplayed()
        assertFalse(preferences().getBoolean(ProfileRepository.KEY_REGISTERED, false))

        composeRule.onNodeWithTag("name_field").performScrollTo().performTextInput("Alex")
        composeRule.onNodeWithTag("age_field").performScrollTo().performTextInput("32")
        composeRule.onNodeWithTag("phone_field").performScrollTo().performTextInput("9876543210")
        composeRule.onNodeWithTag("gender_male").performScrollTo().performClick()
        composeRule.onNodeWithTag("register_button").performScrollTo().performClick()

        waitForText("Welcome, Alex")
        val savedPreferences = preferences()
        assertTrue(savedPreferences.getBoolean(ProfileRepository.KEY_REGISTERED, false))
        assertEquals("Alex", savedPreferences.getString(ProfileRepository.KEY_NAME, null))
        assertEquals(32, savedPreferences.getInt(ProfileRepository.KEY_AGE, 0))
        assertEquals("9876543210", savedPreferences.getString(ProfileRepository.KEY_PHONE, null))
        assertEquals("Male", savedPreferences.getString(ProfileRepository.KEY_GENDER, null))

        composeRule.onNodeWithTag("feet_dropdown").performClick()
        composeRule.onNodeWithText("5").performClick()
        composeRule.onNodeWithTag("inches_dropdown").performClick()
        composeRule.onNodeWithText("9").performClick()
        composeRule.onNodeWithTag("weight_field").performScrollTo().performTextInput("70.5")
        composeRule.onNodeWithTag("calculate_button").performScrollTo().performClick()

        waitForText("Your result")
        composeRule.onNodeWithTag("result_bmi").assertTextContains("22.95")
        composeRule.onNodeWithText("Normal").assertIsDisplayed()

        composeRule.onNodeWithTag("save_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Saved").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("save_button").assertIsNotEnabled()

        runBlocking {
            val entries = BmiRepository(BmiDatabase(context)).getAll().getOrThrow()
            assertEquals(1, entries.size)
            assertEquals(22.95, entries[0].bmi, 0.01)
        }

        composeRule.onNodeWithTag("result_back_button").performScrollTo().performClick()
        waitForText("Welcome, Alex")
        composeRule.onNodeWithTag("history_button").performScrollTo().performClick()
        waitForText("1 saved result")
        composeRule.onNodeWithText("22.95").assertIsDisplayed()
        composeRule.onNodeWithText("Normal").assertIsDisplayed()
    }

    @Test
    fun existing_user_skips_registration_and_can_open_empty_history_and_about() {
        preferences().edit()
            .putString("name", "Existing User")
            .putInt("age", 40)
            .putString("gender", "Female")
            .putString("phone", "9876543210")
            .putBoolean("ne", true)
            .commit()

        launchApp()
        waitForText("Welcome, Existing User")
        assertTrue(
            composeRule.onAllNodesWithText("Set up your profile").fetchSemanticsNodes().isEmpty(),
        )

        composeRule.onNodeWithTag("more_options_button").performClick()
        composeRule.onNodeWithTag("about_item").performClick()
        composeRule.onNodeWithText("About BMI Calculator").assertIsDisplayed()
        composeRule.onNodeWithTag("about_close").performClick()

        composeRule.onNodeWithTag("history_button").performScrollTo().performClick()
        waitForText("No saved results")
        composeRule.onNodeWithTag("history_empty_action").performClick()
        waitForText("Welcome, Existing User")
    }

    @Test
    fun invalid_age_keeps_the_user_on_registration_without_persisting() {
        launchApp()

        composeRule.onNodeWithTag("name_field").performScrollTo().performTextInput("Sam")
        composeRule.onNodeWithTag("age_field").performScrollTo().performTextInput("0")
        composeRule.onNodeWithTag("phone_field").performScrollTo().performTextInput("9876543210")
        composeRule.onNodeWithTag("gender_female").performScrollTo().performClick()
        composeRule.onNodeWithTag("register_button").performScrollTo().performClick()

        composeRule.onNodeWithText("Enter an age between 1 and 120").assertIsDisplayed()
        composeRule.onNodeWithText("Set up your profile").assertIsDisplayed()
        assertFalse(preferences().getBoolean(ProfileRepository.KEY_REGISTERED, false))
    }

    private fun launchApp() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
        composeRule.waitForIdle()
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun preferences() = context.getSharedPreferences(
        ProfileRepository.PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    private fun clearPreferences() {
        preferences().edit().clear().commit()
    }
}
