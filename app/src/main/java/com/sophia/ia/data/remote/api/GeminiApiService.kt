package com.sophia.ia.data.remote.api

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null,
    val safetySettings: List<GeminiSafetySetting>? = null,
    val tools: List<GeminiTool>? = null
)

data class GeminiContent(
    val role: String, // "user" or "model"
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String? = null,
    @SerializedName("inline_data")
    val inlineData: GeminiInlineData? = null,
    @SerializedName("file_data")
    val fileData: GeminiFileData? = null
)

data class GeminiInlineData(
    @SerializedName("mime_type")
    val mimeType: String,
    val data: String // Base64 encoded
)

data class GeminiFileData(
    @SerializedName("mime_type")
    val mimeType: String,
    @SerializedName("file_uri")
    val fileUri: String
)

data class GeminiGenerationConfig(
    val temperature: Double = 0.7,
    @SerializedName("max_output_tokens")
    val maxOutputTokens: Int = 8192,
    @SerializedName("top_p")
    val topP: Double = 0.95,
    @SerializedName("top_k")
    val topK: Int = 40
)

data class GeminiSafetySetting(
    val category: String,
    val threshold: String
)

data class GeminiTool(
    @SerializedName("google_search")
    val googleSearch: GeminiGoogleSearch? = null
)

// Classe regular (não data class) pois não tem propriedades
class GeminiGoogleSearch

data class GeminiResponse(
    val candidates: List<GeminiCandidate>,
    val usageMetadata: GeminiUsageMetadata?,
    @SerializedName("groundingMetadata")
    val groundingMetadata: GeminiGroundingMetadata?
)

data class GeminiCandidate(
    val content: GeminiContent,
    @SerializedName("finish_reason")
    val finishReason: String?,
    val safetyRatings: List<GeminiSafetyRating>?
)

data class GeminiSafetyRating(
    val category: String,
    val probability: String
)

data class GeminiUsageMetadata(
    @SerializedName("prompt_token_count")
    val promptTokenCount: Int,
    @SerializedName("candidates_token_count")
    val candidatesTokenCount: Int,
    @SerializedName("total_token_count")
    val totalTokenCount: Int
)

data class GeminiGroundingMetadata(
    @SerializedName("grounding_chunks")
    val groundingChunks: List<GeminiGroundingChunk>?,
    @SerializedName("grounding_supports")
    val groundingSupports: List<GeminiGroundingSupport>?,
    @SerializedName("web_search_queries")
    val webSearchQueries: List<String>?
)

data class GeminiGroundingChunk(
    val web: GeminiWebChunk?
)

data class GeminiWebChunk(
    val uri: String,
    val title: String?
)

data class GeminiGroundingSupport(
    @SerializedName("grounding_chunk_indices")
    val groundingChunkIndices: List<Int>?,
    @SerializedName("confidence_scores")
    val confidenceScores: List<Double>?
)
