package com.example.digitalwalletdashboard.core.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.digitalwalletdashboard.core.common.ErrorMapper
import com.example.digitalwalletdashboard.core.ui.UiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

abstract class BaseViewModel : ViewModel() {

    private val _messages = MutableSharedFlow<UiText>(extraBufferCapacity = 64)
    val messages = _messages.asSharedFlow()

    protected fun launch(
        onError: suspend (Throwable) -> Unit = { throwable ->
            emitMessage(ErrorMapper.toUiText(throwable))
        },
        block: suspend CoroutineScope.() -> Unit
    ) {
        viewModelScope.launch {
            try {
                block()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (throwable: Throwable) {
                onError(throwable)
            }
        }
    }

    protected suspend fun emitMessage(message: UiText) {
        _messages.emit(message)
    }
}
