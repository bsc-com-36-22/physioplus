package com.example.physioplus.unittest

import com.example.physioplus.MessageModel
import org.junit.Assert.*
import org.junit.Test

class VerifyChatMessageTimelineAdditionTest {

    @Test
    fun testVerifyChatMessageTimelineAddition() {
        var messages = listOf(MessageModel("Patient", "Hello Doctor!", true))
        val reply = MessageModel("Dr. Sarah Jenkins", "Hello! How is your pain today?", false)

        messages = messages + reply

        assertEquals("Chat conversation should contain 2 messages", 2, messages.size)
        assertEquals("Latest message sender should be Dr. Sarah Jenkins", "Dr. Sarah Jenkins", messages.last().sender)
    }
}
