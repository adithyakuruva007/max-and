package com.inspiredandroid.max.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.MaxRadii
import com.inspiredandroid.max.ui.handCursor
import com.inspiredandroid.max.ui.icons.MaxOutlineIcons

@Composable
fun PixelSettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaxColors.Accent,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaxColors.Muted,
            )
        }
        Spacer(Modifier.height(4.dp))
        MaxGroupedCard(content = content)
    }
}

@Composable
fun PixelSettingsItem(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    subtitleMaxLines: Int = 2,
    onClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Surface(
        color = MaxColors.Card,
        shape = RoundedCornerShape(MaxRadii.Card),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(MaxRadii.Card))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick).handCursor() else Modifier),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .defaultMinSize(minHeight = 64.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .fillMaxWidth(),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaxColors.Accent,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(14.dp))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Normal),
                    color = MaxColors.Text,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaxColors.Muted,
                        maxLines = subtitleMaxLines,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (trailingContent != null) {
                Spacer(Modifier.width(12.dp))
                Box(contentAlignment = Alignment.Center) {
                    trailingContent()
                }
            }
        }
    }
}

@Composable
fun SettingsListItem(
    title: String,
    subtitle: String,
    onDelete: () -> Unit,
    deleteContentDescription: String?,
    modifier: Modifier = Modifier,
    subtitleMaxLines: Int = 1,
    onClick: (() -> Unit)? = null,
    onRefresh: (() -> Unit)? = null,
    refreshContentDescription: String? = null,
    isRefreshing: Boolean = false,
) {
    Surface(
        color = MaxColors.Card,
        shape = RoundedCornerShape(MaxRadii.Card),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(MaxRadii.Card))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick).handCursor() else Modifier),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaxColors.Text,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaxColors.Muted,
                    maxLines = subtitleMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (onRefresh != null) {
                RefreshIconButton(
                    onClick = onRefresh,
                    isRefreshing = isRefreshing,
                    contentDescription = refreshContentDescription.orEmpty(),
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.handCursor(),
            ) {
                Icon(
                    imageVector = MaxOutlineIcons.Trash,
                    contentDescription = deleteContentDescription,
                    tint = MaxColors.Muted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
