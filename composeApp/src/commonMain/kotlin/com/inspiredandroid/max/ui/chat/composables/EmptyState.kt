package com.inspiredandroid.max.ui.chat.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.components.MaxSunLogo
import max.composeapp.generated.resources.Res
import max.composeapp.generated.resources.privacy_agree_prefix
import max.composeapp.generated.resources.privacy_policy
import max.composeapp.generated.resources.welcome_message
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EmptyState(
    modifier: Modifier,
    isUsingSharedKey: Boolean,
) {
    Column(
        modifier = modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MaxSunLogo(size = 72.dp, contentDescription = "Max Logo")
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(Res.string.welcome_message),
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = MaxColors.Text,
            textAlign = TextAlign.Center,
        )
        if (isUsingSharedKey) {
            Spacer(Modifier.height(12.dp))
            val linkColor = MaxColors.Accent
            val prefixText = stringResource(Res.string.privacy_agree_prefix)
            val policyText = stringResource(Res.string.privacy_policy)
            val annotatedString = remember(prefixText, policyText, linkColor) {
                buildAnnotatedString {
                    append(prefixText)
                    withLink(LinkAnnotation.Url(url = "https://raw.githubusercontent.com/adithyakuruva007/max_agent/main/PRIVACY.md")) {
                        withStyle(style = SpanStyle(color = linkColor)) {
                            append(policyText)
                        }
                    }
                }
            }
            Text(
                annotatedString,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaxColors.Muted,
            )
        }
    }
}
