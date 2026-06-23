package com.example.digitalwalletdashboard.presentation.placeholder

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.digitalwalletdashboard.R
import com.example.digitalwalletdashboard.core.ui.components.SelectionPlaceholder

@Composable
fun PlaceholderRoute(modifier: Modifier = Modifier) {
    SelectionPlaceholder(
        title = stringResource(R.string.non_functional_tab_title),
        body = stringResource(R.string.non_functional_tab_body),
        modifier = modifier.fillMaxSize()
    )
}
