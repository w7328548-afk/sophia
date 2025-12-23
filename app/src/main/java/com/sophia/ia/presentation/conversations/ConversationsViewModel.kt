package com.sophia.ia.presentation.conversations

import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.app.Application
import com.sophia.ia.data.local.AppDatabase
import com.sophia.ia.data.model.Conversation
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ConversationsViewModel(application: android.app.Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val conversationDao = database.conversationDao()

    private val _uiState = MutableStateFlow(ConversationsUiState())
    val uiState: StateFlow<ConversationsUiState> = _uiState.asStateFlow()

    init {
        loadConversations()
    }

    private fun loadConversations() {
        viewModelScope.launch {
            conversationDao.getAllConversations().collect { conversations ->
                _uiState.update { 
                    it.copy(
                        conversations = conversations,
                        filteredConversations = conversations
                    )
                }
            }
        }
    }

    fun searchConversations(query: String) {
        _uiState.update { currentState ->
            val filtered = if (query.isBlank()) {
                currentState.conversations
            } else {
                currentState.conversations.filter { conversation ->
                    conversation.title.contains(query, ignoreCase = true)
                }
            }
            currentState.copy(
                searchQuery = query,
                filteredConversations = filtered
            )
        }
    }

    fun createNewConversation(): Long {
        var newId: Long = 0
        viewModelScope.launch {
            val newConversation = Conversation(
                title = "Nova conversa",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            newId = conversationDao.insertConversation(newConversation)
        }
        return newId
    }

    fun deleteConversation(conversation: Conversation) {
        viewModelScope.launch {
            conversationDao.deleteConversation(conversation)
        }
    }

    fun togglePinConversation(conversation: Conversation) {
        viewModelScope.launch {
            conversationDao.updateConversationPinStatus(
                conversationId = conversation.id,
                isPinned = !conversation.isPinned
            )
        }
    }

    fun updateConversationTitle(conversationId: Long, newTitle: String) {
        viewModelScope.launch {
            val conversation = conversationDao.getConversationById(conversationId)
            conversation?.let {
                val updatedConversation = it.copy(title = newTitle)
                conversationDao.updateConversation(updatedConversation)
            }
        }
    }

    fun clearAllConversations() {
        viewModelScope.launch {
            conversationDao.clearAllConversations()
        }
    }
}

data class ConversationsUiState(
    val conversations: List<Conversation> = emptyList(),
    val filteredConversations: List<Conversation> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false
)
