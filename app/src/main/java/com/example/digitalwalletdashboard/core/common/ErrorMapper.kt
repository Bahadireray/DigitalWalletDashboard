package com.example.digitalwalletdashboard.core.common

import com.example.digitalwalletdashboard.R
import com.example.digitalwalletdashboard.core.ui.UiText
import retrofit2.HttpException
import java.io.IOException

object ErrorMapper {

    fun toAppError(throwable: Throwable): AppError = when (throwable) {
        is IOException -> AppError.Network

        is HttpException -> {
            when (throwable.code()) {
                HttpStatusCode.UNAUTHORIZED -> AppError.SessionExpired
                else -> AppError.Http(throwable.code())
            }
        }

        else -> {
            val message = throwable.message?.trim().orEmpty()

            if (message.isNotBlank()) {
                AppError.Message(UiText.Dynamic(message))
            } else {
                AppError.Unexpected
            }
        }
    }

    fun toUiText(error: AppError): UiText = when (error) {
        AppError.Network -> UiText.Resource(R.string.error_no_internet)

        AppError.SessionExpired -> UiText.Resource(R.string.error_session_expired)

        is AppError.Http -> UiText.Resource(
            R.string.error_server_with_code,
            listOf(error.code)
        )

        is AppError.Message -> error.message

        AppError.Unexpected -> UiText.Resource(R.string.error_unexpected)
    }

    fun toUiText(throwable: Throwable): UiText {
        return toUiText(toAppError(throwable))
    }
}