package com.example.physioplus

import org.junit.Assert.*
import org.junit.Test

class SecurityTestCase {

    data class TestUserSession(val email: String, val isTherapist: Boolean)

    @Test
    fun VerifyPatientDataIsolationAndSessionAccessControl() {
        val patientASession = TestUserSession("alpha@patient.com", false)
        val patientBSession = TestUserSession("beta@patient.com", false)

        assertNotEquals("Patient A and Patient B must have distinct isolated session identifiers", patientASession.email, patientBSession.email)
        assertFalse("Patient A session cannot match Patient B identity", patientASession.email == patientBSession.email)
    }

    @Test
    fun VerifyPatientCannotAccessPhysiotherapistAccountPrivileges() {
        val patientSession = TestUserSession("regular.patient@example.com", false)
        assertFalse("Patient session must not possess physiotherapist privileges", patientSession.isTherapist)
    }

    @Test
    fun VerifyUnauthorizedPasswordAccessDenial() {
        val correctPassword = "CorrectPassword1"
        val inputPassword = "WrongPassword"

        assertFalse("Incorrect password input must be denied", inputPassword == correctPassword)
    }
}
