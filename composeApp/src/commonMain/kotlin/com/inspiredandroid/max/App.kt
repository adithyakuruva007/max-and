@file:OptIn(ExperimentalMaterial3Api::class)

package com.inspiredandroid.max

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.svg.SvgDecoder
import com.inspiredandroid.max.data.AppSettings
import com.inspiredandroid.max.tools.CalendarPermissionController
import com.inspiredandroid.max.tools.ContactsPermissionController
import com.inspiredandroid.max.tools.NotificationPermissionController
import com.inspiredandroid.max.tools.SetupCalendarPermissionHandler
import com.inspiredandroid.max.tools.SetupContactsPermissionHandler
import com.inspiredandroid.max.tools.SetupNotificationPermissionHandler
import com.inspiredandroid.max.tools.SetupSmsPermissionHandler
import com.inspiredandroid.max.tools.SetupSmsSendPermissionHandler
import com.inspiredandroid.max.tools.SmsPermissionController
import com.inspiredandroid.max.tools.SmsSendPermissionController
import com.inspiredandroid.max.ui.MaxColors
import com.inspiredandroid.max.ui.MaxDarkColorScheme
import com.inspiredandroid.max.ui.MaxMotion
import com.inspiredandroid.max.ui.Theme
import com.inspiredandroid.max.ui.chat.ChatScreen
import com.inspiredandroid.max.ui.chat.ChatViewModel
import com.inspiredandroid.max.ui.chat.composables.Sidebar
import com.inspiredandroid.max.ui.components.FullScreenImageHost
import com.inspiredandroid.max.ui.notifications.NotificationsScreen
import com.inspiredandroid.max.ui.rememberSandboxAwareUriHandler
import com.inspiredandroid.max.ui.settings.SettingsScreen
import com.inspiredandroid.max.ui.settings.SettingsTab
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import nl.marc_apps.tts.TextToSpeechInstance
import nl.marc_apps.tts.experimental.ExperimentalVoiceApi
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.dsl.koinConfiguration

@Serializable
@SerialName("home")
object Home

@Serializable
@SerialName("settings")
object Settings

@Serializable
@SerialName("notifications")
object Notifications

@Composable
fun App(
    navController: NavHostController,
    lightColorScheme: ColorScheme = MaxDarkColorScheme,
    darkColorScheme: ColorScheme = MaxDarkColorScheme,
    textToSpeech: TextToSpeechInstance? = null,
    isKoinStarted: Boolean = false,
    onAppOpens: ((Int) -> Unit)? = null,
) {
    setSingletonImageLoaderFactory { context: PlatformContext ->
        ImageLoader.Builder(context)
            .components {
                add(KtorNetworkFetcherFactory())
                add(SvgDecoder.Factory())
            }
            .build()
    }

    // Reuse global Koin if already started (Android Application class),
    // otherwise create a new instance (iOS, Desktop, Wasm).
    if (isKoinStarted) {
        AppContent(navController, lightColorScheme, darkColorScheme, textToSpeech, onAppOpens)
    } else {
        KoinApplication(
            configuration = koinConfiguration {
                modules(appModule)
            },
        ) {
            AppContent(navController, lightColorScheme, darkColorScheme, textToSpeech, onAppOpens)
        }
    }
}

