package com.example.physioplus.unittest

import com.example.physioplus.util.ValidationUtils
import org.junit.Assert.*
import org.junit.Test

class VerifyHospitalEmploymentRestrictionTest {

    @Test
    fun testVerifyHospitalEmploymentRestriction() {
        val error = ValidationUtils.validateRegistrationInput("Dr. Test", "therapist@example.com", "Password123", true, "INVALID-CODE")
        assertEquals("Not employed by the hospital", error)
    }
}
