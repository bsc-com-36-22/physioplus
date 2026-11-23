package com.example.physioplus

import org.junit.Assert.*
import org.junit.Test

data class AdminUserModel(val id: Int, val name: String, val email: String, var isActive: Boolean)
data class AdminExerciseModel(val id: Int, val name: String, val description: String)

class AdminTestCase {

    @Test
    fun VerifyAdminUserAccountDeactivationAndActivation() {
        val user = AdminUserModel(1, "Chikondi Banda", "chikondi.banda@example.com", true)
        assertTrue("User should start with an active account status", user.isActive)

        // Deactivate account
        user.isActive = false
        assertFalse("Account status should change to inactive after deactivation", user.isActive)

        // Activate account
        user.isActive = true
        assertTrue("Account status should return to active after activation", user.isActive)
    }

    @Test
    fun VerifyAdminUserAccountRemoval() {
        val users = mutableListOf(
            AdminUserModel(1, "User One", "user1@example.com", true),
            AdminUserModel(2, "User Two", "user2@example.com", true)
        )

        users.removeIf { it.id == 1 }

        assertEquals("Users list should contain 1 user after removal", 1, users.size)
        assertEquals("Remaining user should be User Two", "User Two", users[0].name)
    }

    @Test
    fun VerifyAdminExerciseLibraryAddition() {
        val exercises = mutableListOf(
            AdminExerciseModel(1, "Quadriceps Sets", "Tighten thigh muscle.")
        )

        val newExercise = AdminExerciseModel(2, "Heel Slides", "Slide heel towards buttocks.")
        exercises.add(newExercise)

        assertEquals("Exercise library should now contain 2 exercises", 2, exercises.size)
        assertEquals("New exercise name should be Heel Slides", "Heel Slides", exercises.last().name)
    }

    @Test
    fun VerifyAdminExerciseNameRequiredValidation() {
        val exerciseName = "   "
        val isNameValid = exerciseName.isNotBlank()

        assertFalse("Adding an exercise with a blank name must fail validation", isNameValid)
    }
}
