# 🔧 GUIA COMPLETO - Implementação Groq com Visão

## ✅ STATUS ATUAL

### O que JÁ foi feito automaticamente:
1. ✅ **AIRepository.kt** - Método `analyzeImageWithGemini()` adicionado
2. ✅ **AIRepository.kt** - Método `sendToGroq()` atualizado com parâmetro `imageContext`
3. ✅ **ModelSelector.kt** - Prioriza Groq quando há Groq+Gemini configurados

### ⚠️ O que VOCÊ precisa fazer:
1. ❌ **ChatViewModel.kt** - Adicionar lógica de análise de imagem
2. ❌ **ChatViewModel.kt** - Passar contexto para Groq

---

## 📝 INSTRUÇÕES PASSO A PASSO

### Passo 1: Abra o arquivo
```
app/src/main/java/com/sophia/ia/presentation/ChatViewModel.kt
```

### Passo 2: Localize a linha (aproximadamente linha 267)
Procure por:
```kotlin
// Envia para a API apropriada
val result = when (finalModel.type) {
```

### Passo 3: ADICIONE o código ANTES desta linha
Abra o arquivo: `CODIGO_CONTEXTO_IMAGEM.txt`
Copie TODO o conteúdo e cole ANTES da linha encontrada no passo 2.

### Passo 4: MODIFIQUE a chamada do Groq
Na seção:
```kotlin
AIModelType.GROQ_LLAMA_70B -> {
    aiRepository.sendToGroq(
        apiKey = currentSettings.groqApiKey,
        messages = messageHistory,
        webSearchContext = webSearchContext
    )
}
```

ADICIONE a linha `imageContext = imageContext`:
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

---

## 🧪 COMO TESTAR

1. **Compile o projeto** (Build > Rebuild Project)
2. **Execute no emulador/dispositivo**
3. **Configure ambas APIs**:
   - Groq API Key
   - Gemini API Key
4. **Teste com imagem**:
   - Anexe uma imagem
   - Faça uma pergunta: "O que você vê nesta imagem?"
5. **Observe os status**:
   - Deve aparecer "Groq" como modelo selecionado
   - Deve mostrar "Analisando imagem com Gemini..."
   - Depois "Processando resposta com Groq..."
   - Groq deve responder corretamente sobre a imagem!

---

## 🔍 VERIFICAÇÃO

Após fazer as alterações, verifique:

### No Logcat, deve aparecer:
```
Sophia: 🔍 Iniciando análise de imagem com Gemini...
Sophia: ✅ Análise concluída! Descrição: ...
Sophia: 📸 Contexto de imagem será usado pelo Groq
```

### Na UI, deve mostrar:
1. Badge "Groq" (não mais Sonnet)
2. Status: "Analisando imagem com Gemini..."
3. Status: "Processando resposta com Groq..."
4. Resposta precisa sobre a imagem

---

## 🆘 SOLUÇÃO DE PROBLEMAS

### Problema: Ainda aparece "Sonnet"
- ✅ ModelSelector já foi corrigido
- Verifique se você tem AMBAS as APIs configuradas

### Problema: Groq não sabe sobre a imagem
- ❌ Você NÃO adicionou o código no ChatViewModel
- Siga os passos 3 e 4 acima

### Problema: Erro de compilação
- Verifique se copiou TODO o código do passo 3
- Verifique se a vírgula está correta no passo 4

---

## 📂 ARQUIVOS DE REFERÊNCIA

- `CODIGO_CONTEXTO_IMAGEM.txt` - Código completo para o passo 3
- `CODIGO_GROQ_CALL.txt` - Exemplo da modificação do passo 4
- `IMAGE_CONTEXT_IMPLEMENTATION.md` - Documentação completa

---

## 🎯 RESULTADO ESPERADO

```
Usuário: [Envia foto de um gato] "O que você vê?"
         ↓
Status: "Groq" (badge azul)
         ↓
Status: "Analisando imagem com Gemini..."
         ↓
Gemini: "Vejo um gato laranja deitado em um sofá..."
         ↓
Status: "Processando resposta com Groq..."
         ↓
Groq: "Na imagem, há um gato laranja relaxando em um 
       sofá. O gato parece estar confortável e..."
```

---

Se tiver dúvidas, consulte o arquivo IMAGE_CONTEXT_IMPLEMENTATION.md
