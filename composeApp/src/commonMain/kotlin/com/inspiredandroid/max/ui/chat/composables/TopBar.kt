package com.inspiredandroid.max.ui.chat.composables

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.chat.ChatActions
import com.inspiredandroid.max.ui.components.MaxRoundIconButton
import com.inspiredandroid.max.ui.components.MaxTopBar
import com.inspiredandroid.max.ui.icons.MaxOutlineIcons
import max.composeapp.generated.resources.Res
import max.composeapp.generated.resources.sandbox_content_description
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TopBar(
    actions: ChatActions,
    isChatHistoryEmpty: Boolean,
    hasSavedConversations: Boolean,
    onNavigateToSettings: () -> Unit,
    onNavigateToServices: () -> Unit = onNavigateToSettings,
    isSandboxAvailable: Boolean,
    isSandboxOpen: Boolean,
    isShellExecuting: Boolean,
    onToggleSandbox: () -> Unit,
    onShowHistory: () -> Unit,
    navigationTabBar: (@Composable () -> Unit)? = null,
    onToggleSidebar: () -> Unit = {},
    isSidebarExpanded: Boolean = true,
    conversationTitle: String = "",
) {
    val title = if (isChatHistoryEmpty || conversationTitle.isBlank()) "Max" else conversationTitle

    MaxTopBar(
        title = title,
        titleHorizontalPadding = if (isSandboxAvailable) 112.dp else 60.dp,
        leading = if (!isSidebarExpanded) {
            {
                MaxRoundIconButton(
                    icon = MaxOutlineIcons.Menu,
                    contentDescription = "Open sidebar",
                    onClick = onToggleSidebar,
                )
            }
        } else {
            null
        },
        trailing = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (isSandboxAvailable) {
                    SandboxToggleButton(
                        isSandboxOpen = isSandboxOpen,
                        isShellExecuting = isShellExecuting,
                        onToggleSandbox = onToggleSandbox,
                    )
                }
                MaxRoundIconButton(
                    icon = MaxOutlineIcons.Services,
                    contentDescription = "Services",
                    onClick = onNavigateToServices,
                )
            }
        },
    )
}

@Composable
private fun SandboxToggleButton(
    isSandboxOpen: Boolean,
    isShellExecuting: Boolean,
    onToggleSandbox: () -> Unit,
) {
    val flashAlpha = remember { Animatable(0f) }
    LaunchedEffect(isShellExecuting) {
        if (isShellExecuting) {
            flashAlpha.snapTo(0.25f)
            flashAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            )
        }
    }
    val isActive = isSandboxOpen || flashAlpha.value > 0f
    MaxRoundIconButton(
        icon = MaxOutlineIcons.Sandbox,
        contentDescription = stringResource(Res.string.sandbox_content_description),
        onClick = onToggleSandbox,
        tint = if (isActive) MaxColors.Accent else MaxColors.Text,
        borderColor = if (isActive) MaxColors.Accent else MaxColors.Outline,
        containerColor = if (flashAlpha.value > 0f) {
            MaxColors.Accent.copy(alpha = flashAlpha.value)
        } else {
            androidx.compose.ui.graphics.Color.Transparent
        },
    )
}
