package com.example.physioplus.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.physioplus.data.PatientProfileDetails
import com.example.physioplus.data.UserRepository

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PatientProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("") }
    var medicalNotes by remember { mutableStateOf("") }
    var notificationsEnabled by remember { mutableStateOf(true) }

    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        UserRepository.loadCurrentProfile { account, error ->
            if (account != null) {
                fullName = account.fullName
                email = account.email

                UserRepository.loadPatientProfileDetails { details ->
                    if (details != null) {
                        condition = details.condition
                        phone = details.phone
                        dateOfBirth = details.dateOfBirth
                        medicalNotes = details.medicalNotes
                        notificationsEnabled = details.notificationsEnabled
                    }
                    isLoading = false
                }
            } else {
                errorMessage = error ?: "Could not load your profile."
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Go back"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            UserRepository.signOut()
                            onLogout()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Sign out"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        if (isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text("Loading your profile...")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Personal Information",
                    style = MaterialTheme.typography.titleLarge
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        message = null
                    },
                    label = { Text("Full name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {},
                    label = { Text("Email address") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    singleLine = true
                )

                Text(
                    text = "Your email is managed by Firebase Authentication. " +
                            "It cannot be changed from this screen.",
                    style = MaterialTheme.typography.bodySmall
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        message = null
                    },
                    label = { Text("Phone number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = dateOfBirth,
                    onValueChange = {
                        dateOfBirth = it
                        message = null
                    },
                    label = { Text("Date of birth (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                HorizontalDivider()

                Text(
                    text = "Medical Information",
                    style = MaterialTheme.typography.titleLarge
                )

                OutlinedTextField(
                    value = condition,
                    onValueChange = {
                        condition = it
                        message = null
                    },
                    label = { Text("Medical condition") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                OutlinedTextField(
                    value = medicalNotes,
                    onValueChange = {
                        medicalNotes = it
                        message = null
                    },
                    label = { Text("Treatment notes, allergies, past injuries") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                HorizontalDivider()

                Text(
                    text = "Preferences",
                    style = MaterialTheme.typography.titleLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Notifications")
                        Text(
                            text = "Receive app notifications",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = {
                            notificationsEnabled = it
                            message = null
                        }
                    )
                }

                errorMessage?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }

                message?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.primary)
                }

                Button(
                    onClick = {
                        if (fullName.isBlank()) {
                            errorMessage = "Please enter your full name."
                            return@Button
                        }

                        isSaving = true
                        errorMessage = null
                        message = null

                        UserRepository.updateCurrentProfile(
                            fullName = fullName,
                            details = PatientProfileDetails(
                                condition = condition,
                                phone = phone,
                                dateOfBirth = dateOfBirth,
                                medicalNotes = medicalNotes,
                                notificationsEnabled = notificationsEnabled
                            )
                        ) { success, error ->
                            isSaving = false
                            if (success) {
                                message = "Profile saved successfully."
                            } else {
                                errorMessage = error ?: "Could not save your profile."
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSaving
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Save Changes")
                    }
                }
            }
        }
    }
}