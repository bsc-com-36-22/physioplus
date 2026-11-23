package com.example.physioplus.unittest

import com.example.physioplus.util.ValidationUtils
import org.junit.Assert.*
import org.junit.Test

class VerifyBlankFieldsValidationInRegistrationTest {

    @Test
    fun testVerifyBlankFieldsValidationInRegistration() {
        val error = ValidationUtils.validateRegistrationInput("", "email@example.com", "Password123", false, null)
        assertEquals("Please complete all required fields.", error)
    }
}
