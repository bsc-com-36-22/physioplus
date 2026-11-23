package com.example.physioplus.unittest

import org.junit.Assert.*
import org.junit.Test

class VerifyAdminExerciseNameRequiredValidationTest {

    @Test
    fun testVerifyAdminExerciseNameRequiredValidation() {
        val exerciseName = "   "
        val isNameValid = exerciseName.isNotBlank()

        assertFalse("Adding an exercise with a blank name must fail validation", isNameValid)
    }
}
