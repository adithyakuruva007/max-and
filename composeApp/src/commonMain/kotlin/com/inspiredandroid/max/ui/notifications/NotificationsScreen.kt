package com.inspiredandroid.max.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.MaxRadii
import com.inspiredandroid.max.ui.chat.ChatUiState
import com.inspiredandroid.max.ui.components.MaxRoundIconButton
import com.inspiredandroid.max.ui.components.MaxTopBar
import com.inspiredandroid.max.ui.handCursor
import com.inspiredandroid.max.ui.icons.MaxOutlineIcons

@Composable
fun NotificationsScreen(
    state: ChatUiState,
    onNavigateBack: () -> Unit,
    onNotificationClicked: (String) -> Unit = {},
) {
    // Mark as read when screen is shown
    LaunchedEffect(Unit) {
        state.actions.markNotificationsAsRead()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaxColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        MaxTopBar(
            title = "Notifications",
            leading = {
                MaxRoundIconButton(
                    icon = MaxOutlineIcons.ChevronLeft,
                    contentDescription = "Back",
                    onClick = onNavigateBack,
                )
            },
            trailing = if (state.appNotifications.isNotEmpty()) {
                {
                    MaxRoundIconButton(
                        icon = MaxOutlineIcons.Trash,
                        contentDescription = "Clear all notifications",
                        onClick = { state.actions.clearAllAppNotifications() },
                    )
                }
            } else {
                null
            },
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            if (state.appNotifications.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No notifications yet",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaxColors.Muted,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.appNotifications.reversed(), key = { it.id }) { notification ->
                        val cid = notification.conversationId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(MaxRadii.Card))
                                .background(MaxColors.Card, RoundedCornerShape(MaxRadii.Card))
                                .then(
                                    if (cid != null) {
                                        Modifier
                                            .clickable {
                                                state.actions.loadConversation(cid)
                                                onNotificationClicked(cid)
                                            }
                                            .handCursor()
                                    } else {
                                        Modifier
                                    },
                                )
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = notification.title,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                                    color = MaxColors.Text,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = notification.content,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                    color = MaxColors.Muted,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            IconButton(
                                onClick = { state.actions.deleteAppNotification(notification.id) },
                                modifier = Modifier.size(32.dp).handCursor(),
                            ) {
                                Icon(
                                    imageVector = MaxOutlineIcons.Trash,
                                    contentDescription = "Delete notification",
                                    tint = MaxColors.Error,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
