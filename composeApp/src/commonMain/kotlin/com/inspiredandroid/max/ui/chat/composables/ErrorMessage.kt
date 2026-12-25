package com.inspiredandroid.max.ui.chat.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.inspiredandroid.max.network.UiError
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.MaxRadii
import com.inspiredandroid.max.ui.components.MaxPillButton
import com.inspiredandroid.max.ui.components.MaxStatusDot
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun uiErrorText(error: UiError): String = when (error) {
    is UiError.Resource -> stringResource(error.resource)
    is UiError.Text -> error.message
    is UiError.ResourceWithDetail -> "${stringResource(error.resource)}: ${error.detail}"
}

@Composable
internal fun ErrorMessage(
    error: UiError,
    retry: () -> Unit,
) {
    val text = uiErrorText(error)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(MaxRadii.Card),
        color = MaxColors.Card,
        border = BorderStroke(1.dp, MaxColors.Error.copy(alpha = 0.5f)),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MaxStatusDot(
                    color = MaxColors.Error,
                    contentDescription = "Error",
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaxColors.Text,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            MaxPillButton(
                text = "Retry",
                onClick = retry,
            )
        }
    }
}
