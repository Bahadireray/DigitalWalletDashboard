package com.example.digitalwalletdashboard.core.common

import com.example.digitalwalletdashboard.core.ui.UiText

sealed interface AppError {
    data object Network : AppError
    data class Http(val code: Int) : AppError
    data class Message(val message: UiText) : AppError
    data object Unexpected : AppError
    data object SessionExpired : AppError
}
