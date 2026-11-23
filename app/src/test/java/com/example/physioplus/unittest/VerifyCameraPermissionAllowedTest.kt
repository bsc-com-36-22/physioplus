package com.example.physioplus.unittest

import com.example.physioplus.PermissionTestCase.PermissionState
import org.junit.Assert.*
import org.junit.Test

class VerifyCameraPermissionAllowedTest {

    @Test
    fun testVerifyCameraPermissionAllowed() {
        val cameraPermission = PermissionState("android.permission.CAMERA", true)
        assertTrue("Camera permission must be granted and allowed", cameraPermission.isAllowed)
    }
}
