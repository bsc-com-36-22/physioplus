package com.example.physioplus.unittest

import org.junit.Assert.*
import org.junit.Test

class VerifyNonEmptyMessageValidationTest {

    @Test
    fun testVerifyNonEmptyMessageValidation() {
        val messageText = "Hi Dr. Jenkins, my knee stiffness has improved."
        val isValid = messageText.isNotBlank()

        assertTrue("Non-empty message text must be valid for sending", isValid)
    }
}
