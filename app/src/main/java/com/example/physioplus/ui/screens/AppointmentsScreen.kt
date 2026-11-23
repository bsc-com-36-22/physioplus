package com.example.physioplus.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.physioplus.data.Appointment
import com.example.physioplus.data.AppointmentRepository
import com.example.physioplus.data.UserRepository

@Composable
fun AppointmentsScreen() {

    val currentUserId = UserRepository.currentUserId()

    var patientName by remember { mutableStateOf("") }
    var appointmentDate by remember { mutableStateOf("") }
    var appointmentTime by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    var appointments by remember {
        mutableStateOf<List<Appointment>>(emptyList())
    }

    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    fun loadAppointments() {
        val uid = currentUserId ?: return
        isLoading = true

        AppointmentRepository.getPatientAppointments(
            patientId = uid,
            onResult = { result ->
                appointments = result.sortedByDescending { it.createdAt }
                isLoading = false
            },
            onError = { error ->
                message = error
                isLoading = false
            }
        )
    }

    LaunchedEffect(currentUserId) {
        UserRepository.loadCurrentProfile { account, error ->
            if (account != null) {
                patientName = account.fullName
                loadAppointments()
            } else {
                message = error ?: "Could not load your profile."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "My Appointments",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Book an appointment with our physiotherapy team.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Book New Appointment",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = appointmentDate,
            onValueChange = { appointmentDate = it },
            label = { Text("Appointment Date (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = appointmentTime,
            onValueChange = { appointmentTime = it },
            label = { Text("Appointment Time (e.g. 10:00 AM)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = reason,
            onValueChange = { reason = it },
            label = { Text("Reason for Appointment") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {

                when {
                    currentUserId == null ->
                        message = "Please sign in again."

                    appointmentDate.isBlank() ->
                        message = "Please enter an appointment date."

                    appointmentTime.isBlank() ->
                        message = "Please enter an appointment time."

                    reason.isBlank() ->
                        message = "Please enter the reason for your appointment."

                    else -> {

                        isLoading = true
                        message = ""

                        AppointmentRepository.bookAppointment(
                            patientId = currentUserId,
                            patientName = if (patientName.isNotBlank()) patientName else "Patient",
                            appointmentDate = appointmentDate.trim(),
                            appointmentTime = appointmentTime.trim(),
                            reason = reason.trim()
                        ) { success, resultMessage ->

                            isLoading = false
                            message = resultMessage

                            if (success) {
                                appointmentDate = ""
                                appointmentTime = ""
                                reason = ""
                                loadAppointments()
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("Submit Appointment Request")
        }

        if (message.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "My Booking History",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (isLoading) {
            CircularProgressIndicator()
        } else if (appointments.isEmpty()) {
            Text("You have no appointments yet.")
        } else {

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = appointments,
                    key = { it.id }
                ) { appointment ->

                    AppointmentCard(appointment)
                }
            }
        }
    }
}

@Composable
private fun AppointmentCard(appointment: Appointment) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = appointment.appointmentDate,
                style = MaterialTheme.typography.titleMedium
            )

            Text("Time: ${appointment.appointmentTime}")

            Text("Reason: ${appointment.reason}")

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Status: ${appointment.status}",
                color = when (appointment.status) {
                    "Confirmed" -> MaterialTheme.colorScheme.primary
                    "Rejected" -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.tertiary
                }
            )
        }
    }
}
