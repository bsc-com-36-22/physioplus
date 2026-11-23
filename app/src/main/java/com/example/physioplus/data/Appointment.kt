
package com.example.physioplus.data

data class Appointment(
    val id: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val appointmentDate: String = "",
    val appointmentTime: String = "",
    val reason: String = "",
    val status: String = "Pending",
    val createdAt: Long = 0L
)
