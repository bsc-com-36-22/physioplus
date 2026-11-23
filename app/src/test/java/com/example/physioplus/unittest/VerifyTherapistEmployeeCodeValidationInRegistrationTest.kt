package com.example.physioplus.unittest

import com.example.physioplus.util.ValidationUtils
import org.junit.Assert.*
import org.junit.Test

class VerifyTherapistEmployeeCodeValidationInRegistrationTest {

    @Test
    fun testVerifyTherapistEmployeeCodeValidationInRegistration() {
        val error = ValidationUtils.validateRegistrationInput("Dr. Test", "therapist@example.com", "Password123", true, null)
        assertEquals("Please enter your hospital employee code.", error)
    }
}
