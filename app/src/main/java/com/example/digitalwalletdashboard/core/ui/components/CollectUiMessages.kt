package com.example.digitalwalletdashboard.core.ui.components

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.digitalwalletdashboard.core.ui.UiText
import com.example.digitalwalletdashboard.core.ui.asString
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

@Composable
fun CollectUiMessages(
    messages: Flow<UiText>,
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current

    LaunchedEffect(messages, snackbarHostState, context) {
        messages.collectLatest { message ->
            snackbarHostState.showSnackbar(message.asString(context))
        }
    }
}
