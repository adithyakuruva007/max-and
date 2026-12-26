package com.inspiredandroid.max.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.MaxMotion
import com.inspiredandroid.max.ui.MaxRadii
import com.inspiredandroid.max.ui.Theme
import com.inspiredandroid.max.ui.handCursor
import com.inspiredandroid.max.ui.icons.MaxOutlineIcons
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * 48dp circular outlined icon button matching `.round` in `max-ui-reference.html`.
 */
@Composable
fun MaxRoundIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = MaxColors.Text,
    containerColor: Color = Color.Transparent,
    borderColor: Color = MaxColors.Outline,
) {
    var focused by remember { mutableStateOf(false) }
    val effectiveBorder = if (focused) MaxColors.Accent else borderColor
    val effectiveTint = if (enabled) tint else MaxColors.Muted.copy(alpha = 0.5f)

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(containerColor, CircleShape)
            .border(BorderStroke(if (focused) 2.dp else 1.dp, effectiveBorder), CircleShape)
            .onFocusChanged { focused = it.isFocused }
            .semantics { role = Role.Button }
            .clickable(enabled = enabled, onClick = onClick)
            .handCursor(),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = effectiveTint,
            modifier = Modifier.size(22.dp),
        )
    }
}

/**
 * Top bar matching `<header>` in `max-ui-reference.html`:
 * left 48dp slot, centered 18sp Medium title, right 48dp slot.
 */
@Composable
fun MaxTopBar(
    title: String,
    modifier: Modifier = Modifier,
    titleHorizontalPadding: Dp = 60.dp,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 80.dp)
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            leading?.invoke()
        }
        AnimatedContent(
            targetState = title,
            transitionSpec = {
                (fadeIn(tween(MaxMotion.TITLE_FADE_MS, easing = MaxMotion.EmphasizedDecelerate)) togetherWith
                    fadeOut(tween(140, easing = MaxMotion.EmphasizedAccelerate)))
                    .using(SizeTransform(clip = false))
            },
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = titleHorizontalPadding),
            label = "topbar_title",
        ) { targetTitle ->
            Text(
                text = targetTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = MaxColors.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            trailing?.invoke()
        }
    }
}

/**
 * Section label matching `.label` in `max-ui-reference.html`.
 */
@Composable
fun MaxSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
        ),
        color = MaxColors.Muted,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 8.dp, top = 16.dp, end = 8.dp, bottom = 10.dp),
    )
}

/**
 * Flat grouped card container matching `.card` in `max-ui-reference.html`
 * (`#242428` background, 20dp radius, no shadow, no border).
 */
@Composable
fun MaxGroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(MaxRadii.Card),
        color = MaxColors.Card,
        contentColor = MaxColors.Text,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content,
        )
    }
}

/**
 * List row matching `.row` in `max-ui-reference.html`
 * (min-height 64dp, 10dp vertical / 16dp horizontal padding, 14dp gap).
 */
@Composable
fun MaxListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    subtitleMaxLines: Int = 2,
    trailingText: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val clickModifier = if (onClick != null) {
        Modifier
            .clickable(onClick = onClick)
            .handCursor()
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .then(clickModifier)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (leading != null) {
            leading()
        }
        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                color = MaxColors.Text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = MaxColors.Muted,
                    maxLines = subtitleMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (!trailingText.isNullOrEmpty()) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = MaxColors.Muted,
                maxLines = 1,
            )
        }
        if (trailing != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                content = trailing,
            )
        }
    }
}

/**
 * Full-round primary pill button matching `.new` in `max-ui-reference.html`
 * (48dp height, 24dp radius, `#F4F4F5` background, `#1A1A1E` text, 500 weight, no shadow).
 */
@Composable
fun MaxPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = MaxColors.Text,
    contentColor: Color = MaxColors.Background,
) {
    var focused by remember { mutableStateOf(false) }
    val bg = if (enabled) containerColor else MaxColors.Outline
    val fg = if (enabled) contentColor else MaxColors.Muted

    Surface(
        modifier = modifier
            .height(48.dp)
            .onFocusChanged { focused = it.isFocused }
            .then(
                if (focused) {
                    Modifier.border(2.dp, MaxColors.Accent, CircleShape)
                } else {
                    Modifier
                },
            )
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = androidx.compose.material3.ripple(),
                onClick = onClick,
            )
            .handCursor(),
        shape = CircleShape,
        color = bg,
        contentColor = fg,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = fg,
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * 8dp circular status indicator with explicit accessibility content description.
 */
@Composable
fun MaxStatusDot(
    color: Color,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color, CircleShape)
            .semantics { this.contentDescription = contentDescription },
    )
}

