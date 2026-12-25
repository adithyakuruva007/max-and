package com.inspiredandroid.max.ui.chat.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inspiredandroid.max.data.DataRepository
import com.inspiredandroid.max.platformHover
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.MaxOutlinedTextField
import com.inspiredandroid.max.ui.MaxRadii
import com.inspiredandroid.max.ui.chat.ChatUiState
import com.inspiredandroid.max.ui.components.MaxPillButton
import com.inspiredandroid.max.ui.components.MaxRoundIconButton
import com.inspiredandroid.max.ui.components.MaxSectionLabel
import com.inspiredandroid.max.ui.components.MaxSunLogo
import com.inspiredandroid.max.ui.handCursor
import com.inspiredandroid.max.ui.icons.MaxOutlineIcons
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Sidebar(
    state: ChatUiState,
    currentConversationId: String?,
    onNavigateToSettings: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onToggleSidebar: () -> Unit,
    modifier: Modifier = Modifier,
    onNewChatClicked: () -> Unit = {},
    onConversationClicked: (String) -> Unit = {},
) {
    var showContextDialog by remember { mutableStateOf(false) }
    var showRenameDialogForId by remember { mutableStateOf<String?>(null) }
    var renameText by remember { mutableStateOf("") }
    var showDeleteConfirmationForId by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = modifier,
        color = MaxColors.Background,
        contentColor = MaxColors.Text,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(16.dp),
            ) {
                // Header: 32dp sunburst logo left, 48dp round close button right
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MaxSunLogo(size = 32.dp, contentDescription = "Max Logo")

                    MaxRoundIconButton(
                        icon = MaxOutlineIcons.ChevronLeft,
                        contentDescription = "Close sidebar",
                        onClick = onToggleSidebar,
                    )
                }

                // Context action item
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showContextDialog = true }
                        .handCursor()
                        .padding(horizontal = 8.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        imageVector = MaxOutlineIcons.Context,
                        contentDescription = null,
                        tint = MaxColors.Text,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "Context",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        color = MaxColors.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Chats label
                MaxSectionLabel(text = "Chats")

                // Scrollable chat list (single line with ellipsis)
                val displayConversations = remember(state.savedConversations) {
                    state.savedConversations.filter { !it.isHeartbeat }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (displayConversations.isEmpty()) {
                        item(key = "empty_chats") {
                            Text(
                                text = "No chats yet",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaxColors.Muted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                            )
                        }
                    } else {
                        items(displayConversations, key = { it.id }) { conv ->
                            val isSelected = conv.id == currentConversationId
                            var isHovered by remember { mutableStateOf(false) }
                            var menuExpanded by remember { mutableStateOf(false) }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isSelected -> MaxColors.Card
                                            isHovered -> MaxColors.Card.copy(alpha = 0.6f)
                                            else -> Color.Transparent
                                        },
                                    )
                                    .platformHover(
                                        onEnter = { isHovered = true },
                                        onExit = { isHovered = false },
                                    )
                                    .combinedClickable(
                                        onClick = {
                                            state.actions.loadConversation(conv.id)
                                            onConversationClicked(conv.id)
                                        },
                                        onLongClick = { menuExpanded = true },
                                    )
                                    .handCursor()
                                    .padding(horizontal = 8.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (conv.isStarred) {
                                    Icon(
                                        imageVector = MaxOutlineIcons.Star,
                                        contentDescription = "Starred",
                                        tint = MaxColors.Accent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                Text(
                                    text = conv.title.ifBlank { "New chat" },
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaxColors.Text,
                                    modifier = Modifier.weight(1f),
                                )

                                if (isHovered || isSelected || menuExpanded) {
                                    Box {
                                        IconButton(
                                            onClick = { menuExpanded = true },
                                            modifier = Modifier.size(28.dp).handCursor(),
                                        ) {
                                            Icon(
                                                imageVector = MaxOutlineIcons.MoreVertical,
                                                contentDescription = "Chat options",
                                                tint = MaxColors.Muted,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }

                                        DropdownMenu(
                                            expanded = menuExpanded,
                                            onDismissRequest = { menuExpanded = false },
                                            shape = RoundedCornerShape(MaxRadii.Card),
                                            containerColor = MaxColors.Card,
                                            tonalElevation = 0.dp,
                                            shadowElevation = 0.dp,
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("Rename", style = MaterialTheme.typography.bodyMedium, color = MaxColors.Text) },
                                                leadingIcon = { Icon(MaxOutlineIcons.Edit, null, modifier = Modifier.size(18.dp), tint = MaxColors.Text) },
                                                onClick = {
                                                    menuExpanded = false
                                                    renameText = conv.title
                                                    showRenameDialogForId = conv.id
                                                },
                                                modifier = Modifier.handCursor(),
                                            )
                                            DropdownMenuItem(
                                                text = { Text(if (conv.isStarred) "Unstar" else "Star", style = MaterialTheme.typography.bodyMedium, color = MaxColors.Text) },
                                                leadingIcon = { Icon(MaxOutlineIcons.Star, null, modifier = Modifier.size(18.dp), tint = if (conv.isStarred) MaxColors.Accent else MaxColors.Text) },
                                                onClick = {
                                                    menuExpanded = false
                                                    state.actions.toggleStarConversation(conv.id)
                                                },
                                                modifier = Modifier.handCursor(),
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Delete", style = MaterialTheme.typography.bodyMedium, color = MaxColors.Error) },
                                                leadingIcon = { Icon(MaxOutlineIcons.Trash, null, tint = MaxColors.Error, modifier = Modifier.size(18.dp)) },
                                                onClick = {
                                                    menuExpanded = false
                                                    showDeleteConfirmationForId = conv.id
                                                },
                                                modifier = Modifier.handCursor(),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Notifications item (fixed above footer)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onNavigateToNotifications() }
                        .handCursor()
                        .padding(horizontal = 8.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        imageVector = MaxOutlineIcons.Bell,
                        contentDescription = null,
                        tint = MaxColors.Text,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        color = MaxColors.Text,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val unreadCount = state.appNotifications.count { !it.isRead }
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaxColors.Accent, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                                color = MaxColors.Background,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Fixed footer: hairline divider, Settings round icon button, "New chat" pill
                HorizontalDivider(color = MaxColors.Outline, thickness = 1.dp)
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MaxRoundIconButton(
                        icon = MaxOutlineIcons.Settings,
                        contentDescription = "Settings",
                        onClick = onNavigateToSettings,
                    )

                    MaxPillButton(
                        text = "New chat",
                        icon = MaxOutlineIcons.Plus,
                        onClick = {
                            state.actions.startNewChat()
                            onNewChatClicked()
                        },
                    )
                }
            }

            // Hairline right edge divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(MaxColors.Outline),
            )
        }
    }

    // Rename Dialog
    showRenameDialogForId?.let { targetId ->
        AlertDialog(
            onDismissRequest = { showRenameDialogForId = null },
            containerColor = MaxColors.Card,
            titleContentColor = MaxColors.Text,
            textContentColor = MaxColors.Text,
            tonalElevation = 0.dp,
            title = { Text("Rename Chat", style = MaterialTheme.typography.titleMedium) },
            text = {
                MaxOutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    shape = CircleShape,
                    enabled = renameText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaxColors.Text,
                        contentColor = MaxColors.Background,
                    ),
                    onClick = {
                        state.actions.renameConversation(targetId, renameText.trim())
                        showRenameDialogForId = null
                    },
                    modifier = Modifier.handCursor(),
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    shape = CircleShape,
                    onClick = { showRenameDialogForId = null },
                    modifier = Modifier.handCursor(),
                ) {
                    Text("Cancel", color = MaxColors.Muted)
                }
            },
            shape = RoundedCornerShape(MaxRadii.Card),
        )
    }

    // Delete Confirmation Dialog
    showDeleteConfirmationForId?.let { targetId ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirmationForId = null },
            containerColor = MaxColors.Card,
            titleContentColor = MaxColors.Text,
            textContentColor = MaxColors.Muted,
            tonalElevation = 0.dp,
            title = { Text("Delete Chat", style = MaterialTheme.typography.titleMedium) },
            text = { Text("Are you sure you want to delete this chat? This action cannot be undone.") },
            confirmButton = {
                Button(
                    shape = CircleShape,
                    onClick = {
                        state.actions.deleteConversation(targetId)
                        showDeleteConfirmationForId = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaxColors.Error,
                        contentColor = MaxColors.Background,
                    ),
                    modifier = Modifier.handCursor(),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    shape = CircleShape,
                    onClick = { showDeleteConfirmationForId = null },
                    modifier = Modifier.handCursor(),
                ) {
                    Text("Cancel", color = MaxColors.Muted)
                }
            },
            shape = RoundedCornerShape(MaxRadii.Card),
        )
    }

    if (showContextDialog) {
        ContextSettingsDialog(
            onDismissRequest = { showContextDialog = false },
        )
    }
}

