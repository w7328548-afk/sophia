package com.sophia.ia.presentation.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.graphics.luminance
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sophia.ia.data.model.AIModelType
import com.sophia.ia.data.model.Attachment
import com.sophia.ia.ui.theme.ActionButtonDark
import com.sophia.ia.ui.theme.ActionButtonLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageInputBar(
    inputText: String,
    onInputChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    onAttachClick: () -> Unit,
    hasAttachments: Boolean,
    attachments: List<Attachment>,
    predictedModel: AIModelType?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        tonalElevation = 3.dp,
        shadowElevation = 8.dp
    ) {
        Column {
            // Indicador de modelo previsto (aparece quando há conteúdo ou anexos)
            AnimatedVisibility(
                visible = inputText.isNotBlank() || hasAttachments,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                predictedModel?.let { model ->
                    ModelPreviewIndicator(
                        modelType = model,
                        hasImage = attachments.any { it.type == com.sophia.ia.data.model.AttachmentType.IMAGE }
                    )
                }
            }

            // Indicador de anexos (se houver)
            if (hasAttachments) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.Image,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${attachments.size} ${if (attachments.size == 1) "arquivo" else "arquivos"}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            // Barra de entrada principal
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Botão de anexar
                IconButton(
                    onClick = onAttachClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Anexar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                // Campo de texto
                OutlinedTextField(
                    value = inputText,
                    onValueChange = onInputChange,
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            text = "O que você precisa hoje?",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    maxLines = 5
                )

                // Botão de enviar
                FloatingActionButton(
                    onClick = {
                        if (inputText.isNotBlank() || hasAttachments) {
                            onSendMessage()
                        }
                    },
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    containerColor = if (MaterialTheme.colorScheme.background.luminance() > 0.5) {
                        ActionButtonLight
                    } else {
                        ActionButtonDark
                    },
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 8.dp
                    )
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = "Enviar",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun ModelPreviewIndicator(
    modelType: AIModelType,
    hasImage: Boolean
) {
    val (text, color, icon) = when (modelType) {
        AIModelType.GROQ_LLAMA_70B -> Triple(
            "Groq Llama",
            MaterialTheme.colorScheme.tertiary,
            Icons.Default.Speed
        )
        AIModelType.GEMINI_FLASH -> Triple(
            if (hasImage) "Gemini 2.5 👁️" else "Gemini 2.5",
            MaterialTheme.colorScheme.secondary,
            if (hasImage) Icons.Default.RemoveRedEye else Icons.Default.AutoAwesome
        )
        AIModelType.CLAUDE_SONNET -> Triple(
            if (hasImage) "Sonnet 4.5 👁️" else "Sonnet 4.5",
            MaterialTheme.colorScheme.primary,
            if (hasImage) Icons.Default.RemoveRedEye else Icons.Default.Psychology
        )
        AIModelType.CLAUDE_OPUS -> Triple(
            if (hasImage) "Opus 4.5 👁️" else "Opus 4.5",
            MaterialTheme.colorScheme.error,
            if (hasImage) Icons.Default.RemoveRedEye else Icons.Default.Psychology
        )
    }
    
    Surface(
        shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
        color = color.copy(alpha = 0.15f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = color
            )
            Text(
                text = "Usando: $text",
                style = MaterialTheme.typography.labelMedium,
                color = color
            )
            if (hasImage) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = color.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "Visão Ativa",
                        style = MaterialTheme.typography.labelSmall,
                        color = color,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
