package com.example.physioplus.unittest

import com.example.physioplus.util.ValidationUtils
import org.junit.Assert.*
import org.junit.Test

class VerifyPasswordMinimumLengthConstraintTest {

    @Test
    fun testVerifyPasswordMinimumLengthConstraint() {
        val shortError = ValidationUtils.validateRegistrationInput("Patient Test", "patient@example.com", "Short1", false, null)
        assertEquals("Password must be at least 8 characters long.", shortError)

        val validError = ValidationUtils.validateRegistrationInput("Patient Test", "patient@example.com", "Password123", false, null)
        assertNull("Valid password should pass validation without error", validError)
    }
}
