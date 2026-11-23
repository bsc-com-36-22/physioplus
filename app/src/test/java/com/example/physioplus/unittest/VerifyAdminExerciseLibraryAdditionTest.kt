package com.example.physioplus.unittest

import com.example.physioplus.AdminExerciseModel
import org.junit.Assert.*
import org.junit.Test

class VerifyAdminExerciseLibraryAdditionTest {

    @Test
    fun testVerifyAdminExerciseLibraryAddition() {
        val exercises = mutableListOf(
            AdminExerciseModel(1, "Quadriceps Sets", "Tighten thigh muscle.")
        )

        val newExercise = AdminExerciseModel(2, "Heel Slides", "Slide heel towards buttocks.")
        exercises.add(newExercise)

        assertEquals("Exercise library should now contain 2 exercises", 2, exercises.size)
        assertEquals("New exercise name should be Heel Slides", "Heel Slides", exercises.last().name)
    }
}