@Composable
private fun ContextSettingsDialog(
    onDismissRequest: () -> Unit,
) {
    val dataRepository = koinInject<DataRepository>()
    val contextFiles by dataRepository.contextFiles.collectAsStateWithLifecycle()
    val referencedIds by dataRepository.referencedConversationIds.collectAsStateWithLifecycle()
    val savedConversations by dataRepository.savedConversations.collectAsStateWithLifecycle()
    val currentConversationId by dataRepository.currentConversationId.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    val contextFilePicker = rememberFilePickerLauncher(
        type = FileKitType.File(),
    ) { file ->
        if (file != null) {
            scope.launch {
                try {
                    val content = file.readBytes().decodeToString()
                    dataRepository.addContextFile(file.name, content)
                } catch (_: Exception) {}
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = MaxColors.Card,
        titleContentColor = MaxColors.Text,
        textContentColor = MaxColors.Text,
        tonalElevation = 0.dp,
        title = {
            Text(
                text = "Context Settings",
                style = MaterialTheme.typography.titleMedium,
                color = MaxColors.Text,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "External Context Files",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaxColors.Text,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaxColors.Text,
                                contentColor = MaxColors.Background,
                            ),
                            onClick = { contextFilePicker.launch() },
                            modifier = Modifier.handCursor(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Icon(MaxOutlineIcons.Plus, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add File", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium))
                        }
                    }

                    if (contextFiles.isEmpty()) {
                        Text(
                            text = "No custom context files added.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaxColors.Muted,
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 120.dp)
                                .border(BorderStroke(1.dp, MaxColors.Outline), RoundedCornerShape(MaxRadii.Field))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            items(contextFiles, key = { it.name }) { file ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = file.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaxColors.Text,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(
                                        onClick = { dataRepository.removeContextFile(file.name) },
                                        modifier = Modifier.size(28.dp).handCursor(),
                                    ) {
                                        Icon(
                                            imageVector = MaxOutlineIcons.Trash,
                                            contentDescription = "Remove file",
                                            tint = MaxColors.Error,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaxColors.Outline)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Referenced Chats",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaxColors.Text,
                    )

                    val otherConversations = remember(savedConversations, currentConversationId) {
                        savedConversations.filter { it.id != currentConversationId && it.type != "heartbeat" }
                    }

                    if (otherConversations.isEmpty()) {
                        Text(
                            text = "No other active conversations available.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaxColors.Muted,
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 160.dp)
                                .border(BorderStroke(1.dp, MaxColors.Outline), RoundedCornerShape(MaxRadii.Field))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            items(otherConversations, key = { it.id }) { conv ->
                                val isChecked = referencedIds.contains(conv.id)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { dataRepository.toggleReferencedConversation(conv.id) }
                                        .handCursor()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { dataRepository.toggleReferencedConversation(conv.id) },
                                        modifier = Modifier.size(24.dp),
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = MaxColors.Accent,
                                            uncheckedColor = MaxColors.Muted,
                                            checkmarkColor = MaxColors.Background,
                                        ),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = conv.title.ifEmpty { "Untitled Chat" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaxColors.Text,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaxColors.Text,
                    contentColor = MaxColors.Background,
                ),
                onClick = onDismissRequest,
                modifier = Modifier.handCursor(),
            ) {
                Text("Done")
            }
        },
        shape = RoundedCornerShape(MaxRadii.Card),
    )
}
