package com.sophia.ia.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sophia.ia.data.local.PreferencesManager
import com.sophia.ia.presentation.ChatViewModel
import com.sophia.ia.presentation.chat.ChatScreen
import com.sophia.ia.presentation.conversations.ConversationsScreen
import com.sophia.ia.presentation.conversations.ConversationsViewModel
import com.sophia.ia.presentation.onboarding.OnboardingScreen
import com.sophia.ia.presentation.settings.SettingsScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Chat : Screen("chat")
    object Settings : Screen("settings")
    object Conversations : Screen("conversations")
}

@Composable
fun SophiaNavigation(
    preferencesManager: PreferencesManager,
    startDestination: String = Screen.Onboarding.route
) {
    val navController = rememberNavController()
    val chatViewModel: ChatViewModel = viewModel()
    val conversationsViewModel: ConversationsViewModel = viewModel()
    val settings by chatViewModel.settings.collectAsState()
    val conversationsUiState by conversationsViewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onComplete = {
                    CoroutineScope(Dispatchers.IO).launch {
                        preferencesManager.setOnboardingCompleted(true)
                    }
                    navController.navigate(Screen.Chat.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                },
                onUpdateSettings = { newSettings ->
                    CoroutineScope(Dispatchers.IO).launch {
                        preferencesManager.updateSettings(newSettings)
                    }
                }
            )
        }

        composable(Screen.Chat.route) {
            ChatScreen(
                viewModel = chatViewModel,
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToConversations = {
                    navController.navigate(Screen.Conversations.route)
                }
            )
        }

        composable(Screen.Conversations.route) {
            ConversationsScreen(
                conversations = conversationsUiState.conversations,
                searchQuery = conversationsUiState.searchQuery,
                onSearchQueryChange = { query ->
                    conversationsViewModel.searchConversations(query)
                },
                filteredConversations = conversationsUiState.filteredConversations,
                onConversationClick = { conversation ->
                    // Seleciona a conversa - o ViewModel gerencia o estado automaticamente
                    chatViewModel.selectConversation(conversation.id)
                    navController.navigate(Screen.Chat.route)
                },
                onNewConversation = {
                    val newId = conversationsViewModel.createNewConversation()
                    chatViewModel.selectConversation(newId)
                    navController.navigate(Screen.Chat.route)
                },
                onDeleteConversation = { conversation ->
                    conversationsViewModel.deleteConversation(conversation)
                    // O ViewModel gerencia automaticamente a seleção da próxima conversa
                },
                onPinConversation = { conversation, isPinned ->
                    conversationsViewModel.togglePinConversation(conversation)
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                settings = settings,
                onUpdateSettings = { newSettings ->
                    CoroutineScope(Dispatchers.IO).launch {
                        preferencesManager.updateSettings(newSettings)
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onClearHistory = {
                    conversationsViewModel.clearAllConversations()
                },
                onCheckTermuxAvailability = {
                    chatViewModel.checkTermuxApiAvailability()
                }
            )
        }
    }
}
