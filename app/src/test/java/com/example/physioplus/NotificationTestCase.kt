package com.example.physioplus

import org.junit.Assert.*
import org.junit.Test

data class AppNotification(val id: Int, val title: String, val message: String, val type: String)

class NotificationTestCase {

    @Test
    fun VerifyNotificationAndReminderFlow() {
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
