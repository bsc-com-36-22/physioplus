package com.example.physioplus.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PatientDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient(patient: Patient)

    @Query("SELECT * FROM patients WHERE isSynced = 0")
    suspend fun getPendingPatients(): List<Patient>

    @Query("UPDATE patients SET isSynced = 1 WHERE id = :patientId")
    suspend fun markAsSynced(patientId: String)
}
