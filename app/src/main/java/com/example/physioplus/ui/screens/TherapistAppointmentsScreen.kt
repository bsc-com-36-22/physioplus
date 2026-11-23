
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

@Composable
fun TherapistAppointmentsScreen() {

    var appointments by remember {
        mutableStateOf<List<Appointment>>(emptyList())
    }

    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    fun loadAppointments() {

        isLoading = true

        AppointmentRepository.getAllAppointments(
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

    LaunchedEffect(Unit) {
        loadAppointments()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Patient Appointments",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "View and manage appointment requests from patients.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { loadAppointments() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("Refresh Appointments")
        }

        if (message.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {

            CircularProgressIndicator()

        } else if (appointments.isEmpty()) {

            Text("There are no appointment requests yet.")

        } else {

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = appointments,
                    key = { it.id }
                ) { appointment ->

                    TherapistAppointmentCard(
                        appointment = appointment,
                        onStatusUpdated = { updatedAppointment ->

                            appointments = appointments.map {
                                if (it.id == updatedAppointment.id) {
                                    updatedAppointment
                                } else {
                                    it
                                }
                            }
                        },
                        onError = { error ->
                            message = error
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TherapistAppointmentCard(
    appointment: Appointment,
    onStatusUpdated: (Appointment) -> Unit,
    onError: (String) -> Unit
) {

    var isUpdating by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = appointment.patientName,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text("Date: ${appointment.appointmentDate}")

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

            if (appointment.status == "Pending") {

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Button(
                        onClick = {

                            isUpdating = true

                            AppointmentRepository.updateAppointmentStatus(
                                appointmentId = appointment.id,
                                newStatus = "Confirmed"
                            ) { success, resultMessage ->

                                isUpdating = false

                                if (success) {
                                    onStatusUpdated(
                                        appointment.copy(status = "Confirmed")
                                    )
                                } else {
                                    onError(resultMessage)
                                }
                            }
                        },
                        enabled = !isUpdating,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Confirm")
                    }

                    OutlinedButton(
                        onClick = {

                            isUpdating = true

                            AppointmentRepository.updateAppointmentStatus(
                                appointmentId = appointment.id,
                                newStatus = "Rejected"
                            ) { success, resultMessage ->

                                isUpdating = false

                                if (success) {
                                    onStatusUpdated(
                                        appointment.copy(status = "Rejected")
                                    )
                                } else {
                                    onError(resultMessage)
                                }
                            }
                        },
                        enabled = !isUpdating,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reject")
                    }
                }

                if (isUpdating) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CircularProgressIndicator()
                }
            }
        }
    }
}
