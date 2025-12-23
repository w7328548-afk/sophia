package com.sophia.ia.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversations")
data class Conversation(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val category: ConversationCategory = ConversationCategory.PERSONAL,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false,
    val forceClaudeMode: Boolean = false // Força uso de Claude para esta conversa
)

enum class ConversationCategory {
    PERSONAL,
    WORK,
    STUDY,
    OTHER
}

data class ConversationWithMessages(
    val conversation: Conversation,
    val messages: List<Message>
)
