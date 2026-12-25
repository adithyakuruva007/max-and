package com.inspiredandroid.max.ui.chat.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.inspiredandroid.max.data.ServiceEntry
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.MaxRadii
import com.inspiredandroid.max.ui.handCursor
import com.inspiredandroid.max.ui.icons.MaxOutlineIcons
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.vectorResource

/**
 * Bare model/service chip matching `.chip` in `max-ui-reference.html`
 * (40dp height, 14sp text + chevron-down, no border or fill).
 * Opens the existing service selector popup.
 */
@Composable
internal fun ServiceSelector(
    services: ImmutableList<ServiceEntry>,
    onSelectService: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (services.isEmpty()) return

    val current = services.first()
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .height(40.dp)
                .clip(CircleShape)
                .clickable { expanded = true }
                .handCursor()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = current.serviceName,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = MaxColors.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 160.dp),
            )
            Icon(
                imageVector = MaxOutlineIcons.ChevronDown,
                contentDescription = "Select model or service",
                modifier = Modifier.size(18.dp),
                tint = MaxColors.Text,
            )
        }

        if (expanded) {
            val spacingPx = with(LocalDensity.current) { 8.dp.roundToPx() }
            Popup(
                onDismissRequest = { expanded = false },
                properties = PopupProperties(focusable = true),
                popupPositionProvider = remember(spacingPx) { AnchorAbovePositionProvider(spacingPx) },
            ) {
                BoxWithConstraints {
                    val maxMenuHeight = (maxHeight - 24.dp).coerceAtLeast(120.dp)
                    Surface(
                        shape = RoundedCornerShape(MaxRadii.Card),
                        color = MaxColors.Card,
                        border = BorderStroke(1.dp, MaxColors.Outline),
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(min = 220.dp, max = 300.dp)
                                .heightIn(max = maxMenuHeight)
                                .verticalScroll(rememberScrollState())
                                .padding(6.dp),
                        ) {
                            services.forEach { entry ->
                                val isCurrent = entry.instanceId == current.instanceId
                                ServiceMenuItem(
                                    entry = entry,
                                    isCurrent = isCurrent,
                                    onClick = {
                                        expanded = false
                                        if (!isCurrent) {
                                            onSelectService(entry.instanceId)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceMenuItem(
    entry: ServiceEntry,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    val rowBackground = if (isCurrent) MaxColors.Background else Color.Transparent
    val titleColor = if (isCurrent) MaxColors.Accent else MaxColors.Text

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(rowBackground)
            .clickable(onClick = onClick)
            .handCursor()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .widthIn(min = 200.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = vectorResource(entry.icon),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = titleColor,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.serviceName,
                style = MaterialTheme.typography.bodyMedium,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (entry.modelId.isNotEmpty()) {
                Text(
                    text = entry.modelId,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaxColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (isCurrent) {
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = MaxOutlineIcons.Check,
                contentDescription = "Selected",
                modifier = Modifier.size(18.dp),
                tint = MaxColors.Accent,
            )
        }
    }
}

private class AnchorAbovePositionProvider(
    private val verticalSpacing: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val maxX = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
        val x = (anchorBounds.right - popupContentSize.width).coerceIn(0, maxX)
        val above = anchorBounds.top - popupContentSize.height - verticalSpacing
        val y = if (above >= 0) {
            above
        } else {
            val maxY = (windowSize.height - popupContentSize.height).coerceAtLeast(0)
            (anchorBounds.bottom + verticalSpacing).coerceAtMost(maxY)
        }
        return IntOffset(x, y)
    }
}