/**
 * Flat chat composer container matching `.composer` in `max-ui-reference.html`
 * (`#242428` background, 1dp `#35353B` border, 24dp radius, no shadow).
 */
@Composable
fun MaxComposerCard(
    modifier: Modifier = Modifier,
    isFocused: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(MaxRadii.Composer)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaxColors.Card,
        contentColor = MaxColors.Text,
        border = BorderStroke(
            width = 1.dp,
            color = if (isFocused) MaxColors.Accent else MaxColors.Outline,
        ),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        CompositionLocalProvider(LocalContentColor provides MaxColors.Text) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content,
            )
        }
    }
}

// --- Previews (Step 3 requirement: one preview per reusable component) ---

@Preview
@Composable
private fun MaxRoundIconButtonPreview() {
    Theme {
        Box(Modifier.background(MaxColors.Background).padding(16.dp)) {
            MaxRoundIconButton(
                icon = MaxOutlineIcons.Menu,
                contentDescription = "Open sidebar",
                onClick = {},
            )
        }
    }
}

@Preview
@Composable
private fun MaxTopBarPreview() {
    Theme {
        Box(Modifier.background(MaxColors.Background)) {
            MaxTopBar(
                title = "Max",
                leading = {
                    MaxRoundIconButton(
                        icon = MaxOutlineIcons.Menu,
                        contentDescription = "Open sidebar",
                        onClick = {},
                    )
                },
                trailing = {
                    MaxRoundIconButton(
                        icon = MaxOutlineIcons.Services,
                        contentDescription = "Services",
                        onClick = {},
                    )
                },
            )
        }
    }
}

@Preview
@Composable
private fun MaxGroupedCardPreview() {
    Theme {
        Column(Modifier.background(MaxColors.Background).padding(16.dp)) {
            MaxSectionLabel("Assistant")
            MaxGroupedCard {
                MaxListRow(
                    title = "General",
                    leading = {
                        Icon(MaxOutlineIcons.Settings, contentDescription = null, tint = MaxColors.Accent)
                    },
                    trailing = {
                        Icon(MaxOutlineIcons.ChevronRight, contentDescription = null, tint = MaxColors.Text)
                    },
                    onClick = {},
                )
                MaxListRow(
                    title = "Services",
                    trailingText = "6",
                    leading = {
                        Icon(MaxOutlineIcons.Services, contentDescription = null, tint = MaxColors.Accent)
                    },
                    trailing = {
                        Icon(MaxOutlineIcons.ChevronRight, contentDescription = null, tint = MaxColors.Text)
                    },
                    onClick = {},
                )
            }
        }
    }
}

@Preview
@Composable
private fun MaxListRowPreview() {
    Theme {
        Box(Modifier.background(MaxColors.Card)) {
            MaxListRow(
                title = "Gemini",
                subtitle = "gemini-3.5-flash",
                leading = {
                    Icon(MaxOutlineIcons.DragHandle, contentDescription = "Reorder", tint = MaxColors.Text)
                },
                trailing = {
                    MaxStatusDot(color = MaxColors.Ok, contentDescription = "Connected")
                    Icon(MaxOutlineIcons.ChevronDown, contentDescription = null, tint = MaxColors.Text)
                },
                onClick = {},
            )
        }
    }
}

@Preview
@Composable
private fun MaxPillButtonPreview() {
    Theme {
        Box(Modifier.background(MaxColors.Background).padding(16.dp)) {
            MaxPillButton(
                text = "New chat",
                icon = MaxOutlineIcons.Plus,
                onClick = {},
            )
        }
    }
}

@Preview
@Composable
private fun MaxComposerCardPreview() {
    Theme {
        Box(Modifier.background(MaxColors.Background).padding(16.dp)) {
            MaxComposerCard {
                Text(
                    text = "Ask Max anything",
                    color = MaxColors.Muted,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 16.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                        Icon(MaxOutlineIcons.Plus, contentDescription = "Attach", tint = MaxColors.Text)
                    }
                    Spacer(Modifier.weight(1f))
                    Row(
                        modifier = Modifier.height(40.dp).padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("Mistral", style = MaterialTheme.typography.bodyMedium, color = MaxColors.Text)
                        Icon(MaxOutlineIcons.ChevronDown, contentDescription = null, tint = MaxColors.Text, modifier = Modifier.size(18.dp))
                    }
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(MaxColors.Text),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(MaxOutlineIcons.Mic, contentDescription = "Voice input", tint = MaxColors.Background)
                    }
                }
            }
        }
    }
}
