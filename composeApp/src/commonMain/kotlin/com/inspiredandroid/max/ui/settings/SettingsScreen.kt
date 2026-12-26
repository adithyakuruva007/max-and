@file:OptIn(ExperimentalMaterial3Api::class)

package com.inspiredandroid.max.ui.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inspiredandroid.max.PlatformBackHandler
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.MaxMotion
import com.inspiredandroid.max.ui.MaxRadii
import com.inspiredandroid.max.ui.components.MaxGroupedCard
import com.inspiredandroid.max.ui.components.MaxListRow
import com.inspiredandroid.max.ui.components.MaxRoundIconButton
import com.inspiredandroid.max.ui.components.MaxSectionLabel
import com.inspiredandroid.max.ui.components.MaxTopBar
import com.inspiredandroid.max.ui.components.VerticalScrollbarForScroll
import com.inspiredandroid.max.ui.handCursor
import com.inspiredandroid.max.ui.icons.MaxOutlineIcons
import com.inspiredandroid.max.ui.maxAdaptiveCardBorder
import com.inspiredandroid.max.ui.maxAdaptiveCardColors
import kotlinx.collections.immutable.toImmutableList
import max.composeapp.generated.resources.Res
import max.composeapp.generated.resources.settings_ai_mistakes_warning
import max.composeapp.generated.resources.settings_tab_agent
import max.composeapp.generated.resources.settings_tab_general
import max.composeapp.generated.resources.settings_tab_integrations
import max.composeapp.generated.resources.settings_tab_sandbox
import max.composeapp.generated.resources.settings_tab_services
import max.composeapp.generated.resources.settings_tab_tools
import max.composeapp.generated.resources.snackbar_email_removed
import max.composeapp.generated.resources.snackbar_mcp_server_removed
import max.composeapp.generated.resources.snackbar_memory_deleted
import max.composeapp.generated.resources.snackbar_service_removed
import max.composeapp.generated.resources.snackbar_skill_removed
import max.composeapp.generated.resources.snackbar_task_cancelled
import max.composeapp.generated.resources.snackbar_undo
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

internal val StatusColorConnected = MaxColors.Ok
internal val StatusColorChecking = MaxColors.Warning
internal val StatusColorError = MaxColors.Error
internal val StatusColorUnknown = MaxColors.Muted

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel(),
    sandboxViewModel: SandboxViewModel = koinViewModel(),
    onNavigateBack: () -> Unit,
    navigationTabBar: (@Composable () -> Unit)? = null,
    onToggleSidebar: () -> Unit = {},
    isSidebarExpanded: Boolean = true,
    initialTab: SettingsTab? = null,
    exitDirectlyFromInitialTab: Boolean = false,
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val sandboxState by sandboxViewModel.state.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onScreenVisible()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    SettingsScreenContent(
        uiState = uiState,
        actions = viewModel.actions,
        sandboxState = sandboxState,
        onToggleSandbox = sandboxViewModel::onToggleSandbox,
        onSetupSandbox = sandboxViewModel::onSetupSandbox,
        onCancelSandbox = sandboxViewModel::onCancelSandbox,
        onResetSandbox = sandboxViewModel::onResetSandbox,
        onInstallPackages = sandboxViewModel::onInstallPackages,
        onNavigateBack = onNavigateBack,
        navigationTabBar = navigationTabBar,
        onToggleSidebar = onToggleSidebar,
        isSidebarExpanded = isSidebarExpanded,
        initialTab = initialTab,
        exitDirectlyFromInitialTab = exitDirectlyFromInitialTab,
    )
}

