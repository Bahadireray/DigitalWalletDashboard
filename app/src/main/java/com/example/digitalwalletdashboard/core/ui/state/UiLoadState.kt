package com.example.digitalwalletdashboard.core.ui.state

import com.example.digitalwalletdashboard.core.ui.UiText

sealed interface UiLoadState<out T> {
    data object Loading : UiLoadState<Nothing>
    data class Success<T>(val data: T) : UiLoadState<T>
    data class Error(val message: UiText) : UiLoadState<Nothing>
}
