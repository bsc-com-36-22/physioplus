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
class NavigationAndDashboardUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        UserRepository.signOut()
    }

    @Test
    fun testSignInAndDashboardNavigation() {
        composeTestRule.onNodeWithText("Sign in to your account").assertExists()
        composeTestRule.onNodeWithText("Create New Account").performClick()

        composeTestRule.onNode(hasText("Full Name")).performTextInput("Alex Johnson")
        composeTestRule.onNode(hasText("Email Address")).performTextInput("nav_${System.currentTimeMillis()}@physioplus.com")
        composeTestRule.onNode(hasText("Password")).performTextInput("Password123")
        composeTestRule.onNode(hasText("Sign Up") and hasClickAction()).performClick()

        composeTestRule.onNodeWithText("Welcome back, Alex!").assertExists()

        composeTestRule.onNode(hasText("Exercises") and hasClickAction()).performClick()
        composeTestRule.onNode(hasText("Appointments") and hasClickAction()).performClick()
        composeTestRule.onNode(hasText("Progress") and hasClickAction()).performClick()
        composeTestRule.onNode(hasText("Plan") and hasClickAction()).performClick()
        composeTestRule.onNode(hasText("Chat") and hasClickAction()).performClick()
    }
}
