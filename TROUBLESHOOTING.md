# Guia de Solução de Problemas - Sophia

## 🔧 Erros de Compilação Conhecidos

### 1. Erros de Plugins do Gradle

**Erro**: `Unresolved reference 'serialization'` e `Unresolved reference 'ksp'`

**Causa**: Os plugins KSP e Kotlin Serialization não estão configurados no arquivo raiz do projeto.

**Solução**:

Edite o arquivo `build.gradle.kts` na raiz do projeto:

```kotlin
// build.gradle.kts (raiz do projeto)
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.25" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.21" apply false
}
```

### 2. Erros de Dependências não Resolvidas

**Erro**: `Unresolved reference` para várias bibliotecas (retrofit, room, etc.)

**Causa**: O Gradle ainda não sincronizou as dependências.

**Solução**:
1. No Android Studio, clique em **File > Sync Project with Gradle Files**
2. Aguarde a sincronização completa
3. Se persistir, clique em **Build > Clean Project** e depois **Build > Rebuild Project**

### 3. Erro de compileSdk

**Erro**: `Unresolved reference 'release'` na linha `compileSdk`

**Causa**: Sintaxe incorreta no build.gradle.kts

**Solução**: Já corrigido! O arquivo agora usa `compileSdk = 36` diretamente.

### 4. Ícones do Material Icons não Encontrados

**Erro**: `Unresolved reference` para ícones como `AttachFile`, `PhotoLibrary`, etc.

**Causa**: Esses ícones estão no pacote Extended, não no Default.

**Solução**: Já substituídos por ícones equivalentes do pacote Default:
- `AttachFile` → `Add`
- `PhotoLibrary` → `PhotoCamera`
- `InsertDriveFile` → `Folder`
- `Link` → `OpenInBrowser`

## 🚀 Passos para Primeira Compilação

### Passo 1: Configurar Plugins

