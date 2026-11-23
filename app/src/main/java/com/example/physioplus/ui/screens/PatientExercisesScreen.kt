package com.example.physioplus.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.physioplus.data.ExercisePlan
import com.example.physioplus.data.ExercisePlanRepository
import com.google.firebase.auth.FirebaseAuth

@Composable
fun PatientExercisesScreen() {

    val uid = FirebaseAuth.getInstance().currentUser?.uid

    var plans by remember { mutableStateOf<List<ExercisePlan>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("") }

    fun load() {
        if (uid == null) {
            message = "Please sign in again."
            isLoading = false
            return
        }
        ExercisePlanRepository.getPlansForPatient(
            patientId = uid,
            onResult = { result ->
                plans = result.sortedByDescending { it.assignedAt }
                isLoading = false
            },
            onError = { error ->
                message = error
                isLoading = false
            }
        )
    }

    LaunchedEffect(uid) { load() }

    val doneCount = plans.count { it.completed }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("My Exercises", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "Exercises prescribed by your therapist. Tick each one when you finish it.",
            style = MaterialTheme.typography.bodyMedium
        )

        if (plans.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "$doneCount of ${plans.size} completed",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { doneCount.toFloat() / plans.size },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (message.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(message, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator()
        } else if (plans.isEmpty()) {
            Text("No exercises have been assigned to you yet.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(items = plans, key = { it.id }) { plan ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Checkbox(
                                checked = plan.completed,
                                onCheckedChange = { checked ->
                                    ExercisePlanRepository.setCompleted(
                                        planId = plan.id,
                                        completed = checked
                                    ) { success, resultMessage ->
                                        if (success) {
                                            plans = plans.map {
                                                if (it.id == plan.id) {
                                                    it.copy(
                                                        completed = checked,
                                                        completedAt = if (checked)
                                                            System.currentTimeMillis() else 0L
                                                    )
                                                } else it
                                            }
                                            message = ""
                                        } else {
                                            message = resultMessage
                                        }
                                    }
                                }
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(plan.title, style = MaterialTheme.typography.titleMedium)
                                if (plan.instructions.isNotBlank()) Text(plan.instructions)
                                Text("${plan.sets} sets x ${plan.reps} reps")
                                if (plan.frequency.isNotBlank()) {
                                    Text("Frequency: ${plan.frequency}")
                                }
                                if (plan.therapistName.isNotBlank()) {
                                    Text(
                                        "Prescribed by ${plan.therapistName}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}