package com.example.physioplus.data.repository

import android.content.Context
import com.example.physioplus.data.local.Patient
import com.example.physioplus.data.local.PatientDatabase
import com.example.physioplus.workers.PatientSyncScheduler

class PatientRepository(context: Context) {

    private val db = PatientDatabase.getDatabase(context)
    private val patientDao = db.patientDao()
    private val appContext = context.applicationContext

    suspend fun savePatient(patient: Patient) {
        patientDao.insertPatient(patient)
        PatientSyncScheduler.scheduleSync(appContext)
    }
}