@Composable
private fun AppContent(
    navController: NavHostController,
    lightColorScheme: ColorScheme,
    darkColorScheme: ColorScheme,
    textToSpeech: TextToSpeechInstance?,
    onAppOpens: ((Int) -> Unit)?,
) {
    val appSettings = koinInject<AppSettings>()

    // Track app opens after Koin is initialized
    onAppOpens?.let { callback ->
        LaunchedEffect(Unit) {
            callback(appSettings.trackAppOpen())
        }
    }

    // Set up permission handlers
    val calendarPermissionController = koinInject<CalendarPermissionController>()
    SetupCalendarPermissionHandler(calendarPermissionController)

    val notificationPermissionController = koinInject<NotificationPermissionController>()
    SetupNotificationPermissionHandler(notificationPermissionController)

    val smsPermissionController = koinInject<SmsPermissionController>()
    SetupSmsPermissionHandler(smsPermissionController)

    val smsSendPermissionController = koinInject<SmsSendPermissionController>()
    SetupSmsSendPermissionHandler(smsSendPermissionController)

    val contactsPermissionController = koinInject<ContactsPermissionController>()
    SetupContactsPermissionHandler(contactsPermissionController)

    // Set TTS voice to match system language
    @OptIn(ExperimentalVoiceApi::class)
    LaunchedEffect(textToSpeech) {
        val tts = textToSpeech ?: return@LaunchedEffect
        val systemLanguage = Locale.current.language
        val matchingVoice = tts.voices
            .firstOrNull { it.languageTag.startsWith(systemLanguage) }
        if (matchingVoice != null) {
            tts.currentVoice = matchingVoice
        }
    }

    val uiScale by appSettings.uiScaleFlow.collectAsStateWithLifecycle()
    val defaultDensity = LocalDensity.current
    val scaledDensity = remember(defaultDensity, uiScale) {
        Density(defaultDensity.density * uiScale, defaultDensity.fontScale)
    }

    val effectiveColorScheme = MaxDarkColorScheme

    val sandboxController = koinInject<SandboxController>()
    val sandboxAwareUriHandler = rememberSandboxAwareUriHandler(sandboxController)

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalUriHandler provides sandboxAwareUriHandler,
    ) {
        Theme(colorScheme = effectiveColorScheme) {
            FullScreenImageHost {
                val chatViewModel: ChatViewModel = koinViewModel()

                var sidebarExpanded by remember { mutableStateOf(currentPlatform !is Platform.Mobile) }
                var showSettingsInSidebar by remember { mutableStateOf(false) }
                // Kept intact during exit animation so closing a sub-screen doesn't flicker to the Settings list.
                var settingsInitialTab by remember { mutableStateOf<SettingsTab?>(null) }
                var settingsExitDirectly by remember { mutableStateOf(false) }
                var showNotificationsInSidebar by remember { mutableStateOf(false) }
                val chatUiState by chatViewModel.state.collectAsStateWithLifecycle()

                LaunchedEffect(chatViewModel) {
                    chatViewModel.navigateToNotificationsRequested.collect {
                        if (currentPlatform is Platform.Mobile) {
                            sidebarExpanded = false
                            showSettingsInSidebar = false
                            showNotificationsInSidebar = true
                        } else {
                            val currentDest = navController.currentBackStackEntry?.destination
                            val hasNotifications = currentDest?.route?.endsWith("Notifications") == true
                            if (!hasNotifications) {
                                navController.navigate(Notifications)
                            }
                        }
                    }
                }

                if (currentPlatform is Platform.Mobile) {
                    val keyboardController = LocalSoftwareKeyboardController.current
                    val focusManager = LocalFocusManager.current
                    val isKeyboardVisible = WindowInsets.ime.asPaddingValues().calculateBottomPadding() > 0.dp

                    PlatformBackHandler(enabled = isKeyboardVisible || showSettingsInSidebar || showNotificationsInSidebar || sidebarExpanded) {
                        if (isKeyboardVisible) {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        } else if (showSettingsInSidebar) {
                            chatViewModel.refreshSettings()
                            showSettingsInSidebar = false
                        } else if (showNotificationsInSidebar) {
                            showNotificationsInSidebar = false
                        } else if (sidebarExpanded) {
                            sidebarExpanded = false
                        }
                    }

                    CustomPixelSidebarDrawer(
                        sidebarExpanded = sidebarExpanded,
                        onCloseSidebar = { sidebarExpanded = false },
                        onOpenSidebar = { sidebarExpanded = true },
                        sidebarContent = {
                            Sidebar(
                                state = chatUiState,
                                currentConversationId = chatUiState.currentConversationId,
                                onNavigateToSettings = {
                                    sidebarExpanded = false
                                    settingsInitialTab = null
                                    settingsExitDirectly = false
                                    showSettingsInSidebar = true
                                    showNotificationsInSidebar = false
                                },
                                onNavigateToNotifications = {
                                    sidebarExpanded = false
                                    showNotificationsInSidebar = true
                                    showSettingsInSidebar = false
                                },
                                onToggleSidebar = { sidebarExpanded = false },
                                modifier = Modifier.fillMaxSize(),
                                onNewChatClicked = {
                                    showSettingsInSidebar = false
                                    showNotificationsInSidebar = false
                                    sidebarExpanded = false
                                },
                                onConversationClicked = { _ ->
                                    showSettingsInSidebar = false
                                    showNotificationsInSidebar = false
                                    sidebarExpanded = false
                                }
                            )
                        },
                        content = {
                            NavHost(
                                navController,
                                startDestination = Home,
                                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                            ) {
                                composable<Home> {
                                    ChatScreen(
                                        viewModel = chatViewModel,
                                        textToSpeech = textToSpeech,
                                        onNavigateToSettings = {
                                            sidebarExpanded = false
                                            settingsInitialTab = null
                                            settingsExitDirectly = false
                                            showSettingsInSidebar = true
                                            showNotificationsInSidebar = false
                                        },
                                        onNavigateToServices = {
                                            sidebarExpanded = false
                                            settingsInitialTab = SettingsTab.Services
                                            settingsExitDirectly = true
                                            showSettingsInSidebar = true
                                            showNotificationsInSidebar = false
                                        },
                                        onNavigateToNotifications = {
                                            sidebarExpanded = false
                                            showNotificationsInSidebar = true
                                            showSettingsInSidebar = false
                                        },
                                        isSandboxAvailable = currentPlatform is Platform.Mobile.Android,
                                        navigationTabBar = null,
                                        onToggleSidebar = { sidebarExpanded = !sidebarExpanded },
                                        isSidebarExpanded = sidebarExpanded,
                                    )
                                }
                            }
                        }
                    )

                    AnimatedVisibility(
                        visible = showSettingsInSidebar,
                        enter = MaxMotion.screenEnter(),
                        exit = MaxMotion.screenExit(),
                    ) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {},
                                ),
                        ) {
                            SettingsScreen(
                                onNavigateBack = {
                                    chatViewModel.refreshSettings()
                                    showSettingsInSidebar = false
                                },
                                navigationTabBar = null,
                                onToggleSidebar = { sidebarExpanded = false },
                                isSidebarExpanded = sidebarExpanded,
                                initialTab = settingsInitialTab,
                                exitDirectlyFromInitialTab = settingsExitDirectly,
                            )
                        }
                    }
                    AnimatedVisibility(
                        visible = showNotificationsInSidebar,
                        enter = MaxMotion.screenEnter(),
                        exit = MaxMotion.screenExit(),
                    ) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {},
                                ),
                        ) {
                            NotificationsScreen(
                                state = chatUiState,
                                onNavigateBack = {
                                    showNotificationsInSidebar = false
                                },
                                onNotificationClicked = { _ ->
                                    showNotificationsInSidebar = false
                                    sidebarExpanded = false
                                },
                            )
                        }
                    }
                } else {
                    Row(Modifier.fillMaxSize()) {
                        if (sidebarExpanded) {
                            Sidebar(
                                state = chatUiState,
                                currentConversationId = chatUiState.currentConversationId,
                                onNavigateToSettings = {
                                    settingsInitialTab = null
                                    settingsExitDirectly = false
                                    val currentRoute = navController.currentBackStackEntry?.destination?.route ?: ""
                                    if (currentRoute.contains("settings", ignoreCase = true)) {
                                        navController.navigate(Home) {
                                            popUpTo(Home) { inclusive = true }
                                        }
                                    } else {
                                        navController.navigate(Settings)
                                    }
                                },
                                onNavigateToNotifications = {
                                    val currentRoute = navController.currentBackStackEntry?.destination?.route ?: ""
                                    if (currentRoute.contains("notifications", ignoreCase = true)) {
                                        navController.navigate(Home) {
                                            popUpTo(Home) { inclusive = true }
                                        }
                                    } else {
                                        navController.navigate(Notifications)
                                    }
                                },
                                onToggleSidebar = { sidebarExpanded = false },
                                modifier = Modifier.width(280.dp).fillMaxHeight(),
                                onNewChatClicked = {
                                    navController.navigate(Home) {
                                        popUpTo(Home) { inclusive = true }
                                    }
                                },
                                onConversationClicked = { _ ->
                                    navController.navigate(Home) {
                                        popUpTo(Home) { inclusive = true }
                                    }
                                }
                            )
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            NavHost(
                                navController,
                                startDestination = Home,
                                enterTransition = { MaxMotion.navForwardEnter() },
                                exitTransition = { MaxMotion.navForwardExit() },
                                popEnterTransition = { MaxMotion.navPopEnter() },
                                popExitTransition = { MaxMotion.navPopExit() },
                                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                            ) {
                                composable<Home> {
                                    ChatScreen(
                                        viewModel = chatViewModel,
                                        textToSpeech = textToSpeech,
                                        onNavigateToSettings = {
                                            settingsInitialTab = null
                                            settingsExitDirectly = false
                                            val currentRoute = navController.currentBackStackEntry?.destination?.route ?: ""
                                            if (currentRoute.contains("settings", ignoreCase = true)) {
                                                navController.navigate(Home) {
                                                    popUpTo(Home) { inclusive = true }
                                                }
                                            } else {
                                                navController.navigate(Settings)
                                            }
                                        },
                                        onNavigateToServices = {
                                            settingsInitialTab = SettingsTab.Services
                                            settingsExitDirectly = true
                                            val currentRoute = navController.currentBackStackEntry?.destination?.route ?: ""
                                            if (currentRoute.contains("settings", ignoreCase = true)) {
                                                navController.navigate(Home) {
                                                    popUpTo(Home) { inclusive = true }
                                                }
                                            } else {
                                                navController.navigate(Settings)
                                            }
                                        },
                                        onNavigateToNotifications = {
                                            val currentRoute = navController.currentBackStackEntry?.destination?.route ?: ""
                                            if (currentRoute.contains("notifications", ignoreCase = true)) {
                                                navController.navigate(Home) {
                                                    popUpTo(Home) { inclusive = true }
                                                }
                                            } else {
                                                navController.navigate(Notifications)
                                            }
                                        },
                                        isSandboxAvailable = currentPlatform is Platform.Mobile.Android,
                                        navigationTabBar = null,
                                        onToggleSidebar = { sidebarExpanded = !sidebarExpanded },
                                        isSidebarExpanded = sidebarExpanded,
                                    )
                                }
                                composable<Settings> {
                                    SettingsScreen(
                                        onNavigateBack = {
                                            chatViewModel.refreshSettings()
                                            navController.navigateUp()
                                        },
                                        navigationTabBar = null,
                                        onToggleSidebar = { sidebarExpanded = !sidebarExpanded },
                                        isSidebarExpanded = sidebarExpanded,
                                        initialTab = settingsInitialTab,
                                        exitDirectlyFromInitialTab = settingsExitDirectly,
                                    )
                                }
                                composable<Notifications> {
                                    NotificationsScreen(
                                        state = chatUiState,
                                        onNavigateBack = {
                                            navController.navigateUp()
                                        },
                                        onNotificationClicked = { _ ->
                                            navController.popBackStack(Home, inclusive = false)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomPixelSidebarDrawer(
    sidebarExpanded: Boolean,
    onCloseSidebar: () -> Unit,
    onOpenSidebar: () -> Unit,
    sidebarContent: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val drawerWidthDp = 280.dp
    val drawerWidthPx = remember(density, drawerWidthDp) { with(density) { drawerWidthDp.toPx() } }

    val offsetX = remember { Animatable(if (sidebarExpanded) 0f else -drawerWidthPx) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(sidebarExpanded, drawerWidthPx) {
        val target = if (sidebarExpanded) 0f else -drawerWidthPx
        if (offsetX.value != target) {
            offsetX.animateTo(target, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
        }
    }

    val keyboardController = LocalSoftwareKeyboardController.current

    val edgeWidthPx = remember(density) { with(density) { 32.dp.toPx() } }
    val dragThresholdPx = remember(density) { with(density) { 12.dp.toPx() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(drawerWidthPx, sidebarExpanded, edgeWidthPx, dragThresholdPx) {
                awaitEachGesture {
                    val down = awaitFirstDown(pass = PointerEventPass.Initial)
                    val isLeftEdgeTouch = down.position.x <= edgeWidthPx

                    var dragging = false
                    var cancelled = false
                    var lastX = down.position.x
                    var lastY = down.position.y
                    var totalDragX = 0f
                    var totalDragY = 0f

                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break

                        val dragAmountX = change.position.x - lastX
                        val dragAmountY = change.position.y - lastY
                        lastX = change.position.x
                        lastY = change.position.y
                        totalDragX += dragAmountX
                        totalDragY += dragAmountY

                        if (!dragging && !cancelled) {
                            val absX = kotlin.math.abs(totalDragX)
                            val absY = kotlin.math.abs(totalDragY)
                            // Yield to vertical scrolling if user moves clearly vertically first.
                            if (absY > dragThresholdPx && absY > absX) {
                                cancelled = true
                                continue
                            }
                            val isOpeningSwipe = !sidebarExpanded && isLeftEdgeTouch && totalDragX > dragThresholdPx && absX > absY * 1.5f
                            val isClosingSwipe = sidebarExpanded && totalDragX < -dragThresholdPx && absX > absY * 1.5f
                            if (isOpeningSwipe || isClosingSwipe) {
                                dragging = true
                                keyboardController?.hide()
                            }
                        }

                        if (dragging) {
                            change.consume()
                            scope.launch {
                                val newOffset = (offsetX.value + dragAmountX).coerceIn(-drawerWidthPx, 0f)
                                offsetX.snapTo(newOffset)
                            }
                        }
                    }

                    if (dragging) {
                        scope.launch {
                            if (offsetX.value > -drawerWidthPx / 2f) {
                                offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                                onOpenSidebar()
                            } else {
                                offsetX.animateTo(-drawerWidthPx, tween(200))
                                onCloseSidebar()
                            }
                        }
                    }
                }
            }
    ) {
        content()

        val progress = ((drawerWidthPx + offsetX.value) / drawerWidthPx).coerceIn(0f, 1f)

        if (progress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 0.6f * progress }
                    .background(MaxColors.Scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            scope.launch {
                                offsetX.animateTo(-drawerWidthPx, tween(200))
                                onCloseSidebar()
                            }
                        }
                    )
            )
        }

        Surface(
            modifier = Modifier
                .width(drawerWidthDp)
                .fillMaxHeight()
                .graphicsLayer {
                    translationX = offsetX.value
                },
            shape = RoundedCornerShape(0.dp),
            color = MaxColors.Background,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
        ) {
            sidebarContent()
        }
    }
}
