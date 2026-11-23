package com.example.physioplus.unittest

import com.example.physioplus.AdminUserModel
import org.junit.Assert.*
import org.junit.Test

class VerifyAdminUserAccountDeactivationAndActivationTest {

    @Test
    fun testVerifyAdminUserAccountDeactivationAndActivation() {
        val user = AdminUserModel(1, "Chikondi Banda", "chikondi.banda@example.com", true)
        assertTrue("User should start with an active account status", user.isActive)

        user.isActive = false
        assertFalse("Account status should change to inactive after deactivation", user.isActive)

        user.isActive = true
        assertTrue("Account status should return to active after activation", user.isActive)
    }
}
