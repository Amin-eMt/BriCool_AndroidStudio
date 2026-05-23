package com.example.bricool.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bricool.ui.ChatMessage

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val isUser: Boolean,
    val imageUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun toChatMessage() = ChatMessage(
        text = text,
        isUser = isUser,
        imageUri = imageUri
    )

    companion object {
        fun fromChatMessage(message: ChatMessage) = ChatMessageEntity(
            text = message.text,
            isUser = message.isUser,
            imageUri = message.imageUri
        )
    }
}
