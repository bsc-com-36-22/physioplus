package com.example.physioplus.unittest

import com.example.physioplus.util.ValidationUtils
import org.junit.Assert.*
import org.junit.Test

class VerifyHospitalEmployeeCodeMatchingTest {

    @Test
    fun testVerifyHospitalEmployeeCodeMatching() {
        val validCodeError = ValidationUtils.validateRegistrationInput("Dr. Test", "therapist@example.com", "Password123", true, "HOSP-PT-2026")
        assertNull("Valid employee code should pass validation without error", validCodeError)
    }
}
