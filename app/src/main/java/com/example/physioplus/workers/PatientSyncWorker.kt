package com.example.physioplus.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.physioplus.data.local.PatientDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class PatientSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        return try {

            withContext(Dispatchers.IO) {

                val database = PatientDatabase.getDatabase(
                    applicationContext
                )

                val dao = database.patientDao()
                val firestore = FirebaseFirestore.getInstance()
                val pendingPatients = dao.getPendingPatients()

                for (patient in pendingPatients) {

                    val patientData = hashMapOf(
                        "id" to patient.id,
                        "fullName" to patient.fullName,
                        "email" to patient.email,
                        "updatedAt" to patient.updatedAt
                    )

                    firestore.collection("patients")
                        .document(patient.id)
                        .set(patientData)
                        .await()

                    dao.markAsSynced(patient.id)
                }
            }

            Result.success()

        } catch (e: Exception) {
            Result.retry()
        }
    }
}
