# Arquitetura do Sophia

## Visão Geral

O Sophia segue uma arquitetura limpa e moderna, baseada nas melhores práticas do desenvolvimento Android:

- **MVVM (Model-View-ViewModel)** para separação de responsabilidades
- **Clean Architecture** com camadas bem definidas
- **Single Source of Truth** com Room Database
- **Reactive Programming** com Kotlin Flows
- **Dependency Injection** manual (pode ser migrado para Hilt/Koin)

## Estrutura de Camadas

```
┌─────────────────────────────────────────┐
│         Presentation Layer              │
│  (UI com Jetpack Compose + ViewModels)  │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│          Domain Layer                   │
│  (Business Logic + Use Cases)           │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│           Data Layer                    │
│  (Repositories + Data Sources)          │
└─────────────────────────────────────────┘
```

## Camada de Apresentação (Presentation)

### Responsabilidades
- Renderizar UI com Jetpack Compose
- Gerenciar estado da UI
- Reagir a eventos do usuário
- Observar mudanças de dados

### Componentes Principais

#### ChatViewModel
```kotlin
class ChatViewModel : AndroidViewModel {
    - Gerencia estado do chat
    - Coordena envio de mensagens
    - Seleciona modelo de IA apropriado
    - Processa respostas assíncronas
}
```

#### Telas (Screens)
- **ChatScreen**: Interface principal de conversação
- **SettingsScreen**: Configurações do app
- **OnboardingScreen**: Primeira execução
- **MessageInputBar**: Barra de entrada com anexos

### Fluxo de Dados
```
User Action → ViewModel → Domain Layer → Data Layer
                ↓
            UI State ← Flow/LiveData ← Repository
```

## Camada de Domínio (Domain)

### Responsabilidades
- Lógica de negócio pura
- Regras de seleção de modelos
- Processamento de arquivos
- Orquestração de APIs

### Componentes Principais

#### ModelSelector
```kotlin
class ModelSelector {
    fun selectModel(
        userMessage: String,
        attachments: List<Attachment>,
        settings: AppSettings,
        forceClaudeMode: Boolean
    ): AIModel
}
```

**Algoritmo de Seleção:**
1. Verifica modo Claude forçado
2. Analisa complexidade da mensagem
3. Considera tipo de anexos
4. Detecta necessidade de busca web
5. Retorna modelo mais econômico adequado

#### AIRepository
```kotlin
class AIRepository {
    suspend fun sendToGroq(...): Result<AIResponse>
    suspend fun sendToGemini(...): Result<AIResponse>
    suspend fun sendToClaude(...): Result<AIResponse>
}
```

#### FileProcessor
```kotlin
class FileProcessor {
    suspend fun processFile(uri: Uri, mimeType: String): Result<ProcessedFile>
    - Extrai texto de PDFs
    - Converte imagens para base64
    - Processa documentos Office
}
```

## Camada de Dados (Data)

### Responsabilidades
- Persistência local (Room + DataStore)
- Comunicação com APIs remotas (Retrofit)
- Cache e sincronização
- Conversão de dados

### Componentes Principais

#### Local Data Sources

**Room Database**
```kotlin
@Database(entities = [Message::class, Conversation::class])
abstract class AppDatabase : RoomDatabase {
    abstract fun messageDao(): MessageDao
    abstract fun conversationDao(): ConversationDao
}
```

**DataStore (Preferences)**
```kotlin
class PreferencesManager {
    val settingsFlow: Flow<AppSettings>
    suspend fun updateSettings(settings: AppSettings)
}
```

#### Remote Data Sources

**Groq API**
```kotlin
interface GroqApiService {
    @POST("openai/v1/chat/completions")
    suspend fun createChatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: GroqChatRequest
    ): GroqChatResponse
}
```

**Gemini API**
```kotlin
interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}
```

**Claude API**
```kotlin
interface ClaudeApiService {
    @POST("v1/messages")
    suspend fun createMessage(
        @Header("x-api-key") apiKey: String,
        @Body request: ClaudeRequest
    ): ClaudeResponse
}
```

