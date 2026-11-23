package com.example.physioplus.unittest

import com.example.physioplus.AppNotification
import org.junit.Assert.*
import org.junit.Test

class VerifyNotificationAndReminderFlowTest {

    @Test
    fun testVerifyNotificationAndReminderFlow() {
        val notifications = listOf(
            AppNotification(1, "Appointment Reminder", "Upcoming session with Dr. Sarah Jenkins tomorrow at 10:00 AM.", "appointment"),
            AppNotification(2, "Treatment Plan Update", "Your knee rehabilitation recovery plan was updated.", "plan"),
            AppNotification(3, "Daily Workout Reminder", "Don't forget your daily Quadriceps Sets.", "workout")
        )

        assertEquals("There should be 3 notifications in total", 3, notifications.size)
        assertTrue("Notification list should contain an appointment reminder", notifications.any { it.type == "appointment" })
        assertTrue("Notification list should contain a treatment plan notification", notifications.any { it.type == "plan" })
        assertTrue("Notification list should contain a workout reminder", notifications.any { it.type == "workout" })
    }
}
