package com.example.physioplus

import com.example.physioplus.util.ValidationUtils
import org.junit.Assert.*
import org.junit.Test

class AuthenticationTestCase {

    @Test
    fun VerifyBlankFieldsValidationInRegistration() {
        val error = ValidationUtils.validateRegistrationInput("", "email@example.com", "Password123", false, null)
        assertEquals("Please complete all required fields.", error)
    }

    @Test
    fun VerifyTherapistEmployeeCodeValidationInRegistration() {
        val error = ValidationUtils.validateRegistrationInput("Dr. Test", "therapist@example.com", "Password123", true, null)
        assertEquals("Please enter your hospital employee code.", error)
    }

    @Test
    fun VerifyHospitalEmploymentRestriction() {
        val error = ValidationUtils.validateRegistrationInput("Dr. Test", "therapist@example.com", "Password123", true, "INVALID-CODE")
        assertEquals("Not employed by the hospital", error)
    }

    @Test
    fun VerifyPasswordMinimumLengthConstraint() {
        val shortError = ValidationUtils.validateRegistrationInput("Patient Test", "patient@example.com", "Short1", false, null)
        assertEquals("Password must be at least 8 characters long.", shortError)

        val validError = ValidationUtils.validateRegistrationInput("Patient Test", "patient@example.com", "Password123", false, null)
        assertNull("Valid password should pass validation without error", validError)
    }

    @Test
    fun VerifyPasswordDigitRequirement() {
        val noDigitError = ValidationUtils.validateRegistrationInput("Patient Test", "patient@example.com", "PasswordOnly", false, null)
        assertEquals("Password must contain at least one number.", noDigitError)
    }

    @Test
    fun VerifyHospitalEmployeeCodeMatching() {
        val validCodeError = ValidationUtils.validateRegistrationInput("Dr. Test", "therapist@example.com", "Password123", true, "HOSP-PT-2026")
        assertNull("Valid employee code should pass validation without error", validCodeError)
    }

    @Test
    fun VerifyPasswordResetEmptyEmailValidation() {
        val error = ValidationUtils.validatePasswordResetInput("")
        assertEquals("Please enter your email address.", error)
    }
}
