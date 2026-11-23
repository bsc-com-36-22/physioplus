package com.example.physioplus.unittest

import com.example.physioplus.util.ValidationUtils
import org.junit.Assert.*
import org.junit.Test

class VerifyPasswordResetEmptyEmailValidationTest {

    @Test
    fun testVerifyPasswordResetEmptyEmailValidation() {
        val error = ValidationUtils.validatePasswordResetInput("")
        assertEquals("Please enter your email address.", error)
    }
}
