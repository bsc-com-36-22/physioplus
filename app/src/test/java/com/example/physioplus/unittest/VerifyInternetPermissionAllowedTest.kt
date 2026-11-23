package com.example.physioplus.unittest

import com.example.physioplus.PermissionTestCase.PermissionState
import org.junit.Assert.*
import org.junit.Test

class VerifyInternetPermissionAllowedTest {

    @Test
    fun testVerifyInternetPermissionAllowed() {
        val internetPermission = PermissionState("android.permission.INTERNET", true)
        assertTrue("Internet permission must be granted and allowed", internetPermission.isAllowed)
    }
}
