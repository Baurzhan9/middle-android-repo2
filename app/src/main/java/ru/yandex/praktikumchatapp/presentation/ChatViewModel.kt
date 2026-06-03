package ru.yandex.praktikumchatapp.presentation

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.yandex.praktikumchatapp.data.ChatRepository

class ChatViewModel(
    val isWithReplies: Boolean = true
) : ViewModel() {

    private val repository = ChatRepository()
//    private val _messages = MutableStateFlow<List<Message>>(value = emptyList())   // TODO Задание 1: замените на Flow
//    val messages: StateFlow<List<Message>> = _messages
//
//    // TODO Задание 3: добавьте состояние shouldShowKeyboard
//
//    val shouldShowKeyboard: MutableState<Boolean> = mutableStateOf(false)
//
//    // TODO Задание 4: замените messages и shouldShowKeyboard на state

    private val _chatState = MutableStateFlow(ChatState())
    val chatState = _chatState.asStateFlow()

    private var isFirstMessageReceived = false

    init {
        viewModelScope.launch {
            while (isWithReplies) {
                repository.getReplyMessage().collect { response ->
//                    _messages.value += Message.OtherMessage(response)
                    _chatState.update { state ->
                        state.copy(
                            messages = state.messages + Message.OtherMessage(response)
                        )
                    }
                    if (!isFirstMessageReceived) {
                        isFirstMessageReceived = true

                        _chatState.update {
                            it.copy(shouldShowKeyboard = true)
                        }
                    }
                }
            }
        }
    }

    fun sendMyMessage(messageText: String) {
        _chatState.update { state ->
            state.copy(
                messages = state.messages + Message.MyMessage(messageText)
            )
        }
//        _messages.value += Message.MyMessage(messageText)
    }
}

data class ChatState(
    val messages: List<Message> = emptyList(),
    val shouldShowKeyboard: Boolean = false
)