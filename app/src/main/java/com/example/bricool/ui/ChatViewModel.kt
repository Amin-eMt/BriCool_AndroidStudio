package com.example.bricool.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moutia_presapp.data.model.Message
import com.example.moutia_presapp.data.repository.OllamaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
    private val repository = OllamaRepository()

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun sendMessage(userInput: String) {
        if (userInput.isBlank()) return

        _messages.value += Message(userInput, isUser = true)
        _isLoading.value = true

        viewModelScope.launch {
            val result = repository.chat(userInput)
            result.onSuccess { reply ->
                _messages.value += Message(reply, isUser = false)
            }.onFailure { error ->
                _messages.value += Message("Error: ${error.message}", isUser = false)
            }
            _isLoading.value = false
        }
    }
}
