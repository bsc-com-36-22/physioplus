package com.example.physioplus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.physioplus.data.UserRepository
import com.example.physioplus.ui.screens.AdminScreen
import com.example.physioplus.ui.screens.AppointmentsScreen
import com.example.physioplus.ui.screens.ChatScreen
import com.example.physioplus.ui.screens.HomeScreen
import com.example.physioplus.ui.screens.NotificationsScreen
import com.example.physioplus.ui.screens.PatientExercisesScreen
import com.example.physioplus.ui.screens.PatientProfileScreen
import com.example.physioplus.ui.screens.ProgressScreen
import com.example.physioplus.ui.screens.RegisterScreen
import com.example.physioplus.ui.screens.SignInScreen
import com.example.physioplus.ui.screens.TherapistAppointmentsScreen
import com.example.physioplus.ui.screens.TherapistExercisesScreen
import com.example.physioplus.ui.screens.TherapistPatientProgressScreen
import com.example.physioplus.ui.screens.TherapistProfileScreen
import com.example.physioplus.ui.screens.TreatmentPlanScreen
import com.example.physioplus.ui.theme.PhysioplusTheme

// Navigation screens
sealed class Screen(
    val title: String,
    val icon: ImageVector
) {
    object Home : Screen("Home", Icons.Default.Home)
    object Exercises : Screen("Exercises", Icons.Default.FitnessCenter)
    object Appointments : Screen("Appointments", Icons.Default.CalendarMonth)
    object Progress : Screen("Progress", Icons.Default.Assessment)
    object TreatmentPlan : Screen("Plan", Icons.AutoMirrored.Filled.Assignment)
    object Chat : Screen("Chat", Icons.AutoMirrored.Filled.Chat)
}

// Main activity
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhysioplusTheme {
                PhysioPlusAppContainer()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhysioPlusAppContainer() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var isTherapist by remember { mutableStateOf(false) }
    var isAdmin by remember { mutableStateOf(false) }
    var isCheckingAutoLogin by remember { mutableStateOf(true) }
    var authMode by remember { mutableStateOf("signin") }
    var currentSubScreen by remember { mutableStateOf<String?>(null) }

    // Check whether a user is already logged in
    LaunchedEffect(Unit) {
        UserRepository.checkAutoLogin { autoLoggedIn, account ->
            if (autoLoggedIn && account != null) {
                isAdmin = account.isAdmin
                isTherapist = account.isTherapist
                isLoggedIn = true
            }
            isCheckingAutoLogin = false
        }
    }

    if (isCheckingAutoLogin) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    } else if (!isLoggedIn) {
        if (authMode == "signin") {
            SignInScreen(
                onSignInSuccess = { account ->
                    isAdmin = account.isAdmin
                    isTherapist = account.isTherapist
                    isLoggedIn = true
                    currentSubScreen = null
                },
                onNavigateToSignUp = {
                    authMode = "signup"
                }
            )
        } else {
            RegisterScreen(
                onRegisterSuccess = { therapistRole ->
                    isAdmin = false
                    isTherapist = therapistRole
                    isLoggedIn = true
                    currentSubScreen = null
                },
                onNavigateToSignIn = {
                    authMode = "signin"
                }
            )
        }
    } else if (isAdmin) {
        // Admin dashboard
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        Text("Physio Plus (Admin Portal)")
                    },
                    actions = {
                        TextButton(
                            onClick = {
                                UserRepository.signOut()
                                isLoggedIn = false
                                isAdmin = false
                                isTherapist = false
                                authMode = "signin"
                                currentSubScreen = null
                            }
                        ) {
                            Text(
                                "Sign Out",
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier.padding(innerPadding)
            ) {
                AdminScreen()
            }
        }
    } else {
        when (currentSubScreen) {
            "profile" -> {
                if (isTherapist) {
                    TherapistProfileScreen(
                        onBack = {
                            currentSubScreen = null
                        },
                        onLogout = {
                            UserRepository.signOut()
                            isLoggedIn = false
                            isTherapist = false
                            authMode = "signin"
                            currentSubScreen = null
                        }
                    )
                } else {
                    PatientProfileScreen(
                        onBack = {
                            currentSubScreen = null
                        },
                        onLogout = {
                            UserRepository.signOut()
                            isLoggedIn = false
                            isTherapist = false
                            authMode = "signin"
                            currentSubScreen = null
                        }
                    )
                }
            }

            "notifications" -> {
                NotificationsScreen(
                    isTherapist = isTherapist,
                    onBack = {
                        currentSubScreen = null
                    }
                )
            }

            else -> {
                PhysioPlusMainDashboard(
                    isTherapist = isTherapist,
                    onOpenProfile = {
                        currentSubScreen = "profile"
                    },
                    onOpenNotifications = {
                        currentSubScreen = "notifications"
                    },
                    onLogout = {
                        UserRepository.signOut()
                        isLoggedIn = false
                        isTherapist = false
                        authMode = "signin"
                        currentSubScreen = null
                    }
                )
            }
        }
    }
}

// Main dashboard
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhysioPlusMainDashboard(
    isTherapist: Boolean,
    onOpenProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    onLogout: () -> Unit
) {
    val items = if (isTherapist) {
        listOf(
            Screen.Appointments,
            Screen.Exercises,
            Screen.Progress,
            Screen.TreatmentPlan,
            Screen.Chat
        )
    } else {
        listOf(
            Screen.Home,
            Screen.Exercises,
            Screen.Appointments,
            Screen.Progress,
            Screen.TreatmentPlan,
            Screen.Chat
        )
    }

    var selectedScreen by remember(isTherapist) {
        mutableStateOf(items.first())
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    MaterialTheme.colorScheme.onPrimary
                                        .copy(alpha = 0.2f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Healing,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Text(
                            text = "Physio Plus" + if (isTherapist) " (Therapist Portal)" else "",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenNotifications
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications and Reminders",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    TextButton(
                        onClick = onLogout
                    ) {
                        Text(
                            text = "Sign Out",
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title
                            )
                        },
                        label = {
                            Text(screen.title)
                        },
                        selected = selectedScreen == screen,
                        onClick = {
                            selectedScreen = screen
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            if (isTherapist) {
                when (selectedScreen) {
                    Screen.Appointments -> TherapistAppointmentsScreen()
                    Screen.Exercises -> TherapistExercisesScreen()
                    Screen.Progress -> TherapistPatientProgressScreen()
                    Screen.TreatmentPlan -> TreatmentPlanScreen(isTherapist = true)
                    Screen.Chat -> ChatScreen(isTherapist = true)
                    Screen.Home -> TherapistAppointmentsScreen()
                }
            } else {
                when (selectedScreen) {
                    Screen.Home -> HomeScreen(
                        onNavigateToExercises = { selectedScreen = Screen.Exercises },
                        onNavigateToAppointments = { selectedScreen = Screen.Appointments },
                        onOpenProfile = onOpenProfile
                    )
                    Screen.Exercises -> PatientExercisesScreen()
                    Screen.Appointments -> AppointmentsScreen()
                    Screen.Progress -> ProgressScreen()
                    Screen.TreatmentPlan -> TreatmentPlanScreen(isTherapist = false)
                    Screen.Chat -> ChatScreen(isTherapist = false)
                }
            }
        }
    }
}
