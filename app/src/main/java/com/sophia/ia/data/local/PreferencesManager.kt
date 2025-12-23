package com.sophia.ia.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.sophia.ia.data.model.AIModelType
import com.sophia.ia.data.model.AppSettings
import com.sophia.ia.data.model.FontSize
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesManager(private val context: Context) {

    companion object {
        private val GROQ_API_KEY = stringPreferencesKey("groq_api_key")
        private val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
        private val CLAUDE_API_KEY = stringPreferencesKey("claude_api_key")
        private val ECONOMY_MODE = booleanPreferencesKey("economy_mode")
        private val DEFAULT_MODEL = stringPreferencesKey("default_model")
        private val MANUAL_MODEL_SELECTION = stringPreferencesKey("manual_model_selection")
        private val TERMUX_INTEGRATION = booleanPreferencesKey("termux_integration")
        private val DARK_MODE = booleanPreferencesKey("dark_mode")
        private val FONT_SIZE = stringPreferencesKey("font_size")
        private val ENABLE_NOTIFICATIONS = booleanPreferencesKey("enable_notifications")
        private val ENABLE_WEB_SEARCH = booleanPreferencesKey("enable_web_search")
        private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { preferences ->
        AppSettings(
            groqApiKey = preferences[GROQ_API_KEY] ?: "",
            geminiApiKey = preferences[GEMINI_API_KEY] ?: "",
            claudeApiKey = preferences[CLAUDE_API_KEY] ?: "",
            economyModeEnabled = preferences[ECONOMY_MODE] ?: true,
            defaultDailyModel = preferences[DEFAULT_MODEL]?.let {
                AIModelType.valueOf(it)
            } ?: AIModelType.GROQ_LLAMA_70B,
            manualModelSelection = preferences[MANUAL_MODEL_SELECTION]?.let {
                AIModelType.valueOf(it)
            },
            termuxIntegrationEnabled = preferences[TERMUX_INTEGRATION] ?: false,
            isDarkMode = preferences[DARK_MODE] ?: false,
            fontSize = preferences[FONT_SIZE]?.let {
                FontSize.valueOf(it)
            } ?: FontSize.MEDIUM,
            enableNotifications = preferences[ENABLE_NOTIFICATIONS] ?: true,
            enableWebSearch = preferences[ENABLE_WEB_SEARCH] ?: true
        )
    }

    val onboardingCompletedFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[ONBOARDING_COMPLETED] ?: false
    }

    suspend fun updateSettings(settings: AppSettings) {
        context.dataStore.edit { preferences ->
            preferences[GROQ_API_KEY] = settings.groqApiKey
            preferences[GEMINI_API_KEY] = settings.geminiApiKey
            preferences[CLAUDE_API_KEY] = settings.claudeApiKey
            preferences[ECONOMY_MODE] = settings.economyModeEnabled
            preferences[DEFAULT_MODEL] = settings.defaultDailyModel.name
            if (settings.manualModelSelection != null) {
                preferences[MANUAL_MODEL_SELECTION] = settings.manualModelSelection.name
            } else {
                preferences.remove(MANUAL_MODEL_SELECTION)
            }
            preferences[TERMUX_INTEGRATION] = settings.termuxIntegrationEnabled
            preferences[DARK_MODE] = settings.isDarkMode
            preferences[FONT_SIZE] = settings.fontSize.name
            preferences[ENABLE_NOTIFICATIONS] = settings.enableNotifications
            preferences[ENABLE_WEB_SEARCH] = settings.enableWebSearch
        }
    }

    suspend fun updateApiKey(provider: String, apiKey: String) {
        context.dataStore.edit { preferences ->
            when (provider.lowercase()) {
                "groq" -> preferences[GROQ_API_KEY] = apiKey
                "gemini" -> preferences[GEMINI_API_KEY] = apiKey
                "claude" -> preferences[CLAUDE_API_KEY] = apiKey
            }
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun toggleEconomyMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ECONOMY_MODE] = enabled
        }
    }
}
