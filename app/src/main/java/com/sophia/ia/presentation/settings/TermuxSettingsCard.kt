package com.sophia.ia.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sophia.ia.data.model.TermuxCommand

/**
 * Card de configurações e informações sobre Termux API
 */
@Composable
fun TermuxSettingsCard(
    isTermuxAvailable: Boolean,
    onCheckAvailability: () -> Unit,
    modifier: Modifier = Modifier,
    // Se true, mostra botão para solicitar permissão de localização
    showRequestLocationPermission: Boolean = false,
    onRequestLocationPermission: () -> Unit = {}
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isTermuxAvailable) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.errorContainer
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isTermuxAvailable) {
                            Icons.Default.CheckCircle
                        } else {
                            Icons.Default.Warning
                        },
                        contentDescription = null,
                        tint = if (isTermuxAvailable) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                    Text(
                        text = "🦸 Super Poderes Termux",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(onClick = onCheckAvailability) {
                    Text("Verificar")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Status
            Text(
                text = if (isTermuxAvailable) {
                    "✅ Termux API disponível e funcionando!"
                } else {
                    "⚠️ Termux API não detectado"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (isTermuxAvailable) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onErrorContainer
                }
            )

            if (!isTermuxAvailable) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Para ativar os super poderes:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = """
                        1. Instale Termux (F-Droid ou GitHub)
                        2. Instale Termux:API (F-Droid ou GitHub)
                        3. Conceda as permissões necessárias
                        4. Clique em "Verificar" novamente
                    """.trimIndent(),
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(8.dp))
                if (showRequestLocationPermission) {
                    OutlinedButton(
                        onClick = onRequestLocationPermission,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Conceder permissão de localização")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de comandos disponíveis
            var showCommands by remember { mutableStateOf(false) }

            TextButton(
                onClick = { showCommands = !showCommands },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (showCommands) "Ocultar comandos" else "Ver comandos disponíveis",
                    style = MaterialTheme.typography.bodySmall
                )
                Icon(
                    imageVector = if (showCommands) {
                        Icons.Default.KeyboardArrowUp
                    } else {
                        Icons.Default.KeyboardArrowDown
                    },
                    contentDescription = null
                )
            }

            if (showCommands) {
                Spacer(modifier = Modifier.height(8.dp))
                TermuxCommandsList()
            }
        }
    }
}

@Composable
private fun TermuxCommandsList() {
    val commandCategories = mapOf(
        "📍 Localização" to listOf(
            TermuxCommand.LOCATION to "Pergunte: 'Onde estou?'"
        ),
        "🔋 Sistema" to listOf(
            TermuxCommand.BATTERY to "Pergunte: 'Como está a bateria?'",
            TermuxCommand.WIFI_CONNECTION_INFO to "Pergunte: 'Info do WiFi'",
            TermuxCommand.SENSOR_LIST to "Pergunte: 'Listar sensores'"
        ),
        "📱 Comunicação" to listOf(
            TermuxCommand.SMS_SEND to "Diga: 'Enviar SMS para...'",
            TermuxCommand.CONTACT_LIST to "Pergunte: 'Listar contatos'",
            TermuxCommand.CALL_LOG to "Pergunte: 'Histórico de chamadas'"
        ),
        "🎨 Interface" to listOf(
            TermuxCommand.NOTIFICATION to "Diga: 'Criar notificação...'",
            TermuxCommand.TOAST to "Diga: 'Mostrar toast...'",
            TermuxCommand.VIBRATE to "Diga: 'Vibrar'"
        ),
        "🎤 Áudio" to listOf(
            TermuxCommand.TTS_SPEAK to "Diga: 'Falar olá mundo'",
            TermuxCommand.VOLUME to "Diga: 'Controlar volume'"
        ),
        "📸 Câmera" to listOf(
            TermuxCommand.CAMERA_PHOTO to "Diga: 'Tirar foto'",
            TermuxCommand.TORCH to "Diga: 'Ligar lanterna'"
        ),
        "📋 Outros" to listOf(
            TermuxCommand.CLIPBOARD_GET to "Pergunte: 'O que tem no clipboard?'",
            TermuxCommand.BRIGHTNESS to "Diga: 'Ajustar brilho'",
            TermuxCommand.SHARE to "Diga: 'Compartilhar...'"
        )
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        commandCategories.forEach { (category, commands) ->
            Text(
                text = category,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            commands.forEach { (command, example) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Column {
                        Text(
                            text = command.description,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = example,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dialog com exemplos de uso
 */
@Composable
fun TermuxExamplesDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("🦸 Exemplos de Super Poderes")
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    ExampleCard(
                        title = "📍 Localização",
                        examples = listOf(
                            "Onde estou?",
                            "Qual minha localização?",
                            "Me dê minhas coordenadas GPS"
                        )
                    )
                }

                item {
                    ExampleCard(
                        title = "🔋 Bateria",
                        examples = listOf(
                            "Como está a bateria?",
                            "Quanto de carga tenho?",
                            "Status da bateria"
                        )
                    )
                }

                item {
                    ExampleCard(
                        title = "📱 SMS",
                        examples = listOf(
                            "Enviar SMS para João dizendo que estou atrasado",
                            "Mandar mensagem para Maria"
                        )
                    )
                }

                item {
                    ExampleCard(
                        title = "🎤 Falar",
                        examples = listOf(
                            "Falar olá mundo",
                            "Dizer em voz alta bom dia",
                            "Ler para mim esta mensagem"
                        )
                    )
                }

                item {
                    ExampleCard(
                        title = "📸 Câmera",
                        examples = listOf(
                            "Tirar foto",
                            "Selfie",
                            "Ligar lanterna"
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Entendi")
            }
        }
    )
}

@Composable
private fun ExampleCard(
    title: String,
    examples: List<String>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        examples.forEach { example ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "💬",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "\"$example\"",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
