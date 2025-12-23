package com.sophia.ia.presentation.onboarding

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sophia.ia.data.model.AppSettings
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    onUpdateSettings: (AppSettings) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()

    var groqKey by remember { mutableStateOf("") }
    var geminiKey by remember { mutableStateOf("") }
    var claudeKey by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> OnboardingPage(
                    icon = Icons.Default.SmartToy,
                    title = "Assistente poderoso e econômico",
                    description = "Sophia combina os melhores modelos de IA (Groq, Gemini, Claude) de forma inteligente, priorizando velocidade e economia no dia a dia."
                )
                1 -> OnboardingPage(
                    icon = Icons.Default.Language,
                    title = "Pesquisa web em tempo real",
                    description = "Acesse informações atualizadas da internet automaticamente. Notícias, preços, eventos e muito mais, sempre com fontes citadas."
                )
                2 -> OnboardingPage(
                    icon = Icons.Default.Description,
                    title = "Entende PDFs, imagens e mais",
                    description = "Analise documentos, imagens, planilhas e outros arquivos. Faça perguntas sobre o conteúdo e obtenha respostas precisas."
                )
                3 -> ApiConfigurationPage(
                    groqKey = groqKey,
                    onGroqKeyChange = { groqKey = it },
                    geminiKey = geminiKey,
                    onGeminiKeyChange = { geminiKey = it },
                    claudeKey = claudeKey,
                    onClaudeKeyChange = { claudeKey = it }
                )
            }
        }

        // Indicadores e botões
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Indicadores de página
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(4) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (pagerState.currentPage == index) 24.dp else 8.dp, 8.dp)
                            .background(
                                color = if (pagerState.currentPage == index) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                },
                                shape = MaterialTheme.shapes.small
                            )
                    )
                }
            }

            // Botões de navegação
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (pagerState.currentPage > 0) {
                    TextButton(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        }
                    ) {
                        Text("Voltar")
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (pagerState.currentPage < 3) {
                    Button(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    ) {
                        Text("Próximo")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null)
                    }
                } else {
                    Button(
                        onClick = {
                            // Salva as configurações
                            onUpdateSettings(
                                AppSettings(
                                    groqApiKey = groqKey,
                                    geminiApiKey = geminiKey,
                                    claudeApiKey = claudeKey
                                )
                            )
                            onComplete()
                        },
                        enabled = groqKey.isNotBlank() || geminiKey.isNotBlank()
                    ) {
                        Text("Começar")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.Check, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingPage(
    icon: ImageVector,
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(120.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ApiConfigurationPage(
    groqKey: String,
    onGroqKeyChange: (String) -> Unit,
    geminiKey: String,
    onGeminiKeyChange: (String) -> Unit,
    claudeKey: String,
    onClaudeKeyChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Key,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Configure suas APIs",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Insira pelo menos uma chave de API para começar. Você pode adicionar mais depois.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Groq API Key
        OutlinedTextField(
            value = groqKey,
            onValueChange = onGroqKeyChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Groq API Key (Recomendado)") },
            placeholder = { Text("gsk_...") },
            leadingIcon = {
                Icon(Icons.Default.Speed, contentDescription = null)
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Gemini API Key
        OutlinedTextField(
            value = geminiKey,
            onValueChange = onGeminiKeyChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Gemini API Key") },
            placeholder = { Text("AIza...") },
            leadingIcon = {
                Icon(Icons.Default.AutoAwesome, contentDescription = null)
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Claude API Key
        OutlinedTextField(
            value = claudeKey,
            onValueChange = onClaudeKeyChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Claude API Key (Opcional)") },
            placeholder = { Text("sk-ant-...") },
            leadingIcon = {
                Icon(Icons.Default.Psychology, contentDescription = null)
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = MaterialTheme.shapes.medium
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Suas chaves são armazenadas com segurança apenas no seu dispositivo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}
