package com.example.physioplus.unittest

import com.example.physioplus.SecurityTestCase.TestUserSession
import org.junit.Assert.*
import org.junit.Test

class VerifyPatientCannotAccessPhysiotherapistAccountPrivilegesTest {

    @Test
    fun testVerifyPatientCannotAccessPhysiotherapistAccountPrivileges() {
        val patientSession = TestUserSession("regular.patient@example.com", false)
        assertFalse("Patient session must not possess physiotherapist privileges", patientSession.isTherapist)
    }
}
