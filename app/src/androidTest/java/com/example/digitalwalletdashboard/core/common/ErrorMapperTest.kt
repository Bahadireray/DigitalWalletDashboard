package com.example.digitalwalletdashboard.core.common

import com.example.digitalwalletdashboard.R
import com.example.digitalwalletdashboard.core.ui.UiText
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ErrorMapperTest {

    @Test
    fun `toAppError maps IOException to Network error`() {
        val throwable = IOException("No internet connection")

        val result = ErrorMapper.toAppError(throwable)

        assertEquals(AppError.Network, result)
    }

    @Test
    fun `toAppError maps 401 HttpException to SessionExpired error`() {
        val throwable = createHttpException(HttpStatusCode.UNAUTHORIZED)

        val result = ErrorMapper.toAppError(throwable)

        assertEquals(AppError.SessionExpired, result)
    }

    @Test
    fun `toAppError maps non-401 HttpException to Http error`() {
        val throwable = createHttpException(500)

        val result = ErrorMapper.toAppError(throwable)

        assertEquals(AppError.Http(500), result)
    }

    @Test
    fun `toAppError maps throwable with message to dynamic message error`() {
        val throwable = IllegalStateException("Something went wrong")

        val result = ErrorMapper.toAppError(throwable)

        assertTrue(result is AppError.Message)

        val message = (result as AppError.Message).message
        assertEquals(UiText.Dynamic("Something went wrong"), message)
    }

    @Test
    fun `toAppError maps throwable without message to Unexpected error`() {
        val throwable = RuntimeException()

        val result = ErrorMapper.toAppError(throwable)

        assertEquals(AppError.Unexpected, result)
    }

    @Test
    fun `toUiText maps SessionExpired to session expired resource`() {
        val result = ErrorMapper.toUiText(AppError.SessionExpired)

        assertEquals(
            UiText.Resource(R.string.error_session_expired),
            result
        )
    }

    private fun createHttpException(code: Int): HttpException {
        val responseBody = "{}"
            .toResponseBody("application/json".toMediaType())

        return HttpException(
            Response.error<String>(
                code,
                responseBody
            )
        )
    }
}