@Composable
fun SettingsScreenContent(
    uiState: SettingsUiState,
    actions: SettingsActions = SettingsActions.NoOp,
    sandboxState: SandboxUiState = SandboxUiState(),
    onToggleSandbox: (Boolean) -> Unit = {},
    onSetupSandbox: () -> Unit = {},
    onCancelSandbox: () -> Unit = {},
    onResetSandbox: () -> Unit = {},
    onInstallPackages: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    navigationTabBar: (@Composable () -> Unit)? = null,
    onToggleSidebar: () -> Unit = {},
    isSidebarExpanded: Boolean = true,
    initialTab: SettingsTab? = null,
    exitDirectlyFromInitialTab: Boolean = false,
) {
    var activeTabName by rememberSaveable(initialTab) { mutableStateOf(initialTab?.name) }
    val activeTab = activeTabName?.let { name -> SettingsTab.entries.firstOrNull { it.name == name } }

    LaunchedEffect(initialTab) {
        if (initialTab != null) {
            actions.onSelectTab(initialTab)
        }
    }

    val openTab: (SettingsTab) -> Unit = { tab ->
        actions.onSelectTab(tab)
        activeTabName = tab.name
    }

    val subActions = remember(actions) {
        actions.copy(onSelectTab = openTab)
    }

    val canPopToSettingsList = activeTab != null && !(exitDirectlyFromInitialTab && activeTab == initialTab)

    // System back on a sub-screen returns to the grouped list unless opened directly from Chat (e.g. Services).
    PlatformBackHandler(enabled = canPopToSettingsList) {
        activeTabName = null
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val undoLabel = stringResource(Res.string.snackbar_undo)
    val memoryDeletedMsg = stringResource(Res.string.snackbar_memory_deleted)
    val taskCancelledMsg = stringResource(Res.string.snackbar_task_cancelled)
    val emailRemovedMsg = stringResource(Res.string.snackbar_email_removed)
    val serviceRemovedMsg = stringResource(Res.string.snackbar_service_removed)
    val mcpServerRemovedMsg = stringResource(Res.string.snackbar_mcp_server_removed)
    val skillRemovedMsg = stringResource(Res.string.snackbar_skill_removed)

    LaunchedEffect(uiState.pendingDeletion) {
        val deletion = uiState.pendingDeletion ?: return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        val message = when (deletion) {
            is PendingDeletion.Memory -> memoryDeletedMsg
            is PendingDeletion.Task -> taskCancelledMsg
            is PendingDeletion.EmailAccount -> emailRemovedMsg
            is PendingDeletion.Service -> serviceRemovedMsg
            is PendingDeletion.McpServer -> mcpServerRemovedMsg
            is PendingDeletion.Skill -> skillRemovedMsg
        }
        val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = undoLabel,
            duration = SnackbarDuration.Short,
        )
        if (result == SnackbarResult.ActionPerformed) {
            actions.onUndoDelete()
        }
    }

    val pendingDeletion = uiState.pendingDeletion
    val filteredMemories = remember(uiState.memories, pendingDeletion) {
        if (pendingDeletion is PendingDeletion.Memory) uiState.memories.filter { it.key != pendingDeletion.key }.toImmutableList() else uiState.memories
    }
    val filteredTasks = remember(uiState.scheduledTasks, pendingDeletion) {
        if (pendingDeletion is PendingDeletion.Task) uiState.scheduledTasks.filter { it.id != pendingDeletion.id }.toImmutableList() else uiState.scheduledTasks
    }
    val filteredEmailAccounts = remember(uiState.emailAccounts, pendingDeletion) {
        if (pendingDeletion is PendingDeletion.EmailAccount) uiState.emailAccounts.filter { it.id != pendingDeletion.id }.toImmutableList() else uiState.emailAccounts
    }
    val filteredServices = remember(uiState.configuredServices, pendingDeletion) {
        if (pendingDeletion is PendingDeletion.Service) uiState.configuredServices.filter { it.instanceId != pendingDeletion.instanceId }.toImmutableList() else uiState.configuredServices
    }
    val filteredMcpServers = remember(uiState.mcpServers, pendingDeletion) {
        if (pendingDeletion is PendingDeletion.McpServer) uiState.mcpServers.filter { it.id != pendingDeletion.serverId }.toImmutableList() else uiState.mcpServers
    }
    val filteredSkills = remember(uiState.skills, pendingDeletion) {
        if (pendingDeletion is PendingDeletion.Skill) uiState.skills.filter { it.id != pendingDeletion.id }.toImmutableList() else uiState.skills
    }

    val filteredUiState = remember(uiState, filteredMemories, filteredTasks, filteredEmailAccounts, filteredServices, filteredMcpServers, filteredSkills) {
        uiState.copy(
            memories = filteredMemories,
            scheduledTasks = filteredTasks,
            emailAccounts = filteredEmailAccounts,
            configuredServices = filteredServices,
            mcpServers = filteredMcpServers,
            skills = filteredSkills,
        )
    }

    val visibleTabs = remember(sandboxState.showSandbox) {
        SettingsTab.entries.filter { it != SettingsTab.Sandbox || sandboxState.showSandbox }.toImmutableList()
    }

    val headerTitle = activeTab?.let { settingsTabLabel(it) } ?: "Settings"
    val handleBack: () -> Unit = {
        if (canPopToSettingsList) {
            activeTabName = null
        } else {
            onNavigateBack()
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaxColors.Background)
            .navigationBarsPadding()
            .statusBarsPadding()
            .imePadding(),
    ) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = CenterHorizontally) {
            MaxTopBar(
                title = headerTitle,
                leading = {
                    MaxRoundIconButton(
                        icon = MaxOutlineIcons.ChevronLeft,
                        contentDescription = "Back",
                        onClick = handleBack,
                    )
                },
                trailing = null,
            )

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    val fromTab = initialState
                    val toTab = targetState
                    val isBackToList = fromTab != null && toTab == null
                    val isTabOrderBack = fromTab != null && toTab != null &&
                        toTab.ordinal < fromTab.ordinal
                    if (isBackToList || isTabOrderBack) {
                        MaxMotion.sharedAxisXBack()
                    } else {
                        MaxMotion.sharedAxisXForward()
                    }
                },
                modifier = Modifier.weight(1f).fillMaxWidth(),
                label = "settings_navigation",
            ) { currentDetail ->
                val settingsScrollState = rememberScrollState()
                Box(Modifier.fillMaxSize()) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(settingsScrollState),
                        horizontalAlignment = CenterHorizontally,
                    ) {
                        val maxContentWidth = when (currentDetail) {
                            null, SettingsTab.Services -> 560.dp
                            else -> 900.dp
                        }
                        Column(
                            Modifier
                                .widthIn(max = maxContentWidth)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalAlignment = CenterHorizontally,
                        ) {
                            if (currentDetail == null) {
                                MaxSectionLabel(text = "Assistant")
                                MaxGroupedCard {
                                    visibleTabs.forEach { tab ->
                                        val countBadge = if (tab == SettingsTab.Services && filteredUiState.configuredServices.isNotEmpty()) {
                                            filteredUiState.configuredServices.size.toString()
                                        } else {
                                            null
                                        }
                                        MaxListRow(
                                            title = settingsTabLabel(tab),
                                            trailingText = countBadge,
                                            leading = {
                                                Icon(
                                                    imageVector = settingsTabIcon(tab),
                                                    contentDescription = null,
                                                    tint = MaxColors.Accent,
                                                    modifier = Modifier.size(22.dp),
                                                )
                                            },
                                            trailing = {
                                                Icon(
                                                    imageVector = MaxOutlineIcons.ChevronRight,
                                                    contentDescription = null,
                                                    tint = MaxColors.Text,
                                                    modifier = Modifier.size(22.dp),
                                                )
                                            },
                                            onClick = { openTab(tab) },
                                        )
                                    }
                                }
                                BottomInfo()
                            } else {
                                Spacer(Modifier.height(8.dp))
                                when (currentDetail) {
                                    SettingsTab.General -> {
                                        GeneralContent(uiState = filteredUiState, actions = subActions)
                                    }

                                    SettingsTab.Agent -> {
                                        AgentContent(uiState = filteredUiState, actions = subActions)
                                    }

                                    SettingsTab.Services -> {
                                        ServicesContent(uiState = filteredUiState, actions = subActions)
                                    }

                                    SettingsTab.Integrations -> {
                                        IntegrationsContent(
                                            state = filteredUiState,
                                            actions = subActions,
                                        )
                                    }

                                    SettingsTab.Tools -> {
                                        ToolsContent(
                                            tools = filteredUiState.tools,
                                            onToggleTool = subActions.onToggleTool,
                                            mcpServers = filteredUiState.mcpServers,
                                            onAddMcpServer = subActions.onAddMcpServer,
                                            onRemoveMcpServer = subActions.onRemoveMcpServer,
                                            onToggleMcpServer = subActions.onToggleMcpServer,
                                            onRefreshMcpServer = subActions.onRefreshMcpServer,
                                            showAddMcpServerDialog = filteredUiState.showAddMcpServerDialog,
                                            onShowAddMcpServerDialog = subActions.onShowAddMcpServerDialog,
                                            onAddPopularMcpServer = subActions.onAddPopularMcpServer,
                                            skills = filteredUiState.skills,
                                            onUninstallSkill = subActions.onUninstallSkill,
                                            showAddSkillDialog = filteredUiState.showAddSkillDialog,
                                            onShowAddSkillDialog = subActions.onShowAddSkillDialog,
                                            onInstallGitHubSkill = subActions.onInstallGitHubSkill,
                                            onInstallBrowsedSkill = subActions.onInstallBrowsedSkill,
                                            isInstallingSkill = filteredUiState.isInstallingSkill,
                                            skillInstallError = filteredUiState.skillInstallError,
                                            browsableSkills = filteredUiState.browsableSkills,
                                            isBrowsingSkills = filteredUiState.isBrowsingSkills,
                                            browseSkillsFailed = filteredUiState.browseSkillsFailed,
                                            showSkills = sandboxState.showSandbox,
                                            isSandboxInstalled = sandboxState.sandboxInstalled,
                                            onNavigateToSandbox = { openTab(SettingsTab.Sandbox) },
                                        )
                                    }

                                    SettingsTab.Sandbox -> {
                                        SandboxSettingsCard(
                                            sandboxState = sandboxState,
                                            onToggleSandbox = onToggleSandbox,
                                            onSetupSandbox = onSetupSandbox,
                                            onCancelSandbox = onCancelSandbox,
                                            onResetSandbox = onResetSandbox,
                                            onInstallPackages = onInstallPackages,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(24.dp))
                            }
                        }
                    }
                    VerticalScrollbarForScroll(
                        scrollState = settingsScrollState,
                        modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                    )
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = MaxColors.Card,
                contentColor = MaxColors.Text,
                actionColor = MaxColors.Accent,
                shape = RoundedCornerShape(MaxRadii.Card),
            )
        }
    }
}

