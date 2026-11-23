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
class AuthenticationUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        UserRepository.signOut()
    }

    @Test
    fun testRegistrationValidationAndSubmission() {
        try {
            composeTestRule.onNodeWithText("Sign Out").performClick()
        } catch (_: Throwable) {}
        try {
            composeTestRule.onNode(hasText("Sign In") and hasClickAction()).performClick()
        } catch (_: Throwable) {}

        composeTestRule.onNodeWithText("Create New Account").performClick()
        composeTestRule.onNode(hasText("Full Name")).performTextInput("Jane Doe")
        composeTestRule.onNode(hasText("Email Address")).performTextInput("jane_${System.currentTimeMillis()}@example.com")
        composeTestRule.onNode(hasText("Password")).performTextInput("Password123")
        composeTestRule.onNode(hasText("Sign Up") and hasClickAction()).performClick()
    }

    @Test
    fun testPasswordResetDialogInteractions() {
        try {
            composeTestRule.onNodeWithText("Sign Out").performClick()
        } catch (_: Throwable) {}
        try {
            composeTestRule.onNode(hasText("Sign In") and hasClickAction()).performClick()
        } catch (_: Throwable) {}

        composeTestRule.onNodeWithText("Forgot password?").performClick()
        composeTestRule.onNodeWithText("Reset password").assertExists()
        composeTestRule.onNodeWithText("Close").performClick()
    }
}
