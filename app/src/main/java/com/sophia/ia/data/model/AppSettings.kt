package com.sophia.ia.data.model

data class AppSettings(
    val groqApiKey: String = "",
    val geminiApiKey: String = "",
    val claudeApiKey: String = "",
    val economyModeEnabled: Boolean = true,
    val defaultDailyModel: AIModelType = AIModelType.GROQ_LLAMA_70B,
    val manualModelSelection: AIModelType? = null, // Força um modelo específico para testes
    val termuxIntegrationEnabled: Boolean = false,
    val isDarkMode: Boolean = false, // Auto-detect from system
    val fontSize: FontSize = FontSize.MEDIUM,
    val enableNotifications: Boolean = true,
    val enableWebSearch: Boolean = true
)

enum class FontSize {
    SMALL,
    MEDIUM,
    LARGE
}
