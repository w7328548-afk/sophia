package com.sophia.ia.domain

import com.sophia.ia.data.model.AIModel
import com.sophia.ia.data.model.AIModelType
import com.sophia.ia.data.model.AppSettings
import com.sophia.ia.data.model.Attachment
import com.sophia.ia.data.model.AttachmentType

/**
 * Sistema inteligente de seleção de modelos de IA
 * Prioriza economia e velocidade, usando Claude apenas quando necessário
 */
class ModelSelector {

    /**
     * Seleciona o modelo mais adequado baseado na complexidade da tarefa
     */
    fun selectModel(
        userMessage: String,
        attachments: List<Attachment>,
        settings: AppSettings,
        forceClaudeMode: Boolean = false
    ): AIModel {
        // Se há seleção manual de modelo, usa ela (prioridade máxima)
        settings.manualModelSelection?.let { modelType ->
            val selectedModel = getModelByType(modelType)
            
            // Valida se a API key está configurada
            val hasApiKey = when (modelType) {
                AIModelType.GROQ_LLAMA_70B -> settings.groqApiKey.isNotEmpty()
                AIModelType.GEMINI_FLASH -> settings.geminiApiKey.isNotEmpty()
                AIModelType.CLAUDE_SONNET, AIModelType.CLAUDE_OPUS -> settings.claudeApiKey.isNotEmpty()
            }
            
            if (hasApiKey) {
                return selectedModel
            }
            // Se não tem API key, continua com a seleção inteligente
        }
        
        // Se modo Claude forçado, usa Claude Sonnet
        if (forceClaudeMode) {
            return AIModel.CLAUDE_SONNET
        }

        // Se modo econômico desativado, usa o modelo padrão configurado
        if (!settings.economyModeEnabled) {
            val selectedModel = getModelByType(settings.defaultDailyModel)
            
            // Valida se a API key está configurada para o modelo selecionado
            return when (selectedModel.type) {
                AIModelType.GROQ_LLAMA_70B -> {
                    if (settings.groqApiKey.isNotEmpty()) selectedModel
                    else AIModel.GEMINI_FLASH // Fallback para Gemini
                }
                AIModelType.GEMINI_FLASH -> {
                    if (settings.geminiApiKey.isNotEmpty()) selectedModel
                    else AIModel.GROQ_LLAMA // Fallback para Groq
                }
                AIModelType.CLAUDE_SONNET, AIModelType.CLAUDE_OPUS -> {
                    if (settings.claudeApiKey.isNotEmpty()) selectedModel
                    else AIModel.GEMINI_FLASH // Fallback para Gemini
                }
            }
        }

        // Análise de complexidade
        val complexity = analyzeComplexity(userMessage, attachments)

        return when {
            // IMAGENS: Estratégia de dois passos com Groq + Gemini
            attachments.any { it.type == AttachmentType.IMAGE } -> {
                // Prioridade 1: Groq + Gemini (dois passos: Gemini analisa, Groq responde)
                if (settings.groqApiKey.isNotEmpty() && settings.geminiApiKey.isNotEmpty()) {
                    AIModel.GROQ_LLAMA // Groq usará contexto do Gemini
                }
                // Prioridade 2: Claude (tem visão nativa)
                else if (settings.claudeApiKey.isNotEmpty()) {
                    AIModel.CLAUDE_SONNET
                }
                // Prioridade 3: Gemini sozinho
                else if (settings.geminiApiKey.isNotEmpty()) {
                    AIModel.GEMINI_FLASH
                }
                // Fallback: Groq sem visão
                else {
                    AIModel.GROQ_LLAMA
                }
            }

            // Tarefas ultra-complexas -> Claude
            complexity >= ComplexityLevel.ULTRA_COMPLEX -> {
                if (settings.claudeApiKey.isNotEmpty()) {
                    AIModel.CLAUDE_SONNET
                } else {
                    AIModel.GEMINI_FLASH
                }
            }

            // Tarefas complexas com arquivos -> Gemini Flash
            complexity >= ComplexityLevel.COMPLEX && attachments.isNotEmpty() -> {
                AIModel.GEMINI_FLASH
            }

            // Tarefas com PDFs/documentos -> Gemini Flash (melhor para texto longo)
            attachments.any { it.type == AttachmentType.PDF || it.type == AttachmentType.DOCUMENT } -> {
                if (settings.geminiApiKey.isNotEmpty()) {
                    AIModel.GEMINI_FLASH
                } else if (settings.groqApiKey.isNotEmpty()) {
                    AIModel.GROQ_LLAMA
                } else {
                    AIModel.CLAUDE_SONNET
                }
            }

            // Tarefas com áudio/vídeo -> Gemini (futuro suporte nativo)
            attachments.any { it.type == AttachmentType.AUDIO || it.type == AttachmentType.VIDEO } -> {
                if (settings.geminiApiKey.isNotEmpty()) {
                    AIModel.GEMINI_FLASH
                } else if (settings.groqApiKey.isNotEmpty()) {
                    AIModel.GROQ_LLAMA
                } else {
                    AIModel.CLAUDE_SONNET
                }
            }

            // Tarefas que precisam de busca web -> Groq ou Gemini
            needsWebSearch(userMessage) -> {
                if (settings.groqApiKey.isNotEmpty()) {
                    AIModel.GROQ_LLAMA
                } else {
                    AIModel.GEMINI_FLASH
                }
            }

            // Tarefas do dia a dia -> Groq (padrão econômico)
            else -> {
                if (settings.groqApiKey.isNotEmpty()) {
                    AIModel.GROQ_LLAMA
                } else {
                    AIModel.GEMINI_FLASH
                }
            }
        }
    }

