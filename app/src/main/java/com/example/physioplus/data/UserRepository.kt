
package com.example.physioplus.data

import com.example.physioplus.util.ValidationUtils
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions


object UserRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    // REGISTER A NEW PATIENT
    fun registerUser(
        fullName: String,
        email: String,
        password: String,
        isTherapist: Boolean = false,
        employeeCode: String? = null,
        onResult: (Boolean, String?) -> Unit
    ) {
        val validationError = ValidationUtils.validateRegistrationInput(
            fullName = fullName,
            email = email,
            password = password,
            isTherapist = isTherapist,
            employeeCode = employeeCode
        )
        if (validationError != null) {
            onResult(false, validationError)
            return
        }

        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user == null) {
                    onResult(false, "Could not retrieve the user ID.")
                    return@addOnSuccessListener
                }

                val userData = hashMapOf<String, Any>(
                    "uid" to user.uid,
                    "fullName" to fullName.trim(),
                    "email" to email.trim(),
                    "isTherapist" to isTherapist,
                    "role" to if (isTherapist) "physiotherapist" else "patient",
                    "status" to if (isTherapist) "pending" else "active",
                    "condition" to "",
                    "notificationsEnabled" to true,
                    "createdAt" to Timestamp.now()
                )
                if (isTherapist) userData["employeeCode"] = employeeCode!!.trim()

                db.collection("users").document(user.uid).set(userData)
                    .addOnSuccessListener {
                        if (isTherapist) auth.signOut()   // no session until approved
                        onResult(true, null)
                    }
                    .addOnFailureListener { error ->
                        user.delete()                      // avoid an orphan Auth account
                        onResult(false, error.localizedMessage
                            ?: "Could not save your profile.")
                    }
            }
            .addOnFailureListener { error ->
                onResult(false, error.localizedMessage ?: "Registration failed.")
            }
    }
    // SIGN IN

    fun signIn(
        email: String,
        password: String,
        onResult: (Boolean, UserAccount?, String?) -> Unit
    ) {
        val validationError = ValidationUtils.validateSignInInput(email, password)
        if (validationError != null) {
            onResult(false, null, validationError)
            return
        }

        auth.signInWithEmailAndPassword(
            email.trim(),
            password
        ).addOnSuccessListener { result ->

            val uid = result.user?.uid

            if (uid == null) {
                auth.signOut()
                onResult(false, null, "Could not retrieve the user ID.")
                return@addOnSuccessListener
            }

            db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener { document ->

                    if (!document.exists()) {
                        auth.signOut()
                        onResult(
                            false,
                            null,
                            "Your profile was not found in the database."
                        )
                        return@addOnSuccessListener
                    }

                    val isTherapist = document.getBoolean("isTherapist") ?: false

                    val account = UserAccount(
                        uid = uid,
                        fullName = document.getString("fullName") ?: "",
                        email = document.getString("email") ?: email.trim(),
                        isTherapist = isTherapist,
                        role = document.getString("role")
                            ?: if (isTherapist) "physiotherapist" else "patient",
                        status = document.getString("status") ?: "active"
                    )

                    when (account.status) {
                        "active" -> {
                            onResult(true, account, null)
                        }

                        "pending" -> {
                            auth.signOut()
                            onResult(
                                false,
                                null,
                                "Your account is awaiting administrator approval."
                            )
                        }

                        else -> {
                            auth.signOut()
                            onResult(
                                false,
                                null,
                                "Your registration was not approved. Please contact your administrator."
                            )
                        }
                    }
                }
                .addOnFailureListener { error ->
                    auth.signOut()
                    onResult(
                        false,
                        null,
                        error.localizedMessage ?: "Could not load your profile."
                    )
                }

        }.addOnFailureListener { error ->
            onResult(
                false,
                null,
                error.localizedMessage ?: "Sign-in failed."
            )
        }
    }

    // RESET PASSWORD
    fun sendPasswordReset(
        email: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (email.isBlank()) {
            onResult(false, "Please enter your email address.")
            return
        }

        auth.sendPasswordResetEmail(email.trim())
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { error ->
                onResult(
                    false,
                    error.localizedMessage ?: "Could not send the reset email."
                )
            }
    }

    // CURRENT USER ID
    fun currentUserId(): String? {
        return auth.currentUser?.uid
    }

    // CHECK AUTO LOGIN PERSISTENCE
    fun checkAutoLogin(onResult: (Boolean, UserAccount?) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onResult(false, null)
            return
        }
        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val isTherapist = document.getBoolean("isTherapist") ?: false
                    val account = UserAccount(
                        uid = user.uid,
                        fullName = document.getString("fullName") ?: "",
                        email = document.getString("email") ?: user.email ?: "",
                        isTherapist = isTherapist,
                        role = document.getString("role")
                            ?: if (isTherapist) "physiotherapist" else "patient",
                        status = document.getString("status") ?: "active"
                    )
                    if (account.status == "active") {
                        onResult(true, account)
                    } else {
                        auth.signOut()
                        onResult(false, null)
                    }
                } else {
                    onResult(false, null)
                }
            }
            .addOnFailureListener {
                onResult(false, null)
            }
    }

    // SIGN OUT
    fun signOut() {
        auth.signOut()
    }

    // LOAD BASIC USER PROFILE
    fun loadCurrentProfile(
        onResult: (UserAccount?, String?) -> Unit
    ) {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            onResult(null, "No user is currently signed in.")
            return
        }

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {
                    onResult(null, "Your profile was not found.")
                    return@addOnSuccessListener
                }

                val account = UserAccount(
                    uid = uid,
                    fullName = document.getString("fullName") ?: "",
                    email = document.getString("email") ?: "",
                    isTherapist = document.getBoolean("isTherapist")
                        ?: false
                )

                onResult(account, null)
            }
            .addOnFailureListener { error ->
                onResult(
                    null,
                    error.localizedMessage ?: "Could not load your profile."
                )
            }
    }
    fun getPendingTherapists(onResult: (List<Map<String, Any?>>) -> Unit) {
        db.collection("users")
            .whereEqualTo("role", "physiotherapist")
            .whereEqualTo("status", "pending")
            .get()
            .addOnSuccessListener { snap ->
                onResult(snap.documents.map { (it.data ?: emptyMap()) + ("uid" to it.id) })
            }
            .addOnFailureListener { onResult(emptyList()) }
    }

    fun setStatus(uid: String, status: String, onResult: (Boolean) -> Unit) {
        db.collection("users").document(uid).update("status", status)
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }

    // LOAD PATIENT-SPECIFIC PROFILE DETAILS
    fun loadPatientProfileDetails(
        onResult: (PatientProfileDetails?) -> Unit
    ) {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            onResult(null)
            return
        }

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {
                    onResult(null)
                    return@addOnSuccessListener
                }

                val details = PatientProfileDetails(
                    condition = document.getString("condition") ?: "",
                    phone = document.getString("phone") ?: "",
                    dateOfBirth = document.getString("dateOfBirth") ?: "",
                    medicalNotes = document.getString("medicalNotes") ?: "",
                    notificationsEnabled = document.getBoolean("notificationsEnabled") ?: true
                )

                onResult(details)
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    // UPDATE PATIENT PROFILE
    fun updateCurrentProfile(
        fullName: String,
        details: PatientProfileDetails,
        onResult: (Boolean, String?) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(false, "No user is currently signed in.")
            return
        }
        if (fullName.isBlank()) {
            onResult(false, "Full name cannot be empty.")
            return
        }

        val updates = mapOf(
            "fullName" to fullName.trim(),
            "condition" to details.condition.trim(),
            "phone" to details.phone.trim(),
            "dateOfBirth" to details.dateOfBirth.trim(),
            "medicalNotes" to details.medicalNotes.trim(),
            "notificationsEnabled" to details.notificationsEnabled
        )

        db.collection("users").document(uid)
            .set(updates, SetOptions.merge())
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { error ->
                onResult(false, error.localizedMessage ?: "Could not save your profile.")
            }
    }
    fun getPatients(onResult: (List<UserAccount>) -> Unit, onError: (String) -> Unit) {
        db.collection("users")
            .whereEqualTo("role", "patient")
            .get()
            .addOnSuccessListener { snap ->
                onResult(snap.documents.map {
                    UserAccount(
                        uid = it.id,
                        fullName = it.getString("fullName") ?: "",
                        email = it.getString("email") ?: "",
                        isTherapist = false
                    )
                })
            }
            .addOnFailureListener { onError(it.localizedMessage ?: "Could not load patients.") }
    }

    fun getRegisteredTherapists(onResult: (List<UserAccount>) -> Unit) {
        db.collection("users")
            .whereEqualTo("role", "physiotherapist")
            .get()
            .addOnSuccessListener { snap ->
                val list = snap.documents.mapNotNull { doc ->
                    UserAccount(
                        uid = doc.id,
                        fullName = doc.getString("fullName") ?: "",
                        email = doc.getString("email") ?: "",
                        isTherapist = true,
                        role = "physiotherapist",
                        status = doc.getString("status") ?: "active"
                    )
                }
                if (list.isNotEmpty()) {
                    onResult(list)
                } else {
                    onResult(defaultTherapists())
                }
            }
            .addOnFailureListener {
                onResult(defaultTherapists())
            }
    }

    private fun defaultTherapists() = listOf(
        UserAccount(
            uid = "therapist_jenkins_001",
            fullName = "Dr. Sarah Jenkins",
            email = "dr.jenkins@physioplus.com",
            isTherapist = true,
            role = "physiotherapist"
        )
    )
}
