package com.sophia.ia.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Entity(tableName = "messages")
@TypeConverters(MessageConverters::class)
data class Message(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val conversationId: Long,
    val content: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val modelUsed: AIModelType? = null,
    val attachments: List<Attachment> = emptyList(),
    val sources: List<WebSource> = emptyList(),
    val processingStatus: ProcessingStatus = ProcessingStatus.COMPLETED,
    val statusMessage: String? = null // "Pensando com Groq...", "Lendo PDF...", etc.
)

data class Attachment(
    val uri: String,
    val type: AttachmentType,
    val fileName: String,
    val mimeType: String,
    val size: Long
)

enum class AttachmentType {
    IMAGE,
    PDF,
    DOCUMENT,
    AUDIO,
    VIDEO,
    LOCATION
}

data class WebSource(
    val title: String,
    val url: String,
    val favicon: String? = null,
    val snippet: String? = null
)

enum class ProcessingStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    ERROR
}

class MessageConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromAttachmentList(value: List<Attachment>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toAttachmentList(value: String): List<Attachment> {
        val listType = object : TypeToken<List<Attachment>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromWebSourceList(value: List<WebSource>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toWebSourceList(value: String): List<WebSource> {
        val listType = object : TypeToken<List<WebSource>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromAIModelType(value: AIModelType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toAIModelType(value: String?): AIModelType? {
        if (value.isNullOrBlank()) return null

        val normalized = value.trim().uppercase()
        val mapped = when (normalized) {
            "GEMINI_PRO" -> AIModelType.GEMINI_FLASH
            else -> null
        }

        if (mapped != null) return mapped

        return try {
            AIModelType.valueOf(normalized)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    @TypeConverter
    fun fromProcessingStatus(value: ProcessingStatus): String {
        return value.name
    }

    @TypeConverter
    fun toProcessingStatus(value: String): ProcessingStatus {
        return ProcessingStatus.valueOf(value)
    }
}
