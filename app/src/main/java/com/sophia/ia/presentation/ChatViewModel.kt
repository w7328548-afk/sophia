package com.sophia.ia.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sophia.ia.data.local.AppDatabase
import com.sophia.ia.data.local.PreferencesManager
import com.sophia.ia.data.model.*
import com.sophia.ia.domain.AIRepository
import com.sophia.ia.domain.FileProcessor
import com.sophia.ia.domain.ModelSelector
import com.sophia.ia.domain.TermuxApiManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.runBlocking

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val messageDao = database.messageDao()
    private val conversationDao = database.conversationDao()
    private val preferencesManager = PreferencesManager(application)
    private val aiRepository = AIRepository()
    private val modelSelector = ModelSelector()
    val fileProcessor = FileProcessor(application) // Público para ser acessado pelo ChatScreen
    private val termuxApiManager = TermuxApiManager(application) // Gerenciador Termux API

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    val settings = preferencesManager.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    // Job para controlar o carregamento de mensagens
    private var loadMessagesJob: Job? = null

    init {
        loadConversations()
    }

    private fun loadConversations() {
        viewModelScope.launch {
            conversationDao.getAllConversations().collect { conversations ->
                val currentState = _uiState.value
                _uiState.update { it.copy(conversations = conversations) }

                // NÃO seleciona automaticamente ao abrir o app
                // Apenas verifica se a conversa atual ainda existe
                if (currentState.currentConversationId != null) {
                    val currentExists = conversations.any { it.id == currentState.currentConversationId }
                    
                    if (!currentExists) {
                        // Conversa atual foi deletada - limpa o estado
                        _uiState.update {
                            it.copy(
                                currentConversationId = null,
                                messages = emptyList()
                            )
                        }
                    }
                }
            }
        }
    }

    fun selectConversation(conversationId: Long) {
        // Cancela qualquer carregamento anterior
        loadMessagesJob?.cancel()
        
        // Atualiza o ID imediatamente
        _uiState.update { it.copy(currentConversationId = conversationId) }

        // Inicia novo carregamento
        loadMessagesJob = viewModelScope.launch {
            try {
                messageDao.getMessagesForConversation(conversationId).collect { messages ->
                    // Só atualiza se ainda está na mesma conversa
                    if (_uiState.value.currentConversationId == conversationId) {
                        _uiState.update { it.copy(messages = messages) }
                    }
                }
            } catch (e: Exception) {
                // Se erro, limpa apenas se ainda está tentando carregar esta conversa
                if (_uiState.value.currentConversationId == conversationId) {
                    _uiState.update { it.copy(messages = emptyList()) }
                }
            }
        }
    }

    fun createNewConversation(title: String = "Nova Conversa") {
        viewModelScope.launch {
            val conversation = Conversation(title = title)
            val id = conversationDao.insertConversation(conversation)
            selectConversation(id)
        }
    }

    fun sendMessage(content: String) {
        val currentAttachments = _uiState.value.attachments // Captura ANTES de limpar
        if (content.isBlank() && currentAttachments.isEmpty()) return

        viewModelScope.launch {
            // 🦸 SUPER PODER: Detecta comandos Termux antes de enviar para IA
            val termuxCommand = TermuxCommand.detectFromMessage(content)
            if (termuxCommand != null) {
                handleTermuxCommand(content, termuxCommand)
                return@launch
            }
            // Obtém ou cria conversa
            val conversationId = _uiState.value.currentConversationId ?: run {
                // Cria nova conversa com título baseado na primeira mensagem
                val title = if (content.length > 30) {
                    content.take(30) + "..."
                } else {
                    content.ifBlank { "Nova Conversa" }
                }
                
                val newConversation = Conversation(title = title)
                val id = conversationDao.insertConversation(newConversation)
                
                // Seleciona a nova conversa
                selectConversation(id)
                id
            }

            // Cria mensagem do usuário
            val userMessage = Message(
                conversationId = conversationId,
                content = content,
                isFromUser = true,
                attachments = currentAttachments // Usa a variável local
            )

            messageDao.insertMessage(userMessage)
            
            // Limpa o estado da UI para novos inputs
            _uiState.update { it.copy(inputText = "", attachments = emptyList()) }

            // Atualiza timestamp da conversa
            conversationDao.updateConversationTimestamp(conversationId, System.currentTimeMillis())

            // Processa resposta da IA usando a variável local preservada
            processAIResponse(conversationId, content, currentAttachments)
        }
    }

    private suspend fun processAIResponse(
        conversationId: Long,
        userMessage: String,
        attachments: List<Attachment>
    ) {
        try {
            val currentSettings = settings.value
            val conversation = conversationDao.getConversationById(conversationId)

            // Log para debug
            android.util.Log.d("Sophia", "=== INICIANDO PROCESSAMENTO ===")
            android.util.Log.d("Sophia", "Mensagem: $userMessage")
            android.util.Log.d("Sophia", "Anexos: ${attachments.size} (Imagens: ${attachments.count { it.type == AttachmentType.IMAGE }})")
            android.util.Log.d("Sophia", "Claude Key: ${if (currentSettings.claudeApiKey.isNotBlank()) "CONFIGURADA" else "NÃO CONFIGURADA"}")
            android.util.Log.d("Sophia", "Gemini Key: ${if (currentSettings.geminiApiKey.isNotBlank()) "CONFIGURADA" else "NÃO CONFIGURADA"}")
            android.util.Log.d("Sophia", "Groq Key: ${if (currentSettings.groqApiKey.isNotBlank()) "CONFIGURADA" else "NÃO CONFIGURADA"}")

            // Seleciona o modelo apropriado
            val selectedModel = modelSelector.selectModel(
                userMessage = userMessage,
                attachments = attachments,
                settings = currentSettings,
                forceClaudeMode = conversation?.forceClaudeMode ?: false
            )

            android.util.Log.d("Sophia", "Modelo SELECIONADO pelo ModelSelector: ${selectedModel.type.name}")

            // VALIDA SE A API KEY DO MODELO SELECIONADO ESTÁ CONFIGURADA
            val finalModel = when (selectedModel.type) {
                AIModelType.CLAUDE_SONNET, AIModelType.CLAUDE_OPUS -> {
                    if (currentSettings.claudeApiKey.isBlank()) {
                        // Claude não configurado, tenta Gemini (também tem visão)
                        if (currentSettings.geminiApiKey.isNotBlank()) {
                            android.util.Log.w("Sophia", "⚠️ Claude não configurado. Usando Gemini Flash com visão.")
                            AIModel.GEMINI_FLASH
                        } else {
                            // Fallback para Groq (não terá visão)
                            android.util.Log.w("Sophia", "❌ Claude e Gemini não configurados. Usando Groq (SEM VISÃO).")
                            AIModel.GROQ_LLAMA
                        }
                    } else {
                        android.util.Log.d("Sophia", "✅ Usando Claude Sonnet conforme selecionado")
                        selectedModel
                    }
                }
                AIModelType.GEMINI_FLASH -> {
                    if (currentSettings.geminiApiKey.isBlank()) {
                        // Gemini não configurado, tenta Groq
                        if (currentSettings.groqApiKey.isNotBlank()) {
                            android.util.Log.w("Sophia", "Gemini não configurado. Usando Groq.")
                            AIModel.GROQ_LLAMA
                        } else {
                            selectedModel // Vai falhar, mas mantém consistência
                        }
                    } else {
                        android.util.Log.d("Sophia", "✅ Usando Gemini conforme selecionado")
                        selectedModel
                    }
                }
                AIModelType.GROQ_LLAMA_70B -> {
                    if (currentSettings.groqApiKey.isBlank()) {
                        // Groq não configurado, tenta Gemini
                        if (currentSettings.geminiApiKey.isNotBlank()) {
                            android.util.Log.w("Sophia", "Groq não configurado. Usando Gemini.")
                            AIModel.GEMINI_FLASH
                        } else {
                            selectedModel
                        }
                    } else {
                        android.util.Log.d("Sophia", "✅ Usando Groq conforme selecionado")
                        selectedModel
                    }
                }
            }

            android.util.Log.d("Sophia", "Modelo FINAL que será usado: ${finalModel.type.name}")
            android.util.Log.d("Sophia", "=================================")


            val webSearchEnabled = currentSettings.enableWebSearch &&
                currentSettings.geminiApiKey.isNotBlank()

            val shouldDoWebSearchNow = webSearchEnabled &&
                modelSelector.needsWebSearch(userMessage)

            val geminiShouldUseWebSearchTool = webSearchEnabled

            val showWebSearchStatus = when (finalModel.type) {
                AIModelType.GEMINI_FLASH -> geminiShouldUseWebSearchTool
                else -> shouldDoWebSearchNow
            }

            // Cria mensagem de processamento
            val processingMessage = Message(
                conversationId = conversationId,
                content = "",
                isFromUser = false,
                processingStatus = ProcessingStatus.PROCESSING,
                statusMessage = getProcessingMessage(finalModel, attachments, showWebSearchStatus),
                modelUsed = finalModel.type
            )

            val processingMessageId = messageDao.insertMessage(processingMessage)

            val webSearchContext = if (shouldDoWebSearchNow && finalModel.type != AIModelType.GEMINI_FLASH) {
                val result = aiRepository.fetchWebSearchContext(
                    apiKey = currentSettings.geminiApiKey,
                    query = userMessage
                )

                result.getOrNull() ?: run {
                    messageDao.updateMessage(
                        processingMessage.copy(
                            id = processingMessageId,
                            statusMessage = "Falha na pesquisa web. Respondendo sem fontes..."
                        )
                    )
                    null
                }
            } else {
                null
            }

            // Busca histórico de mensagens completo
            val allMessages = messageDao.getMessagesForConversationSync(conversationId)
                .filter { it.processingStatus == ProcessingStatus.COMPLETED }

            // Gerencia contexto baseado no limite do modelo selecionado
            val messageHistory = manageContext(allMessages, finalModel)

            // IMPLEMENTA FLUXO DE DOIS PASSOS PARA GROQ COM IMAGENS
            val imageContext: String? = if (
                finalModel.type == AIModelType.GROQ_LLAMA_70B &&
                attachments.any { it.type == AttachmentType.IMAGE } &&
                currentSettings.geminiApiKey.isNotBlank()
            ) {
                // Passo 1: Gemini analisa a imagem
                messageDao.updateMessage(
                    processingMessage.copy(
                        id = processingMessageId,
                        statusMessage = "Analisando imagem com Gemini..."
                    )
                )

                val analysisResult = aiRepository.analyzeImageWithGemini(
                    apiKey = currentSettings.geminiApiKey,
                    userMessage = userMessage,
                    attachments = attachments,
                    fileProcessor = fileProcessor
                )

                if (analysisResult.isSuccess) {
                    android.util.Log.d("Sophia", "✅ Análise de imagem bem-sucedida")
                    messageDao.updateMessage(
                        processingMessage.copy(
                            id = processingMessageId,
                            statusMessage = "Processando resposta com Groq..."
                        )
                    )
                    analysisResult.getOrNull()
                } else {
                    android.util.Log.w("Sophia", "⚠️ Falha na análise de imagem: ${analysisResult.exceptionOrNull()?.message}")
                    null
                }
            } else null

            // Extrai contexto de documentos para Groq (não suporta imagens/PDFs nativamente)
            val documentContext = if (finalModel.type == AIModelType.GROQ_LLAMA_70B) {
                val docs = attachments.filter {
                    it.type == AttachmentType.PDF || it.type == AttachmentType.DOCUMENT
                }
                if (docs.isNotEmpty()) {
                    docs.mapNotNull { attachment ->
                        val uri = android.net.Uri.parse(attachment.uri)
                        val processedFile = fileProcessor.processFile(uri, attachment.mimeType).getOrNull()
                        if (processedFile != null && processedFile.content.isNotBlank()) {
                            buildDocumentContextForGroq(attachment.fileName, processedFile)
                        } else null
                    }.joinToString("\n\n")
                } else null
            } else null

            // Envia para a API apropriada
            val result = when (finalModel.type) {
                AIModelType.GROQ_LLAMA_70B -> {
                    aiRepository.sendToGroq(
                        apiKey = currentSettings.groqApiKey,
                        messages = messageHistory,
                        webSearchContext = webSearchContext,
                        imageContext = imageContext,
                        documentContext = documentContext
                    )
                }
                AIModelType.GEMINI_FLASH -> {
                    aiRepository.sendToGemini(
                        apiKey = currentSettings.geminiApiKey,
                        messages = messageHistory,
                        attachments = attachments,
                        enableWebSearch = geminiShouldUseWebSearchTool,
                        fileProcessor = fileProcessor
                    )
                }
                AIModelType.CLAUDE_SONNET, AIModelType.CLAUDE_OPUS -> {
                    aiRepository.sendToClaude(
                        apiKey = currentSettings.claudeApiKey,
                        messages = messageHistory,
                        attachments = attachments,
                        useOpus = finalModel.type == AIModelType.CLAUDE_OPUS,
                        webSearchContext = webSearchContext,
                        fileProcessor = fileProcessor
                    )
                }
            }

            // Atualiza mensagem com resposta
            result.fold(
                onSuccess = { response ->
                    val updatedMessage = processingMessage.copy(
                        id = processingMessageId,
                        content = response.content,
                        sources = response.sources,
                        processingStatus = ProcessingStatus.COMPLETED,
                        statusMessage = null
                    )
                    messageDao.updateMessage(updatedMessage)
                },
                onFailure = { error ->
                    val errorMessage = processingMessage.copy(
                        id = processingMessageId,
                        content = "Erro ao processar mensagem: ${error.message}",
                        processingStatus = ProcessingStatus.ERROR,
                        statusMessage = null
                    )
                    messageDao.updateMessage(errorMessage)
                }
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getProcessingMessage(model: AIModel, attachments: List<Attachment>, shouldDoWebSearch: Boolean): String {
        val pdfCount = attachments.count { it.type == AttachmentType.PDF }
        val imageCount = attachments.count { it.type == AttachmentType.IMAGE }
        val docCount = attachments.count { it.type == AttachmentType.DOCUMENT }
        val audioCount = attachments.count { it.type == AttachmentType.AUDIO }
        val videoCount = attachments.count { it.type == AttachmentType.VIDEO }

        return when {
            pdfCount > 0 && imageCount > 0 -> "Processando ${pdfCount} PDF(s) e ${imageCount} imagem(ns)..."
            pdfCount > 1 -> "Lendo $pdfCount PDFs..."
            pdfCount == 1 -> "Lendo PDF..."
            imageCount > 1 -> "Analisando $imageCount imagens..."
            imageCount == 1 -> "Analisando imagem..."
            docCount > 1 -> "Analisando $docCount documentos..."
            docCount == 1 -> "Analisando documento..."
            audioCount > 0 -> "Processando ${audioCount} arquivo(s) de áudio..."
            videoCount > 0 -> "Processando ${videoCount} arquivo(s) de vídeo..."
            shouldDoWebSearch -> "Pesquisando na web..."
            else -> "Pensando com ${model.shortName}..."
        }
    }

    private fun manageContext(messages: List<Message>, model: AIModel): List<Message> {
        if (messages.isEmpty()) return messages

        val charsPerToken = 4
        val maxInputTokens = (model.maxTokens * 0.8).toInt()
        val maxInputChars = maxInputTokens * charsPerToken

        var totalChars = messages.sumOf { it.content.length }

        if (totalChars <= maxInputChars) {
            return messages
        }

        val recentMessages = mutableListOf<Message>()
        var currentChars = 0

        for (message in messages.reversed()) {
            val messageChars = message.content.length
            
            if (currentChars + messageChars <= maxInputChars) {
                recentMessages.add(0, message)
                currentChars += messageChars
            } else {
                break
            }
        }

        val minMessages = 10
        if (recentMessages.size < minMessages && messages.size >= minMessages) {
            return messages.takeLast(minMessages)
        }

        return recentMessages
    }

    fun updateInputText(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun getPredictedModel(): AIModelType? {
        val currentSettings = settings.value
        val conversation = _uiState.value.currentConversationId?.let { id ->
            runBlocking { conversationDao.getConversationById(id) }
        }
        
        return modelSelector.selectModel(
            userMessage = _uiState.value.inputText,
            attachments = _uiState.value.attachments,
            settings = currentSettings,
            forceClaudeMode = conversation?.forceClaudeMode ?: false
        ).type
    }

    /**
     * Regenera uma mensagem da IA
     */
    fun regenerateMessage(message: Message) {
        if (message.isFromUser) return // Só regenera mensagens da IA

        viewModelScope.launch {
            try {
                // Remove a mensagem antiga
                messageDao.deleteMessage(message)

                // Pega a mensagem do usuário anterior
                val messages = _uiState.value.messages.toMutableList()
                messages.removeAll { it.id == message.id }
                _uiState.value = _uiState.value.copy(messages = messages)

                val userMessageIndex = messages.indexOfLast { it.isFromUser && it.timestamp < message.timestamp }
                if (userMessageIndex >= 0) {
                    val userMessage = messages[userMessageIndex]

                    // Reenvia a mensagem (sem anexos, pois já foram processados)
                    sendMessage(content = userMessage.content)
                }
            } catch (e: Exception) {
                android.util.Log.e("ChatViewModel", "Erro ao regenerar mensagem", e)
            }
        }
    }

    /**
     * Constrói contexto de documento para Groq
     */
    private fun buildDocumentContextForGroq(fileName: String, processedFile: com.sophia.ia.domain.ProcessedFile): String {
        val metadata = processedFile.metadata
        val header = when (processedFile.type) {
            com.sophia.ia.domain.ProcessedFileType.PDF -> {
                val pages = metadata["processedPages"] ?: metadata["totalPages"] ?: "?"
                val title = metadata["title"]?.let { " - $it" } ?: ""
                "[Conteúdo do PDF: $fileName$title ($pages páginas)]"
            }
            com.sophia.ia.domain.ProcessedFileType.DOCUMENT -> {
                "[Conteúdo do documento: $fileName]"
            }
            com.sophia.ia.domain.ProcessedFileType.TEXT -> {
                "[Conteúdo do arquivo de texto: $fileName]"
            }
            else -> "[Conteúdo do arquivo: $fileName]"
        }

        return "$header\n\n${processedFile.content}\n\n[Fim do arquivo]"
    }

    fun addAttachment(attachment: Attachment) {
        _uiState.update {
            it.copy(attachments = it.attachments + attachment)
        }
    }

    fun removeAttachment(attachment: Attachment) {
        _uiState.update {
            it.copy(attachments = it.attachments - attachment)
        }
    }

    fun deleteConversation(conversationId: Long) {
        viewModelScope.launch {
            // Cancela carregamento se está deletando a conversa atual
            if (_uiState.value.currentConversationId == conversationId) {
                loadMessagesJob?.cancel()
                _uiState.update {
                    it.copy(
                        currentConversationId = null,
                        messages = emptyList()
                    )
                }
            }

            // Apaga do banco
            messageDao.deleteAllMessagesInConversation(conversationId)
            val conversation = conversationDao.getConversationById(conversationId)
            conversation?.let { conversationDao.deleteConversation(it) }

            // O Flow de loadConversations() vai lidar com a seleção automática
        }
    }

    fun updateConversationTitle(conversationId: Long, newTitle: String) {
        viewModelScope.launch {
            val conversation = conversationDao.getConversationById(conversationId)
            conversation?.let {
                conversationDao.updateConversation(it.copy(title = newTitle))
            }
        }
    }

    fun toggleForceClaudeMode(conversationId: Long) {
        viewModelScope.launch {
            val conversation = conversationDao.getConversationById(conversationId)
            conversation?.let {
                conversationDao.updateConversation(
                    it.copy(forceClaudeMode = !it.forceClaudeMode)
                )
            }
        }
    }

    // ========== 🦸 SUPER PODERES TERMUX API ==========

    /**
     * Processa comandos Termux API
     */
    private suspend fun handleTermuxCommand(userMessage: String, command: TermuxCommand) {
        // Obtém ou cria conversa
        val conversationId = _uiState.value.currentConversationId ?: run {
            val title = "Comando Termux: ${command.description}"
            val newConversation = Conversation(title = title)
            val id = conversationDao.insertConversation(newConversation)
            selectConversation(id)
            id
        }

        // Salva mensagem do usuário
        val userMsg = Message(
            conversationId = conversationId,
            content = userMessage,
            isFromUser = true
        )
        messageDao.insertMessage(userMsg)

        // Limpa input
        _uiState.update { it.copy(inputText = "") }

        // Cria mensagem de processamento
        val processingMessage = Message(
            conversationId = conversationId,
            content = "",
            isFromUser = false,
            processingStatus = ProcessingStatus.PROCESSING,
            statusMessage = "Executando comando Termux: ${command.description}...",
            modelUsed = AIModelType.GROQ_LLAMA_70B // Placeholder
        )
        val processingMessageId = messageDao.insertMessage(processingMessage)

        try {
            // Verifica se Termux API está disponível
            if (!termuxApiManager.isTermuxApiAvailable()) {
                val errorMsg = processingMessage.copy(
                    id = processingMessageId,
                    content = """
                        ⚠️ **Termux API não disponível**

                        Para usar os super poderes do Sophia, você precisa:

                        1. Instalar o **Termux** (F-Droid ou GitHub)
                        2. Instalar o **Termux:API** (F-Droid ou GitHub)
                        3. Conceder as permissões necessárias

                        Depois de instalar, tente novamente!
                    """.trimIndent(),
                    processingStatus = ProcessingStatus.ERROR,
                    statusMessage = null
                )
                messageDao.updateMessage(errorMsg)
                return
            }

            // Executa o comando específico
            val result = when (command) {
                TermuxCommand.LOCATION -> {
                    val location = termuxApiManager.getLocation()
                    if (location != null) {
                        TermuxResult(
                            command = command,
                            success = true,
                            output = "",
                            data = mapOf(
                                "latitude" to location.latitude,
                                "longitude" to location.longitude,
                                "altitude" to (location.altitude ?: "N/A"),
                                "accuracy" to (location.accuracy ?: "N/A"),
                                "provider" to (location.provider ?: "N/A")
                            )
                        )
                    } else {
                        TermuxResult(command, false, "", "Não foi possível obter localização")
                    }
                }

                TermuxCommand.BATTERY -> {
                    val battery = termuxApiManager.getBatteryStatus()
                    if (battery != null) {
                        TermuxResult(
                            command = command,
                            success = true,
                            output = "",
                            data = mapOf(
                                "percentage" to battery.percentage,
                                "status" to battery.status,
                                "health" to battery.health,
                                "plugged" to battery.plugged,
                                "temperature" to battery.temperature,
                                "voltage" to battery.voltage
                            )
                        )
                    } else {
                        TermuxResult(command, false, "", "Não foi possível obter status da bateria")
                    }
                }

                TermuxCommand.CLIPBOARD_GET -> {
                    val clipboard = termuxApiManager.getClipboard()
                    TermuxResult(
                        command = command,
                        success = clipboard != null,
                        output = clipboard ?: "",
                        error = if (clipboard == null) "Clipboard vazio" else null
                    )
                }

                TermuxCommand.WIFI_CONNECTION_INFO -> {
                    val wifi = termuxApiManager.getWiFiInfo()
                    if (wifi != null) {
                        TermuxResult(
                            command = command,
                            success = true,
                            output = "",
                            data = mapOf(
                                "ssid" to wifi.ssid,
                                "ip" to wifi.ip,
                                "link_speed" to wifi.linkSpeed,
                                "rssi" to wifi.rssi,
                                "frequency" to wifi.frequency
                            )
                        )
                    } else {
                        TermuxResult(command, false, "", "Não conectado ao WiFi")
                    }
                }

                TermuxCommand.TTS_SPEAK -> {
                    // Extrai o texto a ser falado
                    val textToSpeak = userMessage.replace(Regex("(falar|dizer|ler)\\s+", RegexOption.IGNORE_CASE), "").trim()
                    val success = termuxApiManager.speak(textToSpeak)
                    TermuxResult(
                        command = command,
                        success = success,
                        output = if (success) "Falando: $textToSpeak" else "",
                        error = if (!success) "Erro ao falar texto" else null
                    )
                }

                TermuxCommand.VIBRATE -> {
                    val success = termuxApiManager.vibrate(1000)
                    TermuxResult(
                        command = command,
                        success = success,
                        output = if (success) "Dispositivo vibrou" else "",
                        error = if (!success) "Erro ao vibrar" else null
                    )
                }

                TermuxCommand.TOAST -> {
                    val message = userMessage.replace(Regex("toast\\s+", RegexOption.IGNORE_CASE), "").trim()
                    val success = termuxApiManager.showToast(message)
                    TermuxResult(
                        command = command,
                        success = success,
                        output = if (success) "Toast exibido" else "",
                        error = if (!success) "Erro ao exibir toast" else null
                    )
                }

                TermuxCommand.NOTIFICATION -> {
                    val success = termuxApiManager.createNotification(
                        title = "Sophia",
                        content = userMessage
                    )
                    TermuxResult(
                        command = command,
                        success = success,
                        output = if (success) "Notificação criada" else "",
                        error = if (!success) "Erro ao criar notificação" else null
                    )
                }

                TermuxCommand.CONTACT_LIST -> {
                    val contacts = termuxApiManager.getContacts()
                    TermuxResult(
                        command = command,
                        success = contacts.isNotEmpty(),
                        output = contacts.joinToString("\n") { "• ${it.name}: ${it.number}" },
                        error = if (contacts.isEmpty()) "Nenhum contato encontrado" else null
                    )
                }

                else -> {
                    // Comando genérico
                    termuxApiManager.executeTermuxCommand(command)
                }
            }

            // Formata resultado para exibição
            val formattedResult = termuxApiManager.formatResultForDisplay(result)

            // Atualiza mensagem com resultado
            val completedMessage = processingMessage.copy(
                id = processingMessageId,
                content = formattedResult,
                processingStatus = ProcessingStatus.COMPLETED,
                statusMessage = null
            )
            messageDao.updateMessage(completedMessage)

        } catch (e: Exception) {
            android.util.Log.e("ChatViewModel", "Erro ao executar comando Termux", e)
            val errorMessage = processingMessage.copy(
                id = processingMessageId,
                content = "❌ Erro ao executar comando: ${e.message}",
                processingStatus = ProcessingStatus.ERROR,
                statusMessage = null
            )
            messageDao.updateMessage(errorMessage)
        }
    }

    /**
     * Verifica se Termux API está disponível
     */
    suspend fun checkTermuxApiAvailability(): Boolean {
        return termuxApiManager.isTermuxApiAvailable()
    }
}

data class ChatUiState(
    val conversations: List<Conversation> = emptyList(),
    val currentConversationId: Long? = null,
    val messages: List<Message> = emptyList(),
    val inputText: String = "",
    val attachments: List<Attachment> = emptyList(),
    val isLoading: Boolean = false
)
