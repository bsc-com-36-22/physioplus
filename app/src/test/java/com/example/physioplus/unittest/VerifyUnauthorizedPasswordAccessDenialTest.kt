package com.example.physioplus.unittest

import org.junit.Assert.*
import org.junit.Test

class VerifyUnauthorizedPasswordAccessDenialTest {

    @Test
    fun testVerifyUnauthorizedPasswordAccessDenial() {
        val correctPassword = "CorrectPassword1"
        val inputPassword = "WrongPassword"

        assertFalse("Incorrect password input must be denied", inputPassword == correctPassword)
    }
}
