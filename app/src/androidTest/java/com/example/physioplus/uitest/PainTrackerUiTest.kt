package com.example.physioplus.uitest

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.physioplus.MainActivity
import com.example.physioplus.data.UserRepository
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PainTrackerUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        UserRepository.signOut()
    }

    @Test
    fun testDailyPainCheckInFlow() {
        composeTestRule.onNodeWithText("Sign in to your account").assertExists()
        composeTestRule.onNodeWithText("Create New Account").performClick()

        composeTestRule.onNode(hasText("Full Name")).performTextInput("Alex Johnson")
        composeTestRule.onNode(hasText("Email Address")).performTextInput("pain_${System.currentTimeMillis()}@physioplus.com")
        composeTestRule.onNode(hasText("Password")).performTextInput("Password123")
        composeTestRule.onNode(hasText("Sign Up") and hasClickAction()).performClick()

        composeTestRule.onNodeWithText("Daily Pain Level Check-in").assertExists()
        composeTestRule.onNodeWithText("Submit Check-in").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Logged").assertExists()
    }
}
