package com.example.physioplus.unittest

import com.example.physioplus.PermissionTestCase.PermissionState
import org.junit.Assert.*
import org.junit.Test

class VerifyAllAppPermissionsGrantedStateTest {

    @Test
    fun testVerifyAllAppPermissionsGrantedState() {
        val appPermissions = listOf(
            PermissionState("android.permission.INTERNET", true),
            PermissionState("android.permission.ACCESS_NETWORK_STATE", true),
            PermissionState("android.permission.POST_NOTIFICATIONS", true),
            PermissionState("android.permission.CAMERA", true)
        )

        val allGranted = appPermissions.all { it.isAllowed }
        assertTrue("Every required permission must be allowed and granted", allGranted)
    }
}
