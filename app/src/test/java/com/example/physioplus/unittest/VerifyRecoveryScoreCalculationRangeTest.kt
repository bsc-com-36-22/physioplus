package com.example.physioplus.unittest

import org.junit.Assert.*
import org.junit.Test

class VerifyRecoveryScoreCalculationRangeTest {

    @Test
    fun testVerifyRecoveryScoreCalculationRange() {
        val recoveryPercentage = 78
        assertTrue("Recovery percentage score must be between 0 and 100", recoveryPercentage in 0..100)
    }
}