## Modelos de Dados

### Message
```kotlin
@Entity(tableName = "messages")
data class Message(
    val id: Long,
    val conversationId: Long,
    val content: String,
    val isFromUser: Boolean,
    val timestamp: Long,
    val modelUsed: AIModelType?,
    val attachments: List<Attachment>,
    val sources: List<WebSource>,
    val processingStatus: ProcessingStatus
)
```

### Conversation
```kotlin
@Entity(tableName = "conversations")
data class Conversation(
    val id: Long,
    val title: String,
    val category: ConversationCategory,
    val createdAt: Long,
    val updatedAt: Long,
    val forceClaudeMode: Boolean
)
```

### AIModel
```kotlin
data class AIModel(
    val type: AIModelType,
    val displayName: String,
    val costPerToken: Double,
    val speedRating: Int,
    val intelligenceRating: Int,
    val supportsVision: Boolean,
    val supportsFiles: Boolean,
    val supportsWebSearch: Boolean
)
```

## Fluxo de Envio de Mensagem

```
1. Usuário digita mensagem
   ↓
2. ChatViewModel.sendMessage()
   ↓
3. Salva mensagem do usuário no Room
   ↓
4. ModelSelector.selectModel()
   - Analisa complexidade
   - Verifica anexos
   - Retorna modelo ideal
   ↓
5. AIRepository.sendTo[Groq|Gemini|Claude]()
   - Monta request
   - Envia para API
   - Processa resposta
   ↓
6. Salva resposta da IA no Room
   ↓
7. UI atualiza automaticamente via Flow
```

## Gerenciamento de Estado

### UI State
```kotlin
data class ChatUiState(
    val conversations: List<Conversation>,
    val currentConversationId: Long?,
    val messages: List<Message>,
    val inputText: String,
    val attachments: List<Attachment>,
    val isLoading: Boolean
)
```

### State Flow
```kotlin
private val _uiState = MutableStateFlow(ChatUiState())
val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

// Atualização
_uiState.update { it.copy(inputText = newText) }
```

## Navegação

### Navigation Graph
```kotlin
sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Chat : Screen("chat")
    object Settings : Screen("settings")
}

NavHost(navController, startDestination) {
    composable(Screen.Onboarding.route) { OnboardingScreen() }
    composable(Screen.Chat.route) { ChatScreen() }
    composable(Screen.Settings.route) { SettingsScreen() }
}
```

## Tratamento de Erros

### Result Pattern
```kotlin
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
}

// Uso
result.fold(
    onSuccess = { data -> /* processar */ },
    onFailure = { error -> /* tratar erro */ }
)
```

## Otimizações de Performance

### 1. Lazy Loading
- Mensagens carregadas sob demanda
- Paginação de conversas antigas

### 2. Caching
- Room como cache local
- Imagens em cache com Coil

### 3. Coroutines
- Operações assíncronas não bloqueantes
- Dispatchers apropriados (IO, Main, Default)

### 4. Compose Optimization
- `remember` para evitar recomposições
- `LaunchedEffect` para side effects
- `derivedStateOf` para estados derivados

## Segurança

### 1. API Keys
- Armazenadas em DataStore (criptografado)
- Nunca expostas em logs
- Não commitadas no Git

### 2. Dados do Usuário
- Armazenamento local apenas
- Sem telemetria ou analytics
- Backup opcional

## Testes (Planejado)

### Unit Tests
- ViewModels
- ModelSelector
- FileProcessor

### Integration Tests
- Room DAOs
- API Services

### UI Tests
- Compose UI Tests
- Navigation flows

## Melhorias Futuras

1. **Dependency Injection**: Migrar para Hilt
2. **Offline First**: Sincronização inteligente
3. **Streaming**: Respostas em tempo real
4. **Multi-threading**: WorkManager para tarefas pesadas
5. **Modularização**: Feature modules separados
