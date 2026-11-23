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
class SignInErrorHandlingUiTest {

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
    fun testBlankEmailDisplaysErrorMessage() {
        composeTestRule.onNodeWithText("Sign in to your account").assertExists()
        composeTestRule.onNode(hasText("Sign In") and hasClickAction()).performClick()
        composeTestRule.onNodeWithText("Please enter your email address.").assertExists()
    }

    @Test
    fun testBlankPasswordDisplaysErrorMessage() {
        composeTestRule.onNodeWithText("Sign in to your account").assertExists()
        composeTestRule.onNode(hasText("Email Address")).performTextInput("test@example.com")
        composeTestRule.onNode(hasText("Sign In") and hasClickAction()).performClick()
        composeTestRule.onNodeWithText("Please enter your password.").assertExists()
    }
}
