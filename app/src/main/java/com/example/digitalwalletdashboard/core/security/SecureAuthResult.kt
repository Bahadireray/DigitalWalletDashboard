package com.example.digitalwalletdashboard.core.security

data class SecureCredentials(
    val token: String,
    val walletPin: String
)

sealed interface SecureAuthResult {
    data class Success(val credentials: SecureCredentials) : SecureAuthResult
    data object NoSavedCredentials : SecureAuthResult
    data object BiometricUnavailable : SecureAuthResult
    data object Cancelled : SecureAuthResult
    data object KeyInvalidated : SecureAuthResult
    data class Error(val message: String) : SecureAuthResult
}

sealed interface SecureSaveResult {
    data object Success : SecureSaveResult
    data object BiometricUnavailable : SecureSaveResult
    data object Cancelled : SecureSaveResult
    data object KeyInvalidated : SecureSaveResult
    data class Error(val message: String) : SecureSaveResult
}
