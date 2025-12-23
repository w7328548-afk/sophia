package com.sophia.ia.data.remote

import com.sophia.ia.data.remote.api.ClaudeApiService
import com.sophia.ia.data.remote.api.GeminiApiService
import com.sophia.ia.data.remote.api.GroqApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val GROQ_BASE_URL = "https://api.groq.com/"
    private const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/"
    private const val CLAUDE_BASE_URL = "https://api.anthropic.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private fun createRetrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val groqApi: GroqApiService by lazy {
        createRetrofit(GROQ_BASE_URL).create(GroqApiService::class.java)
    }

    val geminiApi: GeminiApiService by lazy {
        createRetrofit(GEMINI_BASE_URL).create(GeminiApiService::class.java)
    }

    val claudeApi: ClaudeApiService by lazy {
        createRetrofit(CLAUDE_BASE_URL).create(ClaudeApiService::class.java)
    }
}
