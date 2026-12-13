package com.example.assistant

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.compat.ApiCompat
import com.example.core.model.ChatMessage
import com.example.storage.AssistantMessageEntity
import com.example.storage.NoirDatabase
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "AssistantViewModel"

sealed interface AssistantUiState {
    data object Idle : AssistantUiState
    data object Loading : AssistantUiState
    data class Streaming(val partialText: String) : AssistantUiState
    data class Error(val message: String) : AssistantUiState
}

class AssistantViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext ?: application
    private val dao by lazy { NoirDatabase.getInstance(appContext).assistantMessageDao() }
    private val repository by lazy { NoirAssistantRepository() }

    val messages: StateFlow<List<ChatMessage>> = flow {
        emitAll(
            dao.observeMessages().map { list ->
                list.map {
                    ChatMessage(
                        id = it.id,
                        role = it.role,
                        text = it.text,
                        timestampMs = it.timestampMs
                    )
                }
            }
        )
    }.catch { e ->
        Log.w(TAG, "Assistant history unavailable", e)
        emit(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow<AssistantUiState>(AssistantUiState.Idle)
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    fun sendMessage(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return

        if (!ApiCompat.isNetworkConnected(appContext)) {
            _uiState.value = AssistantUiState.Error(
                "No internet connection. Connect to Wi-Fi or mobile data to use NOIR Assistant."
            )
            return
        }

        val currentHistory = messages.value.takeLast(16).map { msg ->
            content(role = msg.role) { text(msg.text) }
        }

        viewModelScope.launch {
            _uiState.value = AssistantUiState.Loading
            dao.insert(
                AssistantMessageEntity(
                    role = "user",
                    text = trimmed,
                    timestampMs = System.currentTimeMillis()
                )
            )
            try {
                val fullReply = repository.streamChatTurn(
                    history = currentHistory,
                    userMessage = trimmed
                ) { partial ->
                    _uiState.value = AssistantUiState.Streaming(partial)
                }

                if (fullReply.isNotBlank()) {
                    dao.insert(
                        AssistantMessageEntity(
                            role = "model",
                            text = fullReply.trim(),
                            timestampMs = System.currentTimeMillis()
                        )
                    )
                    _uiState.value = AssistantUiState.Idle
                } else {
                    _uiState.value = AssistantUiState.Error("NOIR Assistant returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "NOIR Assistant timed out", e)
                _uiState.value = AssistantUiState.Error("Request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "NOIR Assistant failed", e)
                _uiState.value = AssistantUiState.Error(
                    e.localizedMessage ?: "Unable to reach NOIR Assistant."
                )
            }
        }
    }

    fun clearConversation() {
        viewModelScope.launch {
            dao.clearAll()
            _uiState.value = AssistantUiState.Idle
        }
    }

    fun dismissError() {
        if (_uiState.value is AssistantUiState.Error) {
            _uiState.value = AssistantUiState.Idle
        }
    }
}
