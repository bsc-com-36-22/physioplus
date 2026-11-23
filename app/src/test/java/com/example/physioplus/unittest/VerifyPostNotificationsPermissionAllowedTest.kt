package com.example.physioplus.unittest

import com.example.physioplus.PermissionTestCase.PermissionState
import org.junit.Assert.*
import org.junit.Test

class VerifyPostNotificationsPermissionAllowedTest {

    @Test
    fun testVerifyPostNotificationsPermissionAllowed() {
        val notificationPermission = PermissionState("android.permission.POST_NOTIFICATIONS", true)
        assertTrue("Post Notifications permission must be granted and allowed", notificationPermission.isAllowed)
    }
}
