package com.example.physioplus.util

object ValidationUtils {

    fun validateRegistrationInput(
        fullName: String,
        email: String,
        password: String,
        isTherapist: Boolean,
        employeeCode: String?
    ): String? {
        if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
            return "Please complete all required fields."
        }
        if (isTherapist && employeeCode.isNullOrBlank()) {
            return "Please enter your hospital employee code."
        }
        if (isTherapist && employeeCode?.trim() != "HOSP-PT-2026") {
            return "Not employed by the hospital"
        }
        if (password.length < 8) {
            return "Password must be at least 8 characters long."
        }
        if (!password.any { it.isDigit() }) {
            return "Password must contain at least one number."
        }
        return null
    }

    fun validatePasswordResetInput(email: String): String? {
        if (email.isBlank()) {
            return "Please enter your email address."
        }
        if (!email.contains("@")) {
            return "Please enter a valid email address."
        }
        return null
    }

    fun validateSignInInput(email: String, password: String): String? {
        if (email.isBlank()) {
            return "Please enter your email address."
        }
        if (password.isBlank()) {
            return "Please enter your password."
        }
        if (!email.contains("@")) {
            return "Please enter a valid email address."
        }
        return null
    }
}
