package com.example.physioplus.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class Patient(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
