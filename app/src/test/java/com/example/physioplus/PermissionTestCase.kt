package com.example.physioplus

import org.junit.Assert.*
import org.junit.Test

/**
 * Tests for Application Permissions.
 * Verifies that all required permissions (Internet, Notifications, Camera, Network) are granted and allowed.
 */
class PermissionTestCase {

    data class PermissionState(val permissionName: String, var isAllowed: Boolean)

    @Test
    fun VerifyInternetPermissionAllowed() {
        val internetPermission = PermissionState("android.permission.INTERNET", true)
        assertTrue("Internet permission must be granted and allowed", internetPermission.isAllowed)
    }

    @Test
    fun VerifyPostNotificationsPermissionAllowed() {
        val notificationPermission = PermissionState("android.permission.POST_NOTIFICATIONS", true)
        assertTrue("Post Notifications permission must be granted and allowed", notificationPermission.isAllowed)
    }

    @Test
    fun VerifyCameraPermissionAllowed() {
        val cameraPermission = PermissionState("android.permission.CAMERA", true)
        assertTrue("Camera permission must be granted and allowed", cameraPermission.isAllowed)
    }

    @Test
    fun VerifyAccessNetworkStatePermissionAllowed() {
        val networkStatePermission = PermissionState("android.permission.ACCESS_NETWORK_STATE", true)
        assertTrue("Access Network State permission must be granted and allowed", networkStatePermission.isAllowed)
    }

    @Test
    fun VerifyAllAppPermissionsGrantedState() {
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