    private fun analyzeComplexity(message: String, attachments: List<Attachment>): ComplexityLevel {
        var score = 0

        // Tamanho da mensagem
        when {
            message.length > 2000 -> score += 3
            message.length > 1000 -> score += 2
            message.length > 500 -> score += 1
        }

        // Palavras-chave de complexidade
        val complexKeywords = listOf(
            "analise profundamente", "análise detalhada", "explique em detalhes",
            "crie um plano", "desenvolva", "estratégia complexa",
            "raciocínio avançado", "pensamento crítico", "análise crítica",
            "compare e contraste", "avalie criticamente"
        )

        val messageLower = message.lowercase()
        complexKeywords.forEach { keyword ->
            if (messageLower.contains(keyword)) {
                score += 2
            }
        }

        // Código ou programação
        if (messageLower.contains("código") || messageLower.contains("programar") ||
            messageLower.contains("função") || messageLower.contains("algoritmo")) {
            score += 2
        }

        // Múltiplos anexos
        when {
            attachments.size > 5 -> score += 3
            attachments.size > 2 -> score += 2
            attachments.size > 0 -> score += 1
        }

        // Documentos grandes
        if (hasLargeDocuments(attachments)) {
            score += 2
        }

        return when {
            score >= 8 -> ComplexityLevel.ULTRA_COMPLEX
            score >= 5 -> ComplexityLevel.COMPLEX
            score >= 3 -> ComplexityLevel.MODERATE
            else -> ComplexityLevel.SIMPLE
        }
    }

    fun needsWebSearch(message: String): Boolean {
        val webSearchKeywords = listOf(
            "notícias", "últimas notícias", "hoje", "agora", "atual",
            "preço", "cotação", "placar", "resultado", "clima", "tempo",
            "quando", "onde", "quem ganhou", "o que aconteceu",
            "pesquise", "busque", "procure na internet"
        )

        val messageLower = message.lowercase()
        return webSearchKeywords.any { messageLower.contains(it) }
    }

    private fun hasLargeDocuments(attachments: List<Attachment>): Boolean {
        return attachments.any {
            (it.type == AttachmentType.PDF || it.type == AttachmentType.DOCUMENT) &&
                    it.size > 5_000_000 // > 5MB
        }
    }

    private fun getModelByType(type: AIModelType): AIModel {
        return when (type) {
            AIModelType.GROQ_LLAMA_70B -> AIModel.GROQ_LLAMA
            AIModelType.GEMINI_FLASH -> AIModel.GEMINI_FLASH
            AIModelType.CLAUDE_SONNET -> AIModel.CLAUDE_SONNET
            AIModelType.CLAUDE_OPUS -> AIModel.CLAUDE_OPUS
        }
    }

    enum class ComplexityLevel {
        SIMPLE,
        MODERATE,
        COMPLEX,
        ULTRA_COMPLEX
    }
}
