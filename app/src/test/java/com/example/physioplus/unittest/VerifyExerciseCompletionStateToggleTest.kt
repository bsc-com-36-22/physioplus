package com.example.physioplus.unittest

import com.example.physioplus.ExerciseModel
import org.junit.Assert.*
import org.junit.Test

class VerifyExerciseCompletionStateToggleTest {

    @Test
    fun testVerifyExerciseCompletionStateToggle() {
        val exercise = ExerciseModel(1, "Quadriceps Sets", "5 mins", "15 reps", false)
        assertFalse("Exercise should initially be marked as uncompleted", exercise.isCompleted)

        exercise.isCompleted = true
        assertTrue("Exercise should be marked as completed after user interaction", exercise.isCompleted)
    }
}
