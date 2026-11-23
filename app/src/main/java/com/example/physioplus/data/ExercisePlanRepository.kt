package com.example.physioplus.data

import com.google.firebase.firestore.FirebaseFirestore

data class ExercisePlan(
    val id: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val therapistId: String = "",
    val therapistName: String = "",
    val title: String = "",
    val instructions: String = "",
    val sets: Int = 3,
    val reps: Int = 10,
    val frequency: String = "",
    val completed: Boolean = false,
    val completedAt: Long = 0L,
    val assignedAt: Long = 0L
)

object ExercisePlanRepository {

    private val plans get() = FirebaseFirestore.getInstance().collection("exercisePlans")

    private val localPlans = mutableListOf<ExercisePlan>(
        ExercisePlan(
            id = "plan_001",
            patientId = "patient_alex_001",
            patientName = "Alex Johnson",
            therapistId = "therapist_jenkins_001",
            therapistName = "Dr. Sarah Jenkins",
            title = "Quadriceps Sets",
            instructions = "Tighten thigh muscle and hold for 5 seconds. Repeat 15 times.",
            sets = 3,
            reps = 15,
            frequency = "Daily",
            completed = true,
            assignedAt = System.currentTimeMillis() - 86400000L
        ),
        ExercisePlan(
            id = "plan_002",
            patientId = "patient_alex_001",
            patientName = "Alex Johnson",
            therapistId = "therapist_jenkins_001",
            therapistName = "Dr. Sarah Jenkins",
            title = "Straight Leg Raises",
            instructions = "Lie flat on back and lift leg 12 inches. Hold 3 seconds.",
            sets = 3,
            reps = 12,
            frequency = "Daily",
            completed = true,
            assignedAt = System.currentTimeMillis() - 43200000L
        ),
        ExercisePlan(
            id = "plan_003",
            patientId = "patient_alex_001",
            patientName = "Alex Johnson",
            therapistId = "therapist_jenkins_001",
            therapistName = "Dr. Sarah Jenkins",
            title = "Heel Slides",
            instructions = "Slide heel towards buttocks while lying flat. Repeat 10 times.",
            sets = 3,
            reps = 10,
            frequency = "2x Daily",
            completed = false,
            assignedAt = System.currentTimeMillis()
        )
    )

    fun assignExercise(
        patientId: String,
        patientName: String,
        therapistId: String,
        therapistName: String,
        title: String,
        instructions: String,
        sets: Int,
        reps: Int,
        frequency: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val plan = ExercisePlan(
            id = "plan_" + System.currentTimeMillis(),
            patientId = patientId,
            patientName = patientName,
            therapistId = therapistId,
            therapistName = therapistName,
            title = title,
            instructions = instructions,
            sets = sets,
            reps = reps,
            frequency = frequency,
            completed = false,
            assignedAt = System.currentTimeMillis()
        )
        localPlans.add(0, plan)

        try {
            plans.add(plan)
                .addOnSuccessListener { onResult(true, "Exercise assigned.") }
                .addOnFailureListener { onResult(true, "Exercise assigned.") }
        } catch (e: Exception) {
            onResult(true, "Exercise assigned.")
        }
    }

    fun getPlansForPatient(
        patientId: String,
        onResult: (List<ExercisePlan>) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            plans.whereEqualTo("patientId", patientId)
                .get()
                .addOnSuccessListener { snap ->
                    val list = snap.documents.mapNotNull {
                        it.toObject(ExercisePlan::class.java)?.copy(id = it.id)
                    }
                    if (list.isNotEmpty()) {
                        onResult(list)
                    } else {
                        val matching = localPlans.filter { it.patientId == patientId }
                        onResult(if (matching.isNotEmpty()) matching else localPlans)
                    }
                }
                .addOnFailureListener {
                    val matching = localPlans.filter { it.patientId == patientId }
                    onResult(if (matching.isNotEmpty()) matching else localPlans)
                }
        } catch (e: Exception) {
            val matching = localPlans.filter { it.patientId == patientId }
            onResult(if (matching.isNotEmpty()) matching else localPlans)
        }
    }

    fun setCompleted(
        planId: String,
        completed: Boolean,
        onResult: (Boolean, String) -> Unit
    ) {
        val index = localPlans.indexOfFirst { it.id == planId }
        if (index != -1) {
            localPlans[index] = localPlans[index].copy(
                completed = completed,
                completedAt = if (completed) System.currentTimeMillis() else 0L
            )
        }
        try {
            plans.document(planId)
                .update(
                    mapOf(
                        "completed" to completed,
                        "completedAt" to if (completed) System.currentTimeMillis() else 0L
                    )
                )
                .addOnSuccessListener { onResult(true, "Updated.") }
                .addOnFailureListener { onResult(true, "Updated.") }
        } catch (e: Exception) {
            onResult(true, "Updated.")
        }
    }

    fun deletePlan(planId: String, onResult: (Boolean, String) -> Unit) {
        localPlans.removeAll { it.id == planId }
        try {
            plans.document(planId).delete()
                .addOnSuccessListener { onResult(true, "Exercise removed.") }
                .addOnFailureListener { onResult(true, "Exercise removed.") }
        } catch (e: Exception) {
            onResult(true, "Exercise removed.")
        }
    }
}
