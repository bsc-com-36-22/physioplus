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
class RegistrationErrorHandlingUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        UserRepository.signOut()
        try {
            composeTestRule.onNodeWithText("Sign Out").performClick()
        } catch (e: Throwable) {}
    }

    @Test
    fun testShortPasswordDisplaysErrorMessage() {
        composeTestRule.onNodeWithText("Create New Account").performClick()
        composeTestRule.onNode(hasText("Full Name")).performTextInput("Test User")
        composeTestRule.onNode(hasText("Email Address")).performTextInput("short@example.com")
        composeTestRule.onNode(hasText("Password")).performTextInput("Short1")
        composeTestRule.onNode(hasText("Sign Up") and hasClickAction()).performClick()
        composeTestRule.onNodeWithText("Password must be at least 8 characters long.").assertExists()
    }

    @Test
    fun testMissingEmployeeCodeDisplaysErrorMessage() {
        composeTestRule.onNodeWithText("Create New Account").performClick()
        composeTestRule.onNode(hasText("Select Role")).performClick()
        composeTestRule.onNodeWithText("Physiotherapist").performClick()
        composeTestRule.onNode(hasText("Full Name")).performTextInput("Dr. Physio")
        composeTestRule.onNode(hasText("Email Address")).performTextInput("physio@example.com")
        composeTestRule.onNode(hasText("Password")).performTextInput("Password123")
        composeTestRule.onNode(hasText("Sign Up") and hasClickAction()).performClick()
        composeTestRule.onNodeWithText("Please enter your hospital employee code.").assertExists()
    }
}
