package com.sophia.ia.data.model

enum class AIModelType {
    GROQ_LLAMA_70B,
    GEMINI_FLASH,
    CLAUDE_SONNET,
    CLAUDE_OPUS
}

data class AIModel(
    val type: AIModelType,
    val displayName: String,
    val shortName: String,
    val icon: String, // "G", "Gem", "C"
    val costPerToken: Double,
    val speedRating: Int, // 1-5, 5 being fastest
    val intelligenceRating: Int, // 1-5, 5 being smartest
    val supportsVision: Boolean,
    val supportsFiles: Boolean,
    val supportsWebSearch: Boolean,
    val maxTokens: Int
) {
    companion object {
        val GROQ_LLAMA = AIModel(
            type = AIModelType.GROQ_LLAMA_70B,
            displayName = "Groq Llama 3.3 70B",
            shortName = "Groq",
            icon = "G",
            costPerToken = 0.0, // Free tier
            speedRating = 5,
            intelligenceRating = 4,
            supportsVision = true,
            supportsFiles = false,
            supportsWebSearch = true,
            maxTokens = 8000
        )

        val GEMINI_FLASH = AIModel(
            type = AIModelType.GEMINI_FLASH,
            displayName = "Gemini 2.5 Flash",
            shortName = "Gemini",
            icon = "Gem",
            costPerToken = 0.0, // Free tier
            speedRating = 5,
            intelligenceRating = 4,
            supportsVision = true,
            supportsFiles = true,
            supportsWebSearch = true,
            maxTokens = 1048576 // 1M context window
        )

        val CLAUDE_SONNET = AIModel(
            type = AIModelType.CLAUDE_SONNET,
            displayName = "Claude Sonnet 4.5",
            shortName = "Sonnet",
            icon = "C",
            costPerToken = 0.003,
            speedRating = 4,
            intelligenceRating = 5,
            supportsVision = true,
            supportsFiles = true,
            supportsWebSearch = false,
            maxTokens = 200000
        )

        val CLAUDE_OPUS = AIModel(
            type = AIModelType.CLAUDE_OPUS,
            displayName = "Claude Opus 4.5",
            shortName = "Opus",
            icon = "C",
            costPerToken = 0.005, // $5 per million input tokens
            speedRating = 3,
            intelligenceRating = 5,
            supportsVision = true,
            supportsFiles = true,
            supportsWebSearch = false,
            maxTokens = 200000
        )

        fun getDefaultModel(): AIModel = GROQ_LLAMA

        fun getAllModels(): List<AIModel> = listOf(
            GROQ_LLAMA,
            GEMINI_FLASH,
            CLAUDE_SONNET,
            CLAUDE_OPUS
        )
    }
}
