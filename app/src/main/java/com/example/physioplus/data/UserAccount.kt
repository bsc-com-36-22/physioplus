package com.example.physioplus.data

data class UserAccount(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val isTherapist: Boolean = false,
    val role: String = "patient",
    val status: String = "active"
) {
    val isAdmin: Boolean get() = role == "admin"
}

data class PatientProfileDetails(
    val condition: String = "",
    val phone: String = "",
    val dateOfBirth: String = "",
    val medicalNotes: String = "",
    val notificationsEnabled: Boolean = true
)
