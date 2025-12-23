package com.sophia.ia.presentation.chat

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sophia.ia.data.model.Attachment
import com.sophia.ia.data.model.Message
import com.sophia.ia.data.model.ProcessingStatus
import com.sophia.ia.presentation.ChatViewModel
import com.sophia.ia.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onNavigateToSettings: () -> Unit,
    onNavigateToConversations: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var showAttachmentDialog by remember { mutableStateOf(false) }

    // Launcher para galeria (imagens)
    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                val result = viewModel.fileProcessor.createAttachment(it)
                result.onSuccess { attachment ->
                    viewModel.addAttachment(attachment)
                    val sizeInfo = formatFileSize(attachment.size)
                    Toast.makeText(context, "✓ Imagem anexada ($sizeInfo)", Toast.LENGTH_SHORT).show()
                }
                result.onFailure { error ->
                    Toast.makeText(
                        context,
                        "✗ ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // Launcher para documentos (PDFs, etc)
    val documentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                val result = viewModel.fileProcessor.createAttachment(it)
                result.onSuccess { attachment ->
                    viewModel.addAttachment(attachment)
                    val typeLabel = when (attachment.type) {
                        com.sophia.ia.data.model.AttachmentType.PDF -> "PDF"
                        com.sophia.ia.data.model.AttachmentType.DOCUMENT -> "Documento"
                        com.sophia.ia.data.model.AttachmentType.AUDIO -> "Áudio"
                        com.sophia.ia.data.model.AttachmentType.VIDEO -> "Vídeo"
                        else -> "Arquivo"
                    }
                    val sizeInfo = formatFileSize(attachment.size)
                    Toast.makeText(context, "✓ $typeLabel anexado ($sizeInfo)", Toast.LENGTH_SHORT).show()
                }
                result.onFailure { error ->
                    Toast.makeText(
                        context,
                        "✗ ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // Launcher para câmera
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let {
            Toast.makeText(context, "Foto capturada! (processamento em desenvolvimento)", Toast.LENGTH_SHORT).show()
            // TODO: Converter bitmap para URI e anexar
        }
    }

    // Auto-scroll para última mensagem
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sophia") },
                navigationIcon = {
                    IconButton(onClick = onNavigateToConversations) {
                        Icon(Icons.Default.Menu, contentDescription = "Conversas")
                    }
                },
                actions = {
                    CurrentModelIndicator(uiState.messages.lastOrNull())

                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Configurações")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = uiState.messages,
                    key = { it.id }
                ) { message ->
                    MessageBubble(
                        message = message,
                        onRegenerateMessage = { msg ->
                            viewModel.regenerateMessage(msg)
                        }
                    )
                }
            }

            if (uiState.attachments.isNotEmpty()) {
                AttachmentPreviewBar(
                    attachments = uiState.attachments,
                    onRemoveAttachment = { attachment ->
                        viewModel.removeAttachment(attachment)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            MessageInputBar(
                inputText = uiState.inputText,
                onInputChange = { text -> viewModel.updateInputText(text) },
                onSendMessage = { viewModel.sendMessage(uiState.inputText) },
                onAttachClick = { showAttachmentDialog = true },
                hasAttachments = uiState.attachments.isNotEmpty(),
                attachments = uiState.attachments,
                predictedModel = viewModel.getPredictedModel(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    // Dialog para escolher tipo de anexo
    if (showAttachmentDialog) {
        AlertDialog(
            onDismissRequest = { showAttachmentDialog = false },
            title = { Text("Anexar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AttachmentOption(
                        icon = Icons.Default.PhotoLibrary,
                        text = "Galeria de Fotos",
                        onClick = {
                            showAttachmentDialog = false
                            imageLauncher.launch("image/*")
                        }
                    )
                    AttachmentOption(
                        icon = Icons.Default.PhotoCamera,
                        text = "Tirar Foto",
                        onClick = {
                            showAttachmentDialog = false
                            cameraLauncher.launch(null)
                        }
                    )
                    AttachmentOption(
                        icon = Icons.Default.Description,
                        text = "Documentos (PDF, Word, Excel)",
                        onClick = {
                            showAttachmentDialog = false
                            documentLauncher.launch("*/*")
                        }
                    )
                    AttachmentOption(
                        icon = Icons.Default.AudioFile,
                        text = "Áudio",
                        onClick = {
                            showAttachmentDialog = false
                            documentLauncher.launch("audio/*")
                        }
                    )
                    AttachmentOption(
                        icon = Icons.Default.VideoFile,
                        text = "Vídeo",
                        onClick = {
                            showAttachmentDialog = false
                            documentLauncher.launch("video/*")
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAttachmentDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun AttachmentOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
fun AttachmentPreviewBar(
    attachments: List<Attachment>,
    onRemoveAttachment: (Attachment) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        tonalElevation = 2.dp,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        LazyRow(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(attachments) { attachment ->
                AttachmentPreviewItem(
                    attachment = attachment,
                    onRemove = { onRemoveAttachment(attachment) }
                )
            }
        }
    }
}

@Composable
fun AttachmentPreviewItem(
    attachment: Attachment,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(100.dp)
            .height(100.dp)
            .clip(RoundedCornerShape(8.dp))
    ) {
        when (attachment.type) {
            com.sophia.ia.data.model.AttachmentType.IMAGE -> {
                AsyncImage(
                    model = Uri.parse(attachment.uri),
                    contentDescription = attachment.fileName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            com.sophia.ia.data.model.AttachmentType.PDF -> {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Description,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "PDF",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = formatFileSize(attachment.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            com.sophia.ia.data.model.AttachmentType.DOCUMENT -> {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Description,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "DOC",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = formatFileSize(attachment.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            com.sophia.ia.data.model.AttachmentType.AUDIO -> {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.AudioFile,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "AUDIO",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = formatFileSize(attachment.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            com.sophia.ia.data.model.AttachmentType.VIDEO -> {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.VideoFile,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "VIDEO",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = formatFileSize(attachment.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            else -> {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Description,
                            contentDescription = attachment.fileName,
                            modifier = Modifier.size(32.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(24.dp)
                .background(
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.9f),
                    shape = CircleShape
                )
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Remover",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onError
            )
        }
    }
}

@Composable
fun CurrentModelIndicator(lastMessage: Message?) {
    val modelIcon = when (lastMessage?.modelUsed?.name) {
        "GROQ_LLAMA_70B" -> "G"
        "GEMINI_FLASH" -> "Gem"
        "CLAUDE_SONNET", "CLAUDE_OPUS" -> "C"
        else -> "?"
    }

    if (lastMessage != null && !lastMessage.isFromUser) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.padding(end = 8.dp)
        ) {
            Text(
                text = modelIcon,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun MessageBubble(
    message: Message,
    onRegenerateMessage: ((Message) -> Unit)? = null
) {
    val isUser = message.isFromUser
    val alignment = if (isUser) Alignment.End else Alignment.Start
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var showMenu by remember { mutableStateOf(false) }

    val backgroundColor = if (isUser) {
        if (isDarkTheme) UserMessageDark else UserMessageLight
    } else {
        if (isDarkTheme) AssistantMessageDark else AssistantMessageLight
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        if (!isUser) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "S",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sophia",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                message.modelUsed?.let { modelType ->
                    Spacer(modifier = Modifier.width(6.dp))
                    ModelBadge(modelType = modelType)
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = if (isUser) 16.dp else 4.dp,
                topEnd = if (isUser) 4.dp else 16.dp,
                bottomStart = 16.dp,
                bottomEnd = 16.dp
            ),
            color = backgroundColor,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .combinedClickable(
                    onClick = {},
                    onLongClick = { showMenu = true }
                )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (message.processingStatus == ProcessingStatus.PROCESSING) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = ProcessingColor
                        )
                        Text(
                            text = message.statusMessage ?: "Processando...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isUser) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                } else {
                    val contentColor = if (isUser) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }

                    LinkifiedMessageText(
                        text = message.content,
                        textColor = contentColor,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    // Mostrar anexos no histórico
                    if (message.attachments.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = contentColor.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(8.dp))

                        MessageAttachmentsPreview(
                            attachments = message.attachments,
                            contentColor = contentColor
                        )
                    }

                    if (message.sources.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(8.dp))

                        Column {
                            Text(
                                text = "Fontes:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            message.sources.take(3).forEach { source ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .clickable {
                                            val resolvedUrl = resolveBrowsableUrl(source.url, source.title)
                                            if (resolvedUrl == null) {
                                                Toast.makeText(context, "Link indisponível", Toast.LENGTH_SHORT).show()
                                                return@clickable
                                            }
                                            try {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(resolvedUrl))
                                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                context.startActivity(intent)
                                            } catch (_: Exception) {
                                                Toast.makeText(context, "Erro ao abrir link", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                ) {
                                    Icon(
                                        Icons.Default.Link,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = source.title.ifBlank { source.url },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        Icons.Default.OpenInNew,
                                        contentDescription = "Abrir",
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatTimestamp(message.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUser) {
                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }

        // Menu de contexto (copiar, compartilhar, regenerar)
        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            DropdownMenuItem(
                text = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(20.dp))
                        Text("Copiar")
                    }
                },
                onClick = {
                    clipboardManager.setText(AnnotatedString(message.content))
                    Toast.makeText(context, "✓ Copiado!", Toast.LENGTH_SHORT).show()
                    showMenu = false
                }
            )

            DropdownMenuItem(
                text = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(20.dp))
                        Text("Compartilhar")
                    }
                },
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, message.content)
                    }
                    context.startActivity(Intent.createChooser(intent, "Compartilhar mensagem"))
                    showMenu = false
                }
            )

            // Opção de regenerar apenas para mensagens da IA
            if (!isUser && onRegenerateMessage != null && message.processingStatus == ProcessingStatus.COMPLETED) {
                DropdownMenuItem(
                    text = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                            Text("Regenerar")
                        }
                    },
                    onClick = {
                        onRegenerateMessage(message)
                        showMenu = false
                    }
                )
            }
        }
    }
}

@Composable
fun ModelBadge(modelType: com.sophia.ia.data.model.AIModelType) {
    val (text, color) = when (modelType) {
        com.sophia.ia.data.model.AIModelType.GROQ_LLAMA_70B -> "Groq" to MaterialTheme.colorScheme.tertiary
        com.sophia.ia.data.model.AIModelType.GEMINI_FLASH -> "Gemini 2.5" to MaterialTheme.colorScheme.secondary
        com.sophia.ia.data.model.AIModelType.CLAUDE_SONNET -> "Sonnet 4.5" to MaterialTheme.colorScheme.primary
        com.sophia.ia.data.model.AIModelType.CLAUDE_OPUS -> "Opus 4.5" to MaterialTheme.colorScheme.error
    }
    
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Composable
private fun LinkifiedMessageText(
    text: String,
    textColor: androidx.compose.ui.graphics.Color,
    style: androidx.compose.ui.text.TextStyle
) {
    val context = LocalContext.current
    val linkColor = MaterialTheme.colorScheme.primary

    val annotated = remember(text, linkColor, textColor) {
        buildAnnotatedString {
            parseMarkdownAndLinks(text, linkColor, textColor)
        }
    }

    val textStyle = LocalTextStyle.current.merge(style).copy(color = textColor)
    
    ClickableText(
        text = annotated,
        style = textStyle,
        onClick = { offset ->
            annotated.getStringAnnotations(tag = "URL", start = offset, end = offset)
                .firstOrNull()
                ?.item
                ?.let { url ->
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Erro ao abrir link", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    )
}

private fun resolveBrowsableUrl(primaryUrl: String, fallbackText: String): String? {
    val primary = primaryUrl.trim()
    if (isBrowsableSourceUrl(primary)) return primary

    val extracted = extractFirstUrl(fallbackText)
    if (extracted != null && isBrowsableSourceUrl(extracted)) return extracted

    return null
}

private fun extractFirstUrl(text: String): String? {
    return Regex("https?://\\S+")
        .find(text)
        ?.value
        ?.trim()
        ?.trimEnd('.', ',', ')', ']', '"', '\'', ';')
}

private fun isBrowsableSourceUrl(url: String): Boolean {
    if (url.isBlank()) return false
    if (!url.startsWith("http://") && !url.startsWith("https://")) return false
    if (url.contains("/grounding-api-redirect")) return false
    return true
}

/**
 * Parser de Markdown simples com suporte a links
 */
private fun AnnotatedString.Builder.parseMarkdownAndLinks(
    text: String,
    linkColor: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color
) {
    val lines = text.split("\n")
    var inCodeBlock = false
    val codeBlockColor = textColor.copy(alpha = 0.8f)

    lines.forEachIndexed { index, line ->
        if (index > 0) append("\n")

        // Detecta blocos de código (```)
        if (line.trim().startsWith("```")) {
            inCodeBlock = !inCodeBlock
            if (!inCodeBlock && line.trim().length > 3) {
                // Linha com ``` e código na mesma linha
                val code = line.substring(line.indexOf("```") + 3)
                withStyle(SpanStyle(
                    background = codeBlockColor.copy(alpha = 0.1f),
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )) {
                    append(code)
                }
            }
            return@forEachIndexed
        }

        if (inCodeBlock) {
            // Dentro de bloco de código
            withStyle(SpanStyle(
                background = codeBlockColor.copy(alpha = 0.1f),
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                color = codeBlockColor
            )) {
                append(line)
            }
            return@forEachIndexed
        }

        // Processa linha normal com markdown inline
        var currentIndex = 0
        val processedLine = line

        // Regex para detectar padrões markdown e links
        val patterns = listOf(
            "\\*\\*(.+?)\\*\\*" to "BOLD",           // **negrito**
            "\\*(.+?)\\*" to "ITALIC",               // *itálico*
            "`(.+?)`" to "CODE",                     // `código`
            "(https?://\\S+|www\\.\\S+)" to "LINK"  // links
        )

        val matches = mutableListOf<Triple<IntRange, String, String>>()

        patterns.forEach { (pattern, type) ->
            Regex(pattern).findAll(processedLine).forEach { match ->
                matches.add(Triple(match.range, type, match.value))
            }
        }

        // Ordena matches por posição
        matches.sortBy { it.first.first }

        if (matches.isEmpty()) {
            append(processedLine)
            return@forEachIndexed
        }

        var lastIndex = 0
        matches.forEach { (range, type, value) ->
            // Adiciona texto antes do match
            if (range.first > lastIndex) {
                append(processedLine.substring(lastIndex, range.first))
            }

            when (type) {
                "BOLD" -> {
                    val content = value.removeSurrounding("**")
                    withStyle(SpanStyle(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                        append(content)
                    }
                }
                "ITALIC" -> {
                    val content = value.removeSurrounding("*")
                    withStyle(SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)) {
                        append(content)
                    }
                }
                "CODE" -> {
                    val content = value.removeSurrounding("`")
                    withStyle(SpanStyle(
                        background = codeBlockColor.copy(alpha = 0.1f),
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        color = codeBlockColor
                    )) {
                        append(content)
                    }
                }
                "LINK" -> {
                    val trimmedEndChars = charArrayOf('.', ',', ')', ']', '"', '\'', ';')
                    val raw = value.trimEnd(*trimmedEndChars)
                    val url = if (raw.startsWith("http://") || raw.startsWith("https://")) raw else "https://$raw"

                    val linkStart = length
                    append(raw)
                    val linkEnd = length

                    addStyle(
                        SpanStyle(
                            color = linkColor,
                            textDecoration = TextDecoration.Underline
                        ),
                        start = linkStart,
                        end = linkEnd
                    )
                    addStringAnnotation(
                        tag = "URL",
                        annotation = url,
                        start = linkStart,
                        end = linkEnd
                    )
                }
            }

            lastIndex = range.last + 1
        }

        // Adiciona texto restante
        if (lastIndex < processedLine.length) {
            append(processedLine.substring(lastIndex))
        }
    }
}

private fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "${bytes}B"
        bytes < 1024 * 1024 -> "${bytes / 1024}KB"
        else -> "${bytes / (1024 * 1024)}MB"
    }
}

@Composable
fun MessageAttachmentsPreview(
    attachments: List<Attachment>,
    contentColor: androidx.compose.ui.graphics.Color
) {
    var selectedImageUri by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Anexos:",
            style = MaterialTheme.typography.labelSmall,
            color = contentColor.copy(alpha = 0.7f)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(attachments) { attachment ->
                MessageAttachmentChip(
                    attachment = attachment,
                    contentColor = contentColor,
                    onClick = {
                        if (attachment.type == com.sophia.ia.data.model.AttachmentType.IMAGE) {
                            selectedImageUri = attachment.uri
                        }
                    }
                )
            }
        }
    }

    // Preview de imagem em tela cheia
    selectedImageUri?.let { uri ->
        ImagePreviewDialog(
            imageUri = uri,
            onDismiss = { selectedImageUri = null }
        )
    }
}

@Composable
fun MessageAttachmentChip(
    attachment: Attachment,
    contentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = contentColor.copy(alpha = 0.1f),
        modifier = Modifier.height(60.dp)
    ) {
        when (attachment.type) {
            com.sophia.ia.data.model.AttachmentType.IMAGE -> {
                Box(modifier = Modifier.width(60.dp)) {
                    AsyncImage(
                        model = Uri.parse(attachment.uri),
                        contentDescription = attachment.fileName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    // Ícone de zoom
                    Icon(
                        Icons.Default.ZoomIn,
                        contentDescription = "Ver imagem",
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .size(16.dp),
                        tint = Color.White
                    )
                }
            }
            else -> {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        when (attachment.type) {
                            com.sophia.ia.data.model.AttachmentType.PDF -> Icons.Default.PictureAsPdf
                            com.sophia.ia.data.model.AttachmentType.AUDIO -> Icons.Default.AudioFile
                            com.sophia.ia.data.model.AttachmentType.VIDEO -> Icons.Default.VideoFile
                            else -> Icons.Default.Description
                        },
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = contentColor
                    )
                    Column {
                        Text(
                            text = attachment.fileName.take(15) + if (attachment.fileName.length > 15) "..." else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                            maxLines = 1
                        )
                        Text(
                            text = formatFileSize(attachment.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ImagePreviewDialog(
    imageUri: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable { onDismiss() }
        ) {
            AsyncImage(
                model = Uri.parse(imageUri),
                contentDescription = "Preview",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )

            // Botão de fechar
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Fechar",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}
