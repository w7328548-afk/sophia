package com.sophia.ia.presentation.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sophia.ia.data.model.AIModelType
import com.sophia.ia.data.model.AppSettings
import com.sophia.ia.data.model.FontSize
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onNavigateBack: () -> Unit,
    onClearHistory: () -> Unit = {},
    onCheckTermuxAvailability: suspend () -> Boolean = { false }
) {
    var showApiKeyDialog by remember { mutableStateOf<String?>(null) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var isTermuxAvailable by remember { mutableStateOf(false) }
    var showTermuxExamples by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            // Re-check Termux availability after permission changes
            coroutineScope.launch {
                isTermuxAvailable = onCheckTermuxAvailability()
            }
        }
    )

    // Verifica disponibilidade do Termux ao abrir
    LaunchedEffect(Unit) {
        isTermuxAvailable = onCheckTermuxAvailability()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configurações") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Seção de APIs
            SettingsSection(title = "Chaves de API") {
                ApiKeyItem(
                    provider = "Groq",
                    hasKey = settings.groqApiKey.isNotEmpty(),
                    onClick = { showApiKeyDialog = "groq" }
                )
                ApiKeyItem(
                    provider = "Gemini",
                    hasKey = settings.geminiApiKey.isNotEmpty(),
                    onClick = { showApiKeyDialog = "gemini" }
                )
                ApiKeyItem(
                    provider = "Claude",
                    hasKey = settings.claudeApiKey.isNotEmpty(),
                    onClick = { showApiKeyDialog = "claude" }
                )
            }

            Divider()

            // Seção de Modelos
            SettingsSection(title = "Modelos") {
                // Seleção Manual (para testes)
                Text(
                    text = "Modo de Teste - Forçar Modelo",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Selecione um modelo específico para testar. Isso ignora o modo econômico e a seleção inteligente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Opção "Automático"
                    ModelSelectionItem(
                        name = "Automático (Recomendado)",
                        description = "Usa seleção inteligente de modelos",
                        isSelected = settings.manualModelSelection == null,
                        onClick = {
                            onUpdateSettings(settings.copy(manualModelSelection = null))
                        },
                        icon = Icons.Default.AutoAwesome
                    )
                    
                    // Groq
                    ModelSelectionItem(
                        name = "Groq Llama 3.3 70B",
                        description = "Velocidade máxima • Gratuito",
                        isSelected = settings.manualModelSelection == AIModelType.GROQ_LLAMA_70B,
                        onClick = {
                            onUpdateSettings(settings.copy(manualModelSelection = AIModelType.GROQ_LLAMA_70B))
                        },
                        enabled = settings.groqApiKey.isNotEmpty(),
                        icon = Icons.Default.Speed
                    )
                    
                    // Gemini Flash
                    ModelSelectionItem(
                        name = "Gemini 2.5 Flash",
                        description = "Melhor custo-benefício • 1M tokens • Gratuito",
                        isSelected = settings.manualModelSelection == AIModelType.GEMINI_FLASH,
                        onClick = {
                            onUpdateSettings(settings.copy(manualModelSelection = AIModelType.GEMINI_FLASH))
                        },
                        enabled = settings.geminiApiKey.isNotEmpty(),
                        icon = Icons.Default.FlashOn
                    )
                    
                    // Claude Sonnet
                    ModelSelectionItem(
                        name = "Claude Sonnet 4.5",
                        description = "Excelente em código • Pago",
                        isSelected = settings.manualModelSelection == AIModelType.CLAUDE_SONNET,
                        onClick = {
                            onUpdateSettings(settings.copy(manualModelSelection = AIModelType.CLAUDE_SONNET))
                        },
                        enabled = settings.claudeApiKey.isNotEmpty(),
                        icon = Icons.Default.Code
                    )
                    
                    // Claude Opus
                    ModelSelectionItem(
                        name = "Claude Opus 4.5",
                        description = "Máxima inteligência • Mais caro",
                        isSelected = settings.manualModelSelection == AIModelType.CLAUDE_OPUS,
                        onClick = {
                            onUpdateSettings(settings.copy(manualModelSelection = AIModelType.CLAUDE_OPUS))
                        },
                        enabled = settings.claudeApiKey.isNotEmpty(),
                        icon = Icons.Default.Psychology
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Modo Econômico (só ativo quando em modo automático)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Modo Econômico",
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (settings.manualModelSelection != null) {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        Text(
                            text = if (settings.manualModelSelection != null) {
                                "Desabilitado no modo de teste manual"
                            } else {
                                "Usa Groq/Gemini sempre que possível"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.economyModeEnabled,
                        onCheckedChange = {
                            onUpdateSettings(settings.copy(economyModeEnabled = it))
                        },
                        enabled = settings.manualModelSelection == null
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Modelo diário padrão (só ativo quando modo econômico está desabilitado)
                if (!settings.economyModeEnabled && settings.manualModelSelection == null) {
                    Text(
                        text = "Modelo diário padrão",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ModelSelectionItem(
                            name = "Groq Llama 70B",
                            description = "Rápido e gratuito",
                            isSelected = settings.defaultDailyModel == AIModelType.GROQ_LLAMA_70B,
                            onClick = {
                                onUpdateSettings(settings.copy(defaultDailyModel = AIModelType.GROQ_LLAMA_70B))
                            }
                        )
                        ModelSelectionItem(
                            name = "Gemini Flash",
                            description = "Multimodal e gratuito",
                            isSelected = settings.defaultDailyModel == AIModelType.GEMINI_FLASH,
                            onClick = {
                                onUpdateSettings(settings.copy(defaultDailyModel = AIModelType.GEMINI_FLASH))
                            }
                        )
                    }
                }
            }

            Divider()

            // Seção de Recursos
            SettingsSection(title = "Recursos") {
                // Pesquisa Web
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pesquisa Web",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Busca informações atualizadas na internet",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.enableWebSearch,
                        onCheckedChange = {
                            onUpdateSettings(settings.copy(enableWebSearch = it))
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 🦸 Super Poderes Termux API
                TermuxSettingsCard(
                    isTermuxAvailable = isTermuxAvailable,
                    onCheckAvailability = {
                        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                            isTermuxAvailable = onCheckTermuxAvailability()
                        }
                    },
                    showRequestLocationPermission = true,
                    onRequestLocationPermission = {
                        // Solicitar permissões necessárias
                        permissionLauncher.launch(arrayOf(
                            android.Manifest.permission.ACCESS_FINE_LOCATION,
                            android.Manifest.permission.ACCESS_COARSE_LOCATION
                        ))
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Botão de exemplos
                OutlinedButton(
                    onClick = { showTermuxExamples = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ver exemplos de comandos")
                }
            }

            Divider()

            // Seção de Aparência
            SettingsSection(title = "Aparência") {
                // Tamanho da fonte
                Text(
                    text = "Tamanho da fonte",
                    style = MaterialTheme.typography.bodyLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FontSize.values().forEach { fontSize ->
                        FilterChip(
                            selected = settings.fontSize == fontSize,
                            onClick = {
                                onUpdateSettings(settings.copy(fontSize = fontSize))
                            },
                            label = {
                                Text(
                                    when (fontSize) {
                                        FontSize.SMALL -> "Pequeno"
                                        FontSize.MEDIUM -> "Médio"
                                        FontSize.LARGE -> "Grande"
                                    }
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Notificações
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notificações",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Switch(
                        checked = settings.enableNotifications,
                        onCheckedChange = {
                            onUpdateSettings(settings.copy(enableNotifications = it))
                        }
                    )
                }
            }

            Divider()

            // Seção de Dados
            SettingsSection(title = "Dados") {
                OutlinedButton(
                    onClick = { /* TODO: Exportar conversas */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Exportar conversas")
                }

                OutlinedButton(
                    onClick = { showClearHistoryDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Limpar histórico")
                }
            }
        }
    }

    // Dialog para inserir API Key
    showApiKeyDialog?.let { provider ->
        ApiKeyDialog(
            provider = provider,
            currentKey = when (provider) {
                "groq" -> settings.groqApiKey
                "gemini" -> settings.geminiApiKey
                "claude" -> settings.claudeApiKey
                else -> ""
            },
            onDismiss = { showApiKeyDialog = null },
            onSave = { newKey ->
                val updatedSettings = when (provider) {
                    "groq" -> settings.copy(groqApiKey = newKey)
                    "gemini" -> settings.copy(geminiApiKey = newKey)
                    "claude" -> settings.copy(claudeApiKey = newKey)
                    else -> settings
                }
                onUpdateSettings(updatedSettings)
                showApiKeyDialog = null
            }
        )
    }

    // Dialog de exemplos Termux
    if (showTermuxExamples) {
        TermuxExamplesDialog(
            onDismiss = { showTermuxExamples = false }
        )
    }

    // Dialog para confirmação de limpar histórico
    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = {
                Text("Limpar histórico")
            },
            text = {
                Text("Tem certeza que deseja limpar todo o histórico de conversas? Esta ação não pode ser desfeita.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearHistoryDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Limpar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        content()
    }
}

@Composable
fun ApiKeyItem(
    provider: String,
    hasKey: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = provider,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = if (hasKey) "Configurado" else "Não configurado",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (hasKey) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
            Icon(
                if (hasKey) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = null,
                tint = if (hasKey) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }
    }
}

@Composable
fun ModelSelectionItem(
    name: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        enabled = enabled,
        color = when {
            !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            isSelected -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
        }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ícone opcional
            icon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = when {
                        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        isSelected -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                    }
                )
                Text(
                    text = if (!enabled) {
                        "API Key não configurada"
                    } else {
                        description
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (!enabled) {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            
            if (isSelected && enabled) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            } else if (!enabled) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun ApiKeyDialog(
    provider: String,
    currentKey: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var apiKey by remember { mutableStateOf(currentKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chave de API - $provider") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Insira sua chave de API do $provider:",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("sk-...") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(apiKey) },
                enabled = apiKey.isNotBlank()
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
