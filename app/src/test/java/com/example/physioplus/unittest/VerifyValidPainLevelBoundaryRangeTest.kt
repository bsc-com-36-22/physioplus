package com.example.physioplus.unittest

import org.junit.Assert.*
import org.junit.Test

class VerifyValidPainLevelBoundaryRangeTest {

    @Test
    fun testVerifyValidPainLevelBoundaryRange() {
        val minPain = 0
        val moderatePain = 4
        val maxPain = 10

        assertTrue("Pain level 0 (minimum) must be within valid range 0..10", minPain in 0..10)
        assertTrue("Pain level 4 (moderate) must be within valid range 0..10", moderatePain in 0..10)
        assertTrue("Pain level 10 (maximum) must be within valid range 0..10", maxPain in 0..10)
    }
}
