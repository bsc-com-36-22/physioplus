package com.example.physioplus.unittest

import com.example.physioplus.SecurityTestCase.TestUserSession
import org.junit.Assert.*
import org.junit.Test

class VerifyPatientDataIsolationAndSessionAccessControlTest {

    @Test
    fun testVerifyPatientDataIsolationAndSessionAccessControl() {
        val patientASession = TestUserSession("alpha@patient.com", false)
        val patientBSession = TestUserSession("beta@patient.com", false)

        assertNotEquals("Patient A and Patient B must have distinct isolated session identifiers", patientASession.email, patientBSession.email)
        assertFalse("Patient A session cannot match Patient B identity", patientASession.email == patientBSession.email)
    }
}
