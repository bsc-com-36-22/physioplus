package com.example.physioplus

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.physioplus.data.UserRepository
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PhysioUiFunctionalTests {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        UserRepository.signOut()
    }

    @Test
    fun testSignInAndRegisterScreenNavigation() {
        composeTestRule.onNodeWithText("Sign in to your account").assertExists()
        composeTestRule.onNodeWithText("Create New Account").performClick()
        composeTestRule.onNode(hasText("Sign Up") and hasClickAction()).assertExists()
        composeTestRule.onNode(hasText("Sign In") and hasClickAction()).performClick()
        composeTestRule.onNodeWithText("Sign in to your account").assertExists()
    }

    @Test
    fun testPatientDashboardAndNavigation() {
        composeTestRule.onNodeWithText("Sign in to your account").assertExists()
        composeTestRule.onNodeWithText("Create New Account").performClick()

        composeTestRule.onNode(hasText("Full Name")).performTextInput("Alex Johnson")
        composeTestRule.onNode(hasText("Email Address")).performTextInput("alex_${System.currentTimeMillis()}@physioplus.com")
        composeTestRule.onNode(hasText("Password")).performTextInput("Password123")
        composeTestRule.onNode(hasText("Sign Up") and hasClickAction()).performClick()

        composeTestRule.onNodeWithText("Welcome back, Alex!").assertExists()

        composeTestRule.onNode(hasText("Exercises") and hasClickAction()).performClick()
        composeTestRule.onNodeWithText("My Exercises").assertExists()

        composeTestRule.onNode(hasText("Appointments") and hasClickAction()).performClick()
        composeTestRule.onNodeWithText("My Appointments").assertExists()

        composeTestRule.onNode(hasText("Progress") and hasClickAction()).performClick()
    }
}
