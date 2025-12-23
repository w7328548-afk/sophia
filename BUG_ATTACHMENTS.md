# 🐛 BUG ENCONTRADO - Attachments não estão sendo enviados

## Problema
```
Anexos: 0 (Imagens: 0)  ← Deveria ser 1!
```

A imagem está visível na UI mas não chega no sendMessage()

## Causa Provável

No ChatViewModel.sendMessage():
```kotlin
fun sendMessage(content: String) {
    // Pega attachments do uiState
    val attachments = _uiState.value.attachments  // ← Está vazio!
}
```

## Teste Urgente

Adicione este log temporário no ChatViewModel.sendMessage() logo no início:

```kotlin
fun sendMessage(content: String) {
    android.util.Log.d("Sophia", "🔍 DEBUG sendMessage")
    android.util.Log.d("Sophia", "  - Content: $content")
    android.util.Log.d("Sophia", "  - Attachments no uiState: ${_uiState.value.attachments.size}")
    _uiState.value.attachments.forEach { att ->
        android.util.Log.d("Sophia", "    * ${att.type} - ${att.uri}")
    }
    
    if (content.isBlank() && _uiState.value.attachments.isEmpty()) return
    // ... resto do código
}
```

Depois:
1. Rebuild
2. Anexe imagem
3. Envie
4. Me mostre os logs!

Isso vai nos dizer se o problema é:
- A) addAttachment() não está sendo chamado
- B) addAttachment() está sendo chamado mas não atualiza o estado
- C) O estado é atualizado mas é limpo antes de enviar

## Próximo Passo

Me envie os logs após adicionar esse debug!
