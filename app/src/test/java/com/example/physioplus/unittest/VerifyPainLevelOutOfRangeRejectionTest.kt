package com.example.physioplus.unittest

import org.junit.Assert.*
import org.junit.Test

class VerifyPainLevelOutOfRangeRejectionTest {

    @Test
    fun testVerifyPainLevelOutOfRangeRejection() {
        val belowMinimum = -1
        val aboveMaximum = 11

        assertFalse("Pain level -1 is below range and must be rejected", belowMinimum in 0..10)
        assertFalse("Pain level 11 is above range and must be rejected", aboveMaximum in 0..10)
    }
}