@Composable
private fun settingsTabLabel(tab: SettingsTab): String = when (tab) {
    SettingsTab.General -> stringResource(Res.string.settings_tab_general)
    SettingsTab.Agent -> stringResource(Res.string.settings_tab_agent)
    SettingsTab.Services -> stringResource(Res.string.settings_tab_services)
    SettingsTab.Tools -> stringResource(Res.string.settings_tab_tools)
    SettingsTab.Sandbox -> stringResource(Res.string.settings_tab_sandbox)
    SettingsTab.Integrations -> stringResource(Res.string.settings_tab_integrations)
}

private fun settingsTabIcon(tab: SettingsTab): ImageVector = when (tab) {
    SettingsTab.General -> MaxOutlineIcons.Settings
    SettingsTab.Agent -> MaxOutlineIcons.Agent
    SettingsTab.Services -> MaxOutlineIcons.Services
    SettingsTab.Tools -> MaxOutlineIcons.Tools
    SettingsTab.Sandbox -> MaxOutlineIcons.Sandbox
    SettingsTab.Integrations -> MaxOutlineIcons.Integrations
}

@Composable
private fun BottomInfo() {
    Text(
        text = stringResource(Res.string.settings_ai_mistakes_warning),
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
        textAlign = TextAlign.Center,
        color = MaxColors.Muted,
        modifier = Modifier.fillMaxWidth().padding(24.dp),
    )
}

@Composable
internal fun SettingsCard(
    modifier: Modifier = Modifier,
    innerPadding: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(MaxRadii.Card),
        colors = maxAdaptiveCardColors(),
        border = maxAdaptiveCardBorder(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick).handCursor() else Modifier)
                .then(if (innerPadding) Modifier.padding(16.dp) else Modifier),
        ) {
            content()
        }
    }
}

@Composable
internal fun ToggleableHeadline(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val switchInteractionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = switchInteractionSource,
                indication = null,
            ) { onCheckedChange(!checked) }
            .handCursor(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
            color = MaxColors.Text,
            modifier = Modifier.weight(1f),
        )
        actions()
        Switch(
            checked = checked,
            onCheckedChange = null,
            interactionSource = switchInteractionSource,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaxColors.Background,
                checkedTrackColor = MaxColors.Accent,
                uncheckedThumbColor = MaxColors.Muted,
                uncheckedTrackColor = MaxColors.Outline,
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
    Spacer(Modifier.height(4.dp))
    Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = MaxColors.Muted,
    )
}
