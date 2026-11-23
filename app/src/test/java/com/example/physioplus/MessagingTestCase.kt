package com.example.physioplus

import org.junit.Assert.*
import org.junit.Test

data class MessageModel(val sender: String, val messageText: String, val isMe: Boolean)

class MessagingTestCase {

    @Test
    fun VerifyNonEmptyMessageValidation() {
        val messageText = "Hi Dr. Jenkins, my knee stiffness has improved."
        val isValid = messageText.isNotBlank()

        assertTrue("Non-empty message text must be valid for sending", isValid)
    }

    @Test
    fun VerifyEmptyMessageRejection() {
        val emptyMessage = "   "
        val isInvalid = emptyMessage.isBlank()

        assertTrue("Empty or blank message text must be rejected", isInvalid)
    }

    @Test
    fun VerifyChatMessageTimelineAddition() {
        var messages = listOf(MessageModel("Patient", "Hello Doctor!", true))
        val reply = MessageModel("Dr. Sarah Jenkins", "Hello! How is your pain today?", false)

        messages = messages + reply

        assertEquals("Chat conversation should contain 2 messages", 2, messages.size)
        assertEquals("Latest message sender should be Dr. Sarah Jenkins", "Dr. Sarah Jenkins", messages.last().sender)
    }
}
