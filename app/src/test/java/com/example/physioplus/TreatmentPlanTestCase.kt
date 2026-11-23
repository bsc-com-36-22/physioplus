package com.example.physioplus

import org.junit.Assert.*
import org.junit.Test

data class PlanModel(
    var diagnosis: String,
    var goals: String,
    var frequency: String,
    var notes: String
)

class TreatmentPlanTestCase {

    @Test
    fun VerifyTreatmentPlanPrescriptionAndUpdates() {
        val plan = PlanModel(
            diagnosis = "Knee Sprain",
            goals = "Reduce swelling and improve knee flexion",
            frequency = "Daily home exercises + 2x weekly clinic sessions",
            notes = "Gentle patellar mobilization"
        )

        assertEquals("Initial diagnosis should match prescribed value", "Knee Sprain", plan.diagnosis)

        // Physiotherapist modifies treatment plan
        plan.diagnosis = "Post-Operative Left Knee Arthroscopy"
        plan.goals = "Achieve 120-degree flexion within 3 weeks"

        assertEquals("Updated diagnosis should reflect therapist input", "Post-Operative Left Knee Arthroscopy", plan.diagnosis)
        assertEquals("Updated goals should reflect therapist input", "Achieve 120-degree flexion within 3 weeks", plan.goals)
    }
}
