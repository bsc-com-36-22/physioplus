package com.example.physioplus.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.physioplus.data.local.Patient
import com.example.physioplus.data.repository.PatientRepository
import kotlinx.coroutines.launch

class PatientViewModel(
    context: Context
) : ViewModel() {

    private val repository = PatientRepository(context)

    fun savePatient(
        id: String,
        name: String,
        email: String
    ) {
        viewModelScope.launch {
            val patient = Patient(
                id = id,
                fullName = name,
                email = email
            )
            repository.savePatient(patient)
        }
    }
}