Edite `build.gradle.kts` na raiz:

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.25" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.21" apply false
}
```

### Passo 2: Sync Gradle

1. Abra o projeto no Android Studio
2. Aguarde a indexação inicial
3. Clique em **File > Sync Project with Gradle Files**
4. Aguarde (pode levar alguns minutos na primeira vez)

### Passo 3: Verificar Erros

1. Abra a aba **Build** no Android Studio
2. Verifique se há erros restantes
3. Se houver, siga as soluções abaixo

### Passo 4: Build

1. Clique em **Build > Make Project**
2. Aguarde a compilação
3. Se bem-sucedido, clique em **Run** (▶️)

## 🐛 Problemas Comuns e Soluções

### Problema: "SDK not found"

**Solução**:
1. Abra **File > Project Structure**
2. Em **SDK Location**, configure o caminho do Android SDK
3. Normalmente: `C:\Users\[seu-usuario]\AppData\Local\Android\Sdk`

### Problema: "Gradle sync failed"

**Solução**:
1. Verifique sua conexão com internet
2. Limpe o cache do Gradle:
   ```bash
   ./gradlew clean
   ```
3. Delete a pasta `.gradle` na raiz do projeto
4. Sync novamente

### Problema: "Out of memory"

**Solução**:

Edite `gradle.properties`:

```properties
org.gradle.jvmargs=-Xmx4096m -XX:MaxMetaspaceSize=512m
```

### Problema: "Duplicate class found"

**Solução**:

Verifique se não há dependências duplicadas no `build.gradle.kts`:

```kotlin
// Remova duplicatas
implementation(libs.androidx.lifecycle.viewmodel.compose)
// implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.10.0") // Remover se duplicado
```

## 📱 Problemas de Runtime

### Problema: "API Key inválida"

**Sintomas**: App abre mas não responde às mensagens

**Solução**:
1. Verifique se inseriu a API key corretamente
2. Teste a key no console do provedor
3. Gere uma nova key se necessário

### Problema: "Crash ao abrir"

**Sintomas**: App fecha imediatamente após abrir

**Solução**:
1. Verifique os logs no Logcat
2. Procure por `java.lang.RuntimeException`
3. Possíveis causas:
   - Room database não inicializado
   - Permissões não concedidas
   - Erro de navegação

**Debug**:
```kotlin
// Adicione logs no MainActivity
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    Log.d("MainActivity", "onCreate started")
    // ... resto do código
}
```

### Problema: "Mensagens não aparecem"

**Sintomas**: Envia mensagem mas não aparece na tela

**Solução**:
1. Verifique se o Room está salvando:
   ```kotlin
   // No ChatViewModel, adicione logs
   viewModelScope.launch {
       val id = messageDao.insertMessage(userMessage)
       Log.d("ChatViewModel", "Message inserted with id: $id")
   }
   ```
2. Verifique se o Flow está emitindo:
   ```kotlin
   messageDao.getMessagesForConversation(conversationId).collect { messages ->
       Log.d("ChatViewModel", "Messages received: ${messages.size}")
       _uiState.update { it.copy(messages = messages) }
   }
   ```

### Problema: "Sem resposta da IA"

**Sintomas**: Mensagem enviada mas IA não responde

**Solução**:
1. Verifique conexão com internet
2. Verifique API key configurada
3. Verifique logs de erro:
   ```kotlin
   result.fold(
       onSuccess = { response -> /* ... */ },
       onFailure = { error ->
           Log.e("AIRepository", "Error: ${error.message}", error)
       }
   )
   ```

## 🔍 Debug Avançado

### Habilitar Logs Detalhados

No `RetrofitClient.kt`:

```kotlin
private val loggingInterceptor = HttpLoggingInterceptor().apply {
    level = HttpLoggingInterceptor.Level.BODY // Já configurado
}
```

### Verificar Database

Use o **Database Inspector** do Android Studio:
1. Execute o app em um dispositivo/emulador
2. Vá em **View > Tool Windows > App Inspection**
3. Selecione a aba **Database Inspector**
4. Verifique as tabelas `messages` e `conversations`

### Verificar DataStore

```kotlin
// Adicione no PreferencesManager para debug
suspend fun debugSettings() {
    settingsFlow.collect { settings ->
        Log.d("PreferencesManager", "Settings: $settings")
    }
}
```

## 📋 Checklist de Verificação

Antes de reportar um bug, verifique:

- [ ] Gradle sincronizado com sucesso
- [ ] Projeto compilado sem erros
- [ ] Permissões concedidas no AndroidManifest
- [ ] API keys configuradas corretamente
- [ ] Conexão com internet ativa
- [ ] Dispositivo/emulador com Android 11+ (API 30+)
- [ ] Logs verificados no Logcat

## 🆘 Onde Buscar Ajuda

### Logs Importantes

Sempre inclua estes logs ao reportar problemas:

```bash
# Filtrar por tag
adb logcat -s "ChatViewModel"
adb logcat -s "AIRepository"
adb logcat -s "MainActivity"

# Filtrar por erro
adb logcat *:E

# Salvar logs em arquivo
adb logcat > logs.txt
```

### Informações Úteis

Ao reportar um problema, inclua:
1. Versão do Android Studio
2. Versão do Android no dispositivo
3. Logs completos do erro
4. Passos para reproduzir
5. Comportamento esperado vs. atual

## 🔄 Reset Completo

Se nada funcionar, tente um reset completo:

```bash
# 1. Limpar build
./gradlew clean

# 2. Deletar pastas de cache
rm -rf .gradle
rm -rf build
rm -rf app/build

# 3. Invalidar cache do Android Studio
# File > Invalidate Caches / Restart > Invalidate and Restart

# 4. Sync Gradle
# File > Sync Project with Gradle Files

# 5. Rebuild
# Build > Rebuild Project
```

## 📞 Suporte

Se os problemas persistirem:

1. **GitHub Issues**: https://github.com/seu-usuario/sophia/issues
2. **Discussões**: https://github.com/seu-usuario/sophia/discussions
3. **Email**: seu-email@exemplo.com

---

**Dica**: A maioria dos problemas é resolvida com um simples Gradle Sync ou Clean Build! 🚀
