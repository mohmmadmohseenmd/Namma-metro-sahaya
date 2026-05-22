package com.nammametro.sahaya.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammametro.sahaya.data.remote.GroqMessage
import com.nammametro.sahaya.domain.usecase.AskAiUseCase
import com.nammametro.sahaya.domain.usecase.ChatUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatMessage(
    val role: String,   // "user" | "assistant"
    val content: String,
    val isLoading: Boolean = false
)

data class ChatUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage("assistant", "ನಮಸ್ಕಾರ! 🚇 ನಾನು ನಮ್ಮ ಮೆಟ್ರೋ ಸಹಾಯ AI. ನಿಮಗೆ ಹೇಗೆ ಸಹಾಯ ಮಾಡಲಿ?\n\nHello! I'm your Namma Metro AI guide. How can I help you today?")
    ),
    val inputText: String = "",
    val isLoading: Boolean = false
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatUseCase: ChatUseCase,
    private val askAiUseCase: AskAiUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ChatUiState())
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    fun setInput(text: String) = _state.update { it.copy(inputText = text) }

    fun sendMessage() {
        val text = _state.value.inputText.trim()
        if (text.isBlank() || _state.value.isLoading) return

        // Add user message and clear input
        _state.update { s ->
            s.copy(
                messages = s.messages + ChatMessage("user", text),
                inputText = "",
                isLoading = true
            )
        }

        viewModelScope.launch {
            // Build history for Groq (exclude the initial greeting)
            val history = _state.value.messages
                .filter { !it.isLoading }
                .drop(1) // drop the initial assistant greeting
                .map { GroqMessage(it.role, it.content) }

            chatUseCase(history).fold(
                onSuccess = { reply ->
                    _state.update { s ->
                        s.copy(
                            messages = s.messages + ChatMessage("assistant", reply),
                            isLoading = false
                        )
                    }
                },
                onFailure = { e ->
                    _state.update { s ->
                        s.copy(
                            messages = s.messages + ChatMessage(
                                "assistant",
                                "⚠️ Error: ${e.localizedMessage ?: "Unknown error"}"
                            ),
                            isLoading = false
                        )
                    }
                }
            )
        }
    }

    fun clearChat() = _state.update {
        ChatUiState() // reset to initial greeting
    }

    // Quick suggestion chips
    val suggestions = listOf(
        "How to go from MG Road to Majestic?",
        "What is the fare from Whitefield to Silk Institute?",
        "How to change lines at Majestic?",
        "What time do trains start?",
        "How to buy a token?"
    )
}
