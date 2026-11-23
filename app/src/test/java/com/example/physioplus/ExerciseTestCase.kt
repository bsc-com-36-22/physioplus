package com.example.physioplus

import org.junit.Assert.*
import org.junit.Test

data class ExerciseModel(val id: Int, val title: String, val duration: String, val reps: String, var isCompleted: Boolean)

class ExerciseTestCase {

    @Test
    fun VerifyExerciseCompletionStateToggle() {
        val exercise = ExerciseModel(1, "Quadriceps Sets", "5 mins", "15 reps", false)
        assertFalse("Exercise should initially be marked as uncompleted", exercise.isCompleted)

        exercise.isCompleted = true
        assertTrue("Exercise should be marked as completed after user interaction", exercise.isCompleted)
    }

    @Test
    fun VerifyPatientExerciseAdherenceCalculation() {
        val exercises = listOf(
            ExerciseModel(1, "Quadriceps Sets", "5 mins", "15 reps", true),
            ExerciseModel(2, "Straight Leg Raises", "10 mins", "12 reps", true),
            ExerciseModel(3, "Heel Slides", "8 mins", "10 reps", false)
        )

        val completedCount = exercises.count { it.isCompleted }
        val totalCount = exercises.size
        val adherencePercentage = (completedCount.toFloat() / totalCount.toFloat()) * 100

        assertEquals("Completed exercise count should be 2", 2, completedCount)
        assertEquals("Total exercise count should be 3", 3, totalCount)
        assertEquals("Exercise adherence percentage should be ~66.6%", 66.66f, adherencePercentage, 0.1f)
    }
}
