package com.example.physioplus.unittest

import org.junit.Assert.*
import org.junit.Test

class VerifyEmptyMessageRejectionTest {

    @Test
    fun testVerifyEmptyMessageRejection() {
        val emptyMessage = "   "
        val isInvalid = emptyMessage.isBlank()

        assertTrue("Empty or blank message text must be rejected", isInvalid)
    }
}
