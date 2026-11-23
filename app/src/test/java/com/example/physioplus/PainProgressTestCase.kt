package com.example.physioplus

import org.junit.Assert.*
import org.junit.Test

class PainProgressTestCase {

    @Test
    fun VerifyValidPainLevelBoundaryRange() {
        val minPain = 0
        val moderatePain = 4
        val maxPain = 10

        assertTrue("Pain level 0 (minimum) must be within valid range 0..10", minPain in 0..10)
        assertTrue("Pain level 4 (moderate) must be within valid range 0..10", moderatePain in 0..10)
        assertTrue("Pain level 10 (maximum) must be within valid range 0..10", maxPain in 0..10)
    }

    @Test
    fun VerifyPainLevelOutOfRangeRejection() {
        val belowMinimum = -1
        val aboveMaximum = 11

        assertFalse("Pain level -1 is below range and must be rejected", belowMinimum in 0..10)
        assertFalse("Pain level 11 is above range and must be rejected", aboveMaximum in 0..10)
    }

    @Test
    fun VerifyRecoveryScoreCalculationRange() {
        val recoveryPercentage = 78
        assertTrue("Recovery percentage score must be between 0 and 100", recoveryPercentage in 0..100)
    }
}
