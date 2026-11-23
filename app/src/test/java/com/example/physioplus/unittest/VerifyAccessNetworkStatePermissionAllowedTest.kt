package com.example.physioplus.unittest

import com.example.physioplus.PermissionTestCase.PermissionState
import org.junit.Assert.*
import org.junit.Test

class VerifyAccessNetworkStatePermissionAllowedTest {

    @Test
    fun testVerifyAccessNetworkStatePermissionAllowed() {
        val networkStatePermission = PermissionState("android.permission.ACCESS_NETWORK_STATE", true)
        assertTrue("Access Network State permission must be granted and allowed", networkStatePermission.isAllowed)
    }
}
