# Implementação: Groq com Contexto de Imagem

## 🎯 Objetivo
Fazer o Groq "entender" imagens através de um fluxo de dois passos:
1. **Gemini analisa** a imagem e gera descrição detalhada
2. **Groq responde** usando a descrição como contexto

## ✅ ARQUIVOS JÁ MODIFICADOS

### 1. AIRepository.kt ✅
- ✅ Adicionado método `analyzeImageWithGemini()` 
- ✅ Atualizado `sendToGroq()` com parâmetro `imageContext`

## 🔨 PRÓXIMO PASSO

### ChatViewModel.kt - NECESSITA EDIÇÃO MANUAL

No arquivo: `app/src/main/java/com/sophia/ia/presentation/ChatViewModel.kt`

Localize a linha (aproximadamente linha 267):
```kotlin
// Envia para a API apropriada
val result = when (finalModel.type) {
    AIModelType.GROQ_LLAMA_70B -> {
        aiRepository.sendToGroq(
```

**ADICIONE ANTES** dessas linhas:

```kotlin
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
        android.util.Log.w("Sophia", "⚠️ Falha na análise: ${analysisResult.exceptionOrNull()?.message}")
        null
    }
} else null

```

**MODIFIQUE** a chamada do Groq de:
```kotlin
AIModelType.GROQ_LLAMA_70B -> {
    aiRepository.sendToGroq(
        apiKey = currentSettings.groqApiKey,
        messages = messageHistory,
        webSearchContext = webSearchContext
    )
}
```

**PARA**:
```kotlin
AIModelType.GROQ_LLAMA_70B -> {
    aiRepository.sendToGroq(
        apiKey = currentSettings.groqApiKey,
        messages = messageHistory,
        webSearchContext = webSearchContext,
        imageContext = imageContext  // 🎯 ADICIONE ESTA LINHA!
    )
}
```

## 🔄 Fluxo Completo

```
Usuário envia imagem
        ↓
ModelSelector escolhe Groq
        ↓
TEM imagem + API Gemini? → SIM
        ↓
PASSO 1: Gemini analisa
"Analisando imagem..."
        ↓
PASSO 2: Groq responde
"Processando resposta..."
        ↓
Groq responde COM contexto!
```

## 🧪 Como Testar

1. Configure ambas as APIs
2. Envie imagem + pergunta
3. Observe os status mudando
4. Groq deve responder corretamente!

## ✨ Benefícios

- ✅ Groq "vê" imagens via Gemini
- ✅ Mantém velocidade do Groq
- ✅ Usa Gemini grátis
- ✅ Feedback visual claro
- ✅ Fallback automático
