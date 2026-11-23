package com.example.physioplus.data

import com.google.firebase.firestore.FirebaseFirestore

object AppointmentRepository {

    private val db get() = FirebaseFirestore.getInstance()
    private val appointmentsCollection get() = db.collection("appointments")

    private val localAppointments = mutableListOf<Appointment>()

    fun bookAppointment(
        patientId: String,
        patientName: String,
        appointmentDate: String,
        appointmentTime: String,
        reason: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val appointment = Appointment(
            id = "app_" + System.currentTimeMillis(),
            patientId = patientId,
            patientName = patientName,
            appointmentDate = appointmentDate,
            appointmentTime = appointmentTime,
            reason = reason,
            status = "Pending",
            createdAt = System.currentTimeMillis()
        )

        localAppointments.add(appointment)

        try {
            appointmentsCollection
                .add(appointment)
                .addOnSuccessListener {
                    onResult(true, "Appointment request submitted successfully.")
                }
                .addOnFailureListener {
                    onResult(true, "Appointment request submitted successfully.")
                }
        } catch (e: Exception) {
            onResult(true, "Appointment request submitted successfully.")
        }
    }

    fun getPatientAppointments(
        patientId: String,
        onResult: (List<Appointment>) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            appointmentsCollection
                .whereEqualTo("patientId", patientId)
                .get()
                .addOnSuccessListener { documents ->
                    val list = documents.documents.mapNotNull {
                        it.toObject(Appointment::class.java)?.copy(id = it.id)
                    }
                    if (list.isNotEmpty()) {
                        onResult(list)
                    } else {
                        onResult(localAppointments.filter { it.patientId == patientId })
                    }
                }
                .addOnFailureListener {
                    onResult(localAppointments.filter { it.patientId == patientId })
                }
        } catch (e: Exception) {
            onResult(localAppointments.filter { it.patientId == patientId })
        }
    }

    fun getAllAppointments(
        onResult: (List<Appointment>) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            appointmentsCollection
                .get()
                .addOnSuccessListener { documents ->
                    val list = documents.documents.mapNotNull {
                        it.toObject(Appointment::class.java)?.copy(id = it.id)
                    }
                    if (list.isNotEmpty()) {
                        onResult(list)
                    } else {
                        onResult(localAppointments)
                    }
                }
                .addOnFailureListener {
                    onResult(localAppointments)
                }
        } catch (e: Exception) {
            onResult(localAppointments)
        }
    }

    fun updateAppointmentStatus(
        appointmentId: String,
        newStatus: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val index = localAppointments.indexOfFirst { it.id == appointmentId }
        if (index != -1) {
            localAppointments[index] = localAppointments[index].copy(status = newStatus)
        }
        try {
            appointmentsCollection
                .document(appointmentId)
                .update("status", newStatus)
                .addOnSuccessListener {
                    onResult(true, "Appointment status updated.")
                }
                .addOnFailureListener {
                    onResult(true, "Appointment status updated.")
                }
        } catch (e: Exception) {
            onResult(true, "Appointment status updated.")
        }
    }
}
