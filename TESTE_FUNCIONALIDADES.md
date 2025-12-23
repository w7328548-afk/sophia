# 🧪 Guia de Teste - Novas Funcionalidades

## Como Testar Cada Funcionalidade

### ✅ 1. Anexos Visíveis no Histórico

**Como testar:**
1. Anexe uma imagem ou PDF
2. Envie uma mensagem
3. Olhe a mensagem no histórico
4. **Deve aparecer:** Seção "Anexos:" abaixo do texto com preview

**Se NÃO aparecer:**
- Verifique se `message.attachments` não está vazio
- A mensagem precisa ter `processingStatus != PROCESSING`

**Debug:**
```kotlin
// Adicione log temporário em MessageBubble (linha 629):
if (message.attachments.isNotEmpty()) {
    android.util.Log.d("DEBUG", "Anexos encontrados: ${message.attachments.size}")
    // resto do código...
}
```

---

### ✅ 2. Long Press → Copiar/Compartilhar

**Como testar:**
1. Pressione e SEGURE qualquer mensagem (2 segundos)
2. **Deve aparecer:** Menu dropdown com opções

**Se NÃO aparecer:**
- Verifique se está usando `combinedClickable` (linha 589)
- O import `androidx.compose.foundation.combinedClickable` está presente?

**Debug:**
```kotlin
// Adicione log em MessageBubble (linha 535):
var showMenu by remember { mutableStateOf(false) }
LaunchedEffect(showMenu) {
    android.util.Log.d("DEBUG", "Menu state: $showMenu")
}
```

**Teste alternativo:**
- Tente clicar normal primeiro (deve fazer nada)
- Depois long press (deve abrir menu)

---

### ✅ 3. Clique → Imagem em Tela Cheia

**Como testar:**
1. Envie mensagem com imagem
2. Veja a imagem no histórico (mini preview)
3. **Clique na imagem**
4. **Deve aparecer:** Imagem em tela cheia com fundo preto

**Se NÃO aparecer:**
- A imagem tem ícone de zoom no canto?
- Verifique se `ImagePreviewDialog` está sendo chamado

**Debug:**
```kotlin
// Em MessageAttachmentsPreview (linha 910):
var selectedImageUri by remember { mutableStateOf<String?>(null) }
LaunchedEffect(selectedImageUri) {
    android.util.Log.d("DEBUG", "Selected image: $selectedImageUri")
}
```

---

### ✅ 4. Long Press → Regenerar Resposta

**Como testar:**
1. Envie uma pergunta
2. Espere a resposta da IA
3. Long press na resposta da IA
4. **Deve aparecer:** Opção "Regenerar" no menu
5. Clique em Regenerar
6. **Deve acontecer:** Resposta antiga some, nova resposta é gerada

**Se NÃO aparecer opção Regenerar:**
- Só aparece para mensagens da IA (`!isUser`)
- Só aparece se `processingStatus == COMPLETED`
- Só aparece se `onRegenerateMessage != null`

**Debug:**
```kotlin
// Em MessageBubble (linha 753):
if (!isUser && onRegenerateMessage != null && message.processingStatus == ProcessingStatus.COMPLETED) {
    android.util.Log.d("DEBUG", "Regenerar disponível para mensagem ${message.id}")
    // resto do código...
}
```

---

### ✅ 5. Markdown Formatado

**Como testar:**
1. Envie mensagem: "Teste **negrito** e *itálico* e `código`"
2. Espere resposta da IA
3. **Deve aparecer:** Texto formatado

**Exemplos para testar:**
```
**Este texto deve estar em negrito**
*Este texto deve estar em itálico*
`Este texto deve ter fundo cinza`
```

**Se NÃO aparecer formatado:**
- Verifique se `parseMarkdownAndLinks` está sendo chamado
- O texto está sendo processado em `LinkifiedMessageText`?

**Debug:**
```kotlin
// Em LinkifiedMessageText (linha 809):
val annotated = remember(text, linkColor, textColor) {
    android.util.Log.d("DEBUG", "Processando markdown: $text")
    buildAnnotatedString {
        parseMarkdownAndLinks(text, linkColor, textColor)
    }
}
```

---

## 🔍 Checklist Geral

Antes de testar, verifique:

- [ ] App foi recompilado após as mudanças?
- [ ] Não há erros de compilação?
- [ ] Está testando em mensagens COMPLETAS (não em processamento)?
- [ ] Está testando com mensagens que TÊM anexos?

## 🐛 Problemas Comuns

### "Long press não funciona"
**Solução:** Segure por 2 segundos completos, não apenas 1 segundo

### "Anexos não aparecem"
**Solução:** Verifique se a mensagem foi salva com os anexos no banco de dados

### "Markdown não formata"
**Solução:** Use exatamente a sintaxe: `**negrito**` (dois asteriscos)

### "Regenerar não aparece"
**Solução:** Só aparece em mensagens da IA que estão completas (não em processamento)

---

## 📱 Teste Rápido Completo

Execute este teste em sequência:

1. **Anexe uma imagem** → Envie → Veja preview no histórico ✓
2. **Clique na imagem** → Deve abrir tela cheia ✓
3. **Feche a tela cheia** → Clique no X ou fora ✓
4. **Long press na mensagem** → Menu deve abrir ✓
5. **Clique em Copiar** → Toast "✓ Copiado!" ✓
6. **Long press na resposta da IA** → Opção Regenerar ✓
7. **Envie:** "Teste **negrito**" → Deve aparecer em negrito ✓

---

## 🆘 Se Nada Funcionar

Execute este comando para limpar e recompilar:

```bash
cd C:/Users/will/AndroidStudioProjects/sophia
./gradlew clean
./gradlew assembleDebug
```

Depois reinstale o app no dispositivo/emulador.

---

## 📞 Reporte de Bug

Se algo não funcionar, me informe:

1. **Qual funcionalidade?** (ex: "Long press não abre menu")
2. **O que acontece?** (ex: "Nada acontece ao segurar")
3. **Mensagem de erro?** (veja Logcat)
4. **Tipo de mensagem?** (usuário ou IA, com ou sem anexo)

Posso adicionar logs de debug específicos para investigar!
