package com.example.physioplus.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.physioplus.data.ExercisePlan
import com.example.physioplus.data.ExercisePlanRepository
import com.example.physioplus.data.UserAccount
import com.example.physioplus.data.UserRepository
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TherapistExercisesScreen() {

    val therapistId = FirebaseAuth.getInstance().currentUser?.uid

    var therapistName by remember { mutableStateOf("") }
    var patients by remember { mutableStateOf<List<UserAccount>>(emptyList()) }
    var selectedPatient by remember { mutableStateOf<UserAccount?>(null) }
    var expanded by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("10") }
    var frequency by remember { mutableStateOf("") }

    var plans by remember { mutableStateOf<List<ExercisePlan>>(emptyList()) }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }

    fun loadPlans(patientId: String) {
        ExercisePlanRepository.getPlansForPatient(
            patientId = patientId,
            onResult = { result ->
                plans = result.sortedByDescending { it.assignedAt }
            },
            onError = { error ->
                message = error
                isError = true
            }
        )
    }

    LaunchedEffect(Unit) {
        UserRepository.loadCurrentProfile { account, _ ->
            if (account != null) therapistName = account.fullName
        }
        UserRepository.getPatients(
            onResult = { patients = it },
            onError = { error ->
                message = error
                isError = true
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            Text("Prescribe Exercises", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Choose a patient, then assign an exercise.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        item {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedPatient?.fullName ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select patient") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    if (patients.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No patients found") },
                            onClick = { expanded = false }
                        )
                    }
                    patients.forEach { patient ->
                        DropdownMenuItem(
                            text = { Text(patient.fullName.ifBlank { patient.email }) },
                            onClick = {
                                selectedPatient = patient
                                expanded = false
                                message = ""
                                loadPlans(patient.uid)
                            }
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Exercise name (e.g. Straight leg raise)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            OutlinedTextField(
                value = instructions,
                onValueChange = { instructions = it },
                label = { Text("Instructions") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = sets,
                    onValueChange = { sets = it.filter { c -> c.isDigit() } },
                    label = { Text("Sets") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it.filter { c -> c.isDigit() } },
                    label = { Text("Reps") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }

        item {
            OutlinedTextField(
                value = frequency,
                onValueChange = { frequency = it },
                label = { Text("Frequency (e.g. Twice daily)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            Button(
                onClick = {
                    val patient = selectedPatient
                    val setsInt = sets.toIntOrNull()
                    val repsInt = reps.toIntOrNull()

                    when {
                        therapistId == null -> {
                            message = "Please sign in again."
                            isError = true
                        }
                        patient == null -> {
                            message = "Please select a patient."
                            isError = true
                        }
                        title.isBlank() -> {
                            message = "Please enter the exercise name."
                            isError = true
                        }
                        setsInt == null || setsInt <= 0 || repsInt == null || repsInt <= 0 -> {
                            message = "Sets and reps must be numbers greater than 0."
                            isError = true
                        }
                        else -> {
                            isBusy = true
                            message = ""
                            ExercisePlanRepository.assignExercise(
                                patientId = patient.uid,
                                patientName = patient.fullName,
                                therapistId = therapistId,
                                therapistName = therapistName,
                                title = title.trim(),
                                instructions = instructions.trim(),
                                sets = setsInt,
                                reps = repsInt,
                                frequency = frequency.trim()
                            ) { success, resultMessage ->
                                isBusy = false
                                message = resultMessage
                                isError = !success
                                if (success) {
                                    title = ""
                                    instructions = ""
                                    frequency = ""
                                    loadPlans(patient.uid)
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isBusy
            ) {
                Text("Assign Exercise")
            }
        }

        if (message.isNotBlank()) {
            item {
                Text(
                    text = message,
                    color = if (isError) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                )
            }
        }

        if (selectedPatient != null) {
            item {
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Exercises assigned to ${selectedPatient?.fullName}",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (plans.isEmpty()) {
                item { Text("No exercises assigned yet.") }
            }

            items(items = plans, key = { it.id }) { plan ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(plan.title, style = MaterialTheme.typography.titleMedium)
                        if (plan.instructions.isNotBlank()) Text(plan.instructions)
                        Text("${plan.sets} sets x ${plan.reps} reps")
                        if (plan.frequency.isNotBlank()) Text("Frequency: ${plan.frequency}")

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (plan.completed) "Completed" else "Not completed yet",
                                color = if (plan.completed) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.tertiary
                            )
                            TextButton(
                                onClick = {
                                    ExercisePlanRepository.deletePlan(plan.id) { success, resultMessage ->
                                        if (success) {
                                            plans = plans.filter { it.id != plan.id }
                                        } else {
                                            message = resultMessage
                                            isError = true
                                        }
                                    }
                                }
                            ) {
                                Text("Remove", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}