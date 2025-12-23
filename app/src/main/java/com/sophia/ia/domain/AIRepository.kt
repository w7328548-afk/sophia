package com.sophia.ia.domain

import android.util.Base64
import com.sophia.ia.data.model.*
import com.sophia.ia.data.remote.RetrofitClient
import com.sophia.ia.data.remote.api.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AIRepository {

    private val groqApi = RetrofitClient.groqApi
    private val geminiApi = RetrofitClient.geminiApi
    private val claudeApi = RetrofitClient.claudeApi

    private fun extractUrls(text: String): List<String> {
        return Regex("https?://\\S+")
            .findAll(text)
            .map { it.value.trim().trimEnd('.', ',', ')', ']', '"', '\'') }
            .distinct()
            .toList()
    }

    private fun isBrowsableSourceUrl(url: String): Boolean {
        val normalized = url.trim()
        if (!normalized.startsWith("http://") && !normalized.startsWith("https://")) return false
        if (normalized.startsWith("https://cloud.google.com/grounding-api-redirect")) return false
        return true
    }

    suspend fun fetchWebSearchContext(
        apiKey: String,
        query: String
    ): Result<WebSearchContext> = withContext(Dispatchers.IO) {
        try {
            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(
                        role = "user",
                        parts = listOf(
                            GeminiPart(
                                text = "Use a ferramenta Google Search para pesquisar na web informações atuais sobre: \"$query\". " +
                                    "Responda em português com um resumo curto e objetivo, com fatos verificáveis. " +
                                    "Inclua no final uma seção 'Fontes:' com URLs completas."
                            )
                        )
                    )
                ),
                tools = listOf(
                    GeminiTool(
                        googleSearch = GeminiGoogleSearch()
                    )
                )
            )

            val response = geminiApi.generateContent(
                model = "gemini-2.5-flash",
                apiKey = apiKey,
                request = request
            )

            val contextText = response.candidates.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                .orEmpty()

            val sourcesFromMetadata = response.groundingMetadata?.groundingChunks?.mapNotNull { chunk ->
                chunk.web?.let { web ->
                    WebSource(
                        title = web.title ?: "",
                        url = web.uri
                    )
                }
            } ?: emptyList()

            val urlsFromText = extractUrls(contextText)
                .filter { isBrowsableSourceUrl(it) }
                .take(5)

            val sources = if (urlsFromText.isNotEmpty()) {
                urlsFromText.map { url ->
                    WebSource(title = url, url = url)
                }
            } else {
                sourcesFromMetadata
                    .filter { isBrowsableSourceUrl(it.url) }
                    .take(5)
            }

            Result.success(
                WebSearchContext(
                    contextText = contextText,
                    sources = sources
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun formatWebContextForSystemPrompt(web: WebSearchContext): String {
        val sourcesText = if (web.sources.isEmpty()) {
            ""
        } else {
            web.sources.joinToString(separator = "\n") { source ->
                val title = source.title.ifBlank { source.url }
                "- $title (${source.url})"
            }
        }

        return buildString {
            append("Contexto de pesquisa na web (informações atuais):\n")
            append(web.contextText.trim())
            if (sourcesText.isNotBlank()) {
                append("\n\nFontes:\n")
                append(sourcesText)
            }
            append("\n\nUse esse contexto para responder. Se algo não estiver no contexto, deixe claro a incerteza.")
        }
    }

    /**
     * Envia mensagem para o modelo Groq
     */
    suspend fun sendToGroq(
        apiKey: String,
        messages: List<Message>,
        webSearchContext: WebSearchContext? = null,
        imageContext: String? = null,
        documentContext: String? = null
    ): Result<AIResponse> = withContext(Dispatchers.IO) {
        try {
            val groqMessages = mutableListOf<GroqMessage>()

            // Adiciona contexto de documentos se houver
            documentContext?.let { context ->
                groqMessages.add(
                    GroqMessage(
                        role = "system",
                        content = context
                    )
                )
            }

            // Adiciona contexto de imagem se houver
            imageContext?.let { context ->
                groqMessages.add(
                    GroqMessage(
                        role = "system",
                        content = "Contexto visual (análise da imagem fornecida):\n$context\n\nUse esse contexto para responder às perguntas sobre a imagem."
                    )
                )
            }

            // Adiciona contexto de pesquisa web se houver
            webSearchContext?.let {
                val systemPrompt = formatWebContextForSystemPrompt(it)
                groqMessages.add(
                    GroqMessage(
                        role = "system",
                        content = systemPrompt
                    )
                )
            }

            groqMessages.addAll(
                messages.map { msg ->
                GroqMessage(
                    role = if (msg.isFromUser) "user" else "assistant",
                    content = msg.content
                )
            }
            )

            // Valida que há pelo menos uma mensagem
            if (groqMessages.isEmpty()) {
                return@withContext Result.failure(Exception("Nenhuma mensagem para enviar"))
            }

            val request = GroqChatRequest(
                messages = groqMessages
            )

            val response = groqApi.createChatCompletion(
                authorization = "Bearer $apiKey",
                request = request
            )

            val content = response.choices.firstOrNull()?.message?.content
                ?: return@withContext Result.failure(Exception("Resposta vazia do Groq"))

            Result.success(
                AIResponse(
                    content = content,
                    sources = webSearchContext?.sources ?: emptyList(),
                    modelUsed = AIModelType.GROQ_LLAMA_70B,
                    tokensUsed = response.usage?.totalTokens ?: 0
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Analisa imagem com Gemini e retorna descrição para usar como contexto
     */
    suspend fun analyzeImageWithGemini(
        apiKey: String,
        userMessage: String,
        attachments: List<Attachment>,
        fileProcessor: FileProcessor?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (attachments.isEmpty() || fileProcessor == null) {
                return@withContext Result.failure(Exception("Nenhuma imagem para analisar"))
            }

            val parts = mutableListOf<GeminiPart>()
            
            // Adiciona o prompt de análise
            parts.add(
                GeminiPart(
                    text = "Descreva detalhadamente o que você vê nesta imagem. " +
                        "Sua descrição será usada como contexto para responder: \"$userMessage\""
                )
            )

            // Adiciona as imagens
            attachments.filter { it.type == AttachmentType.IMAGE }.forEach { attachment ->
                val uri = android.net.Uri.parse(attachment.uri)
                val processedFile = fileProcessor.processFile(uri, attachment.mimeType).getOrNull()
                if (processedFile?.type == ProcessedFileType.IMAGE) {
                    parts.add(
                        GeminiPart(
                            inlineData = GeminiInlineData(
                                mimeType = attachment.mimeType,
                                data = processedFile.content
                            )
                        )
                    )
                }
            }

            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(
                        role = "user",
                        parts = parts
                    )
                )
            )

            val response = geminiApi.generateContent(
                model = "gemini-2.5-flash",
                apiKey = apiKey,
                request = request
            )

            val description = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: return@withContext Result.failure(Exception("Falha ao analisar imagem"))

            Result.success(description)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Envia mensagem para o Gemini
     */
    suspend fun sendToGemini(
        apiKey: String,
        messages: List<Message>,
        attachments: List<Attachment> = emptyList(),
        enableWebSearch: Boolean = false,
        fileProcessor: FileProcessor? = null
    ): Result<AIResponse> = withContext(Dispatchers.IO) {
        try {
            val contents = mutableListOf<GeminiContent>()

            // Converte histórico de mensagens
            messages.forEach { msg ->
                val parts = mutableListOf<GeminiPart>()
                parts.add(GeminiPart(text = msg.content))

                // Adiciona anexos da mensagem se houver
                msg.attachments.forEach { attachment ->
                    if (fileProcessor != null) {
                        val uri = android.net.Uri.parse(attachment.uri)
                        val processedFile = fileProcessor.processFile(uri, attachment.mimeType).getOrNull()

                        when (attachment.type) {
                            AttachmentType.IMAGE -> {
                                if (processedFile?.type == ProcessedFileType.IMAGE) {
                                    parts.add(
                                        GeminiPart(
                                            inlineData = GeminiInlineData(
                                                mimeType = attachment.mimeType,
                                                data = processedFile.content
                                            )
                                        )
                                    )
                                }
                            }
                            AttachmentType.PDF, AttachmentType.DOCUMENT -> {
                                // Adiciona texto extraído como contexto
                                if (processedFile != null && processedFile.content.isNotBlank()) {
                                    val docContext = buildDocumentContext(attachment.fileName, processedFile)
                                    parts.add(0, GeminiPart(text = docContext))
                                }
                            }
                            else -> {} // Outros tipos não suportados ainda
                        }
                    }
                }

                contents.add(
                    GeminiContent(
                        role = if (msg.isFromUser) "user" else "model",
                        parts = parts
                    )
                )
            }

            // Adiciona anexos da mensagem atual à última mensagem do usuário
            if (attachments.isNotEmpty() && contents.isNotEmpty() && fileProcessor != null) {
                val lastUserIndex = contents.indexOfLast { it.role == "user" }
                if (lastUserIndex >= 0) {
                    val lastUserContent = contents[lastUserIndex]
                    val updatedParts = lastUserContent.parts.toMutableList()
                    attachments.forEach { attachment ->
                        val uri = android.net.Uri.parse(attachment.uri)
                        val processedFile = fileProcessor.processFile(uri, attachment.mimeType).getOrNull()

                        when (attachment.type) {
                            AttachmentType.IMAGE -> {
                                if (processedFile?.type == ProcessedFileType.IMAGE) {
                                    updatedParts.add(
                                        GeminiPart(
                                            inlineData = GeminiInlineData(
                                                mimeType = attachment.mimeType,
                                                data = processedFile.content
                                            )
                                        )
                                    )
                                }
                            }
                            AttachmentType.PDF, AttachmentType.DOCUMENT -> {
                                // Adiciona texto extraído como contexto
                                if (processedFile != null && processedFile.content.isNotBlank()) {
                                    val docContext = buildDocumentContext(attachment.fileName, processedFile)
                                    updatedParts.add(0, GeminiPart(text = docContext))
                                }
                            }
                            else -> {} // Outros tipos não suportados ainda
                        }
                    }
                    contents[lastUserIndex] = lastUserContent.copy(parts = updatedParts)
                }
            }

            // Valida que há pelo menos uma mensagem
            if (contents.isEmpty()) {
                return@withContext Result.failure(Exception("Nenhuma mensagem para enviar"))
            }

            // Usa apenas Gemini 2.5 Flash (estável e gratuito)
            val model = "gemini-2.5-flash"

            // Google Search tool com a estrutura correta (nova API)
            val tools = if (enableWebSearch) {
                listOf(
                    GeminiTool(
                        googleSearch = GeminiGoogleSearch()
                    )
                )
            } else null

            val request = GeminiRequest(
                contents = contents,
                tools = tools
            )

            val response = geminiApi.generateContent(
                model = model,
                apiKey = apiKey,
                request = request
            )

            val content = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: return@withContext Result.failure(Exception("Resposta vazia do Gemini"))

            val sourcesFromMetadata = response.groundingMetadata?.groundingChunks?.mapNotNull { chunk ->
                chunk.web?.let { web ->
                    WebSource(
                        title = web.title ?: "",
                        url = web.uri
                    )
                }
            } ?: emptyList()

            val urlsFromText = extractUrls(content)
                .filter { isBrowsableSourceUrl(it) }
                .take(5)

            val sources = if (urlsFromText.isNotEmpty()) {
                urlsFromText.map { url ->
                    WebSource(title = url, url = url)
                }
            } else {
                sourcesFromMetadata
                    .filter { isBrowsableSourceUrl(it.url) }
                    .take(5)
            }

            Result.success(
                AIResponse(
                    content = content,
                    sources = sources,
                    modelUsed = AIModelType.GEMINI_FLASH,
                    tokensUsed = response.usageMetadata?.totalTokenCount ?: 0
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Constrói contexto formatado para documentos
     */
    private fun buildDocumentContext(fileName: String, processedFile: ProcessedFile): String {
        val metadata = processedFile.metadata
        val header = when (processedFile.type) {
            ProcessedFileType.PDF -> {
                val pages = metadata["processedPages"] ?: metadata["totalPages"] ?: "?"
                val title = metadata["title"]?.let { " - $it" } ?: ""
                "[Conteúdo do PDF: $fileName$title ($pages páginas)]"
            }
            ProcessedFileType.DOCUMENT -> {
                "[Conteúdo do documento: $fileName]"
            }
            ProcessedFileType.TEXT -> {
                "[Conteúdo do arquivo de texto: $fileName]"
            }
            else -> "[Conteúdo do arquivo: $fileName]"
        }

        return "$header\n\n${processedFile.content}\n\n[Fim do arquivo]\n\n"
    }

    /**
     * Envia mensagem para Claude
     */
    suspend fun sendToClaude(
        apiKey: String,
        messages: List<Message>,
        attachments: List<Attachment> = emptyList(),
        useOpus: Boolean = false,
        webSearchContext: WebSearchContext? = null,
        fileProcessor: FileProcessor? = null
    ): Result<AIResponse> = withContext(Dispatchers.IO) {
        try {
            val claudeMessages = mutableListOf<ClaudeMessage>()

            messages.forEach { msg ->
                if (!msg.isFromUser) {
                    // Mensagem do assistente
                    claudeMessages.add(
                        ClaudeMessage(
                            role = "assistant",
                            content = listOf(ClaudeContent(type = "text", text = msg.content))
                        )
                    )
                } else {
                    // Mensagem do usuário
                    val contents = mutableListOf<ClaudeContent>()

                    // Adiciona documentos como texto primeiro (contexto)
                    msg.attachments.filter {
                        it.type == AttachmentType.PDF || it.type == AttachmentType.DOCUMENT
                    }.forEach { attachment ->
                        if (fileProcessor != null) {
                            val uri = android.net.Uri.parse(attachment.uri)
                            val processedFile = fileProcessor.processFile(uri, attachment.mimeType).getOrNull()
                            if (processedFile != null && processedFile.content.isNotBlank()) {
                                val docContext = buildDocumentContext(attachment.fileName, processedFile)
                                contents.add(ClaudeContent(type = "text", text = docContext))
                            }
                        }
                    }

                    // Adiciona mensagem do usuário
                    contents.add(ClaudeContent(type = "text", text = msg.content))

                    // Adiciona imagens da mensagem atual se houver
                    msg.attachments.filter { it.type == AttachmentType.IMAGE }.forEach { attachment ->
                        if (fileProcessor != null) {
                            val uri = android.net.Uri.parse(attachment.uri)
                            val processedFile = fileProcessor.processFile(uri, attachment.mimeType).getOrNull()
                            if (processedFile?.type == ProcessedFileType.IMAGE) {
                                contents.add(
                                    ClaudeContent(
                                        type = "image",
                                        source = ClaudeImageSource(
                                            mediaType = attachment.mimeType,
                                            data = processedFile.content
                                        )
                                    )
                                )
                            }
                        }
                    }

                    claudeMessages.add(
                        ClaudeMessage(
                            role = "user",
                            content = contents
                        )
                    )
                }
            }

            // Adiciona anexos da mensagem atual à última mensagem do usuário
            if (attachments.isNotEmpty() && claudeMessages.isNotEmpty() && fileProcessor != null) {
                val lastUserMessageIndex = claudeMessages.indexOfLast { it.role == "user" }
                if (lastUserMessageIndex >= 0) {
                    val lastUserMessage = claudeMessages[lastUserMessageIndex]
                    val updatedContents = lastUserMessage.content.toMutableList()

                    // Adiciona documentos como contexto
                    attachments.filter {
                        it.type == AttachmentType.PDF || it.type == AttachmentType.DOCUMENT
                    }.forEach { attachment ->
                        val uri = android.net.Uri.parse(attachment.uri)
                        val processedFile = fileProcessor.processFile(uri, attachment.mimeType).getOrNull()
                        if (processedFile != null && processedFile.content.isNotBlank()) {
                            val docContext = buildDocumentContext(attachment.fileName, processedFile)
                            // Adiciona no início para dar contexto antes da pergunta
                            updatedContents.add(0, ClaudeContent(type = "text", text = docContext))
                        }
                    }

                    // Adiciona imagens
                    attachments.filter { it.type == AttachmentType.IMAGE }.forEach { attachment ->
                        val uri = android.net.Uri.parse(attachment.uri)
                        val processedFile = fileProcessor.processFile(uri, attachment.mimeType).getOrNull()
                        if (processedFile?.type == ProcessedFileType.IMAGE) {
                            updatedContents.add(
                                ClaudeContent(
                                    type = "image",
                                    source = ClaudeImageSource(
                                        mediaType = attachment.mimeType,
                                        data = processedFile.content
                                    )
                                )
                            )
                        }
                    }

                    claudeMessages[lastUserMessageIndex] = lastUserMessage.copy(content = updatedContents)
                }
            }

            // Valida que há pelo menos uma mensagem
            if (claudeMessages.isEmpty()) {
                return@withContext Result.failure(Exception("Nenhuma mensagem para enviar"))
            }

            // Usa Sonnet 4.5 ou Opus 4.5 (modelos mais recentes)
            val model = if (useOpus) "claude-opus-4-5-20251101" else "claude-sonnet-4-5-20250929"

            val systemPrompt = webSearchContext?.let { formatWebContextForSystemPrompt(it) }

            val request = ClaudeRequest(
                model = model,
                messages = claudeMessages,
                system = systemPrompt
            )

            val response = claudeApi.createMessage(
                apiKey = apiKey,
                request = request
            )

            val content = response.content.firstOrNull()?.text
                ?: return@withContext Result.failure(Exception("Resposta vazia do Claude"))

            Result.success(
                AIResponse(
                    content = content,
                    sources = webSearchContext?.sources ?: emptyList(),
                    modelUsed = if (useOpus) AIModelType.CLAUDE_OPUS else AIModelType.CLAUDE_SONNET,
                    tokensUsed = response.usage.inputTokens + response.usage.outputTokens
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

data class AIResponse(
    val content: String,
    val sources: List<WebSource>,
    val modelUsed: AIModelType,
    val tokensUsed: Int
)

data class WebSearchContext(
    val contextText: String,
    val sources: List<WebSource>
)
