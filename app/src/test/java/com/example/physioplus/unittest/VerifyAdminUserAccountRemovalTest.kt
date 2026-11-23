package com.example.physioplus.unittest

import com.example.physioplus.AdminUserModel
import org.junit.Assert.*
import org.junit.Test

class VerifyAdminUserAccountRemovalTest {

    @Test
    fun testVerifyAdminUserAccountRemoval() {
        val users = mutableListOf(
            AdminUserModel(1, "User One", "user1@example.com", true),
            AdminUserModel(2, "User Two", "user2@example.com", true)
        )

        users.removeIf { it.id == 1 }

        assertEquals("Users list should contain 1 user after removal", 1, users.size)
        assertEquals("Remaining user should be User Two", "User Two", users[0].name)
    }
}
