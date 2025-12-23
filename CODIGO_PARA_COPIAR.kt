// ===== CÓDIGO PARA ADICIONAR NO ChatViewModel.kt =====
// Localize a linha ~267: "// Envia para a API apropriada"
// ADICIONE TODO ESTE BLOCO ANTES dela:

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


// ===== DEPOIS, MODIFIQUE A CHAMADA DO GROQ =====
// Localize esta seção (linha ~270):

AIModelType.GROQ_LLAMA_70B -> {
    aiRepository.sendToGroq(
        apiKey = currentSettings.groqApiKey,
        messages = messageHistory,
        webSearchContext = webSearchContext,
        imageContext = imageContext  // 🎯 ADICIONE APENAS ESTA LINHA!
    )
}
