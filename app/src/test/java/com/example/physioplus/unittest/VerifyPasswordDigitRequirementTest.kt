package com.example.physioplus.unittest

import com.example.physioplus.util.ValidationUtils
import org.junit.Assert.*
import org.junit.Test

class VerifyPasswordDigitRequirementTest {

    @Test
    fun testVerifyPasswordDigitRequirement() {
        val noDigitError = ValidationUtils.validateRegistrationInput("Patient Test", "patient@example.com", "PasswordOnly", false, null)
        assertEquals("Password must contain at least one number.", noDigitError)
    }
}
