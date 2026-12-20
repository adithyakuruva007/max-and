package com.inspiredandroid.max

import com.inspiredandroid.max.data.AppSettings
import com.inspiredandroid.max.data.ConversationStorage
import com.inspiredandroid.max.data.DataRepository
import com.inspiredandroid.max.data.EmailStore
import com.inspiredandroid.max.data.HeartbeatManager
import com.inspiredandroid.max.data.MemoryStore
import com.inspiredandroid.max.data.NotificationStore
import com.inspiredandroid.max.data.RemoteDataRepository
import com.inspiredandroid.max.data.SmsDraftStore
import com.inspiredandroid.max.data.SmsStore
import com.inspiredandroid.max.data.TaskScheduler
import com.inspiredandroid.max.data.TaskStore
import com.inspiredandroid.max.data.ToolExecutor
import com.inspiredandroid.max.data.runMigrations
import com.inspiredandroid.max.email.EmailPoller
import com.inspiredandroid.max.inference.createLocalInferenceEngine
import com.inspiredandroid.max.mcp.McpServerManager
import com.inspiredandroid.max.network.Requests
import com.inspiredandroid.max.notifications.NotificationReader
import com.inspiredandroid.max.contacts.ContactsReader
import com.inspiredandroid.max.skills.SkillManager
import com.inspiredandroid.max.sms.SmsPoller
import com.inspiredandroid.max.sms.SmsReader
import com.inspiredandroid.max.sms.SmsSender
import com.inspiredandroid.max.tools.CalendarPermissionController
import com.inspiredandroid.max.tools.ContactsPermissionController
import com.inspiredandroid.max.tools.NotificationListenerController
import com.inspiredandroid.max.tools.NotificationPermissionController
import com.inspiredandroid.max.tools.SmsPermissionController
import com.inspiredandroid.max.tools.SmsSendPermissionController
import com.inspiredandroid.max.ui.chat.ChatViewModel
import com.inspiredandroid.max.ui.sandbox.SandboxFileBrowserViewModel
import com.inspiredandroid.max.ui.sandbox.SandboxPackagesViewModel
import com.inspiredandroid.max.ui.sandbox.SandboxSessionViewModel
import com.inspiredandroid.max.ui.settings.SandboxViewModel
import com.inspiredandroid.max.ui.settings.SettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<CalendarPermissionController> { CalendarPermissionController() }
    single<ContactsPermissionController> { ContactsPermissionController() }
    single<NotificationPermissionController> { NotificationPermissionController() }
    single<SmsPermissionController> { SmsPermissionController() }
    single<SmsSendPermissionController> { SmsSendPermissionController() }
    single<SmsReader> { SmsReader() }
    single<SmsSender> { SmsSender() }
    single<NotificationListenerController> { NotificationListenerController() }
    single<NotificationReader> { NotificationReader() }
    single<ContactsReader> { ContactsReader() }
    single<AppSettings> {
        AppSettings(createSecureSettings()).also {
            it.runMigrations(createLegacySettings())
        }
    }
    single<Requests> {
        Requests()
    }
    single<ConversationStorage> {
        ConversationStorage(get())
    }
    single<ToolExecutor> {
        ToolExecutor()
    }
    single<MemoryStore> {
        MemoryStore(get())
    }
    single<TaskStore> {
        TaskStore(get())
    }
    single<EmailStore> {
        EmailStore(get())
    }
    single<EmailPoller> {
        EmailPoller(get<EmailStore>())
    }
    single<SmsStore> {
        SmsStore(get())
    }
    single<SmsPoller> {
        SmsPoller(get<SmsStore>(), get<SmsReader>())
    }
    single<SmsDraftStore> {
        SmsDraftStore(get())
    }
    single<NotificationStore> {
        NotificationStore(get())
    }

    single<HeartbeatManager> {
        HeartbeatManager(get(), get(), get(), get())
    }
    single<McpServerManager> {
        McpServerManager(get())
    }
    single<SkillManager> {
        SkillManager(get<SandboxController>())
    }
    single<RemoteDataRepository> {
        RemoteDataRepository(
            requests = get(),
            appSettings = get(),
            conversationStorage = get(),
            toolExecutor = get(),
            memoryStore = get(),
            taskStore = get(),
            heartbeatManager = get(),
            emailStore = get(),
            emailPoller = get(),
            smsStore = get(),
            smsPoller = get(),
            smsReader = get(),
            smsPermissionController = get(),
            smsSendPermissionController = get(),
            contactsPermissionController = get(),
            smsSender = get(),
            smsDraftStore = get(),
            notificationStore = get(),
            notificationListenerController = get(),
            mcpServerManager = get(),
            skillManager = get(),
            sandboxController = get(),
            localInferenceEngine = createLocalInferenceEngine(),
        )
    }
    single<DataRepository> { get<RemoteDataRepository>() }

    single<TaskScheduler> {
        TaskScheduler(
            get<DataRepository>(),
            get(),
            get(),
            get(),
            get(),
            get<EmailPoller>(),
            get<SmsStore>(),
            get<SmsPoller>(),
            get<NotificationStore>(),
        )
    }
    single<DaemonController> { createDaemonController() }
    single<SandboxController> { createSandboxController() }
    viewModel { SettingsViewModel(get<DataRepository>(), get<DaemonController>(), get<NotificationPermissionController>(), get<TaskScheduler>()) }
    viewModel { SandboxViewModel(get<DataRepository>(), get<SandboxController>()) }
    viewModel { SandboxFileBrowserViewModel(get<SandboxController>()) }
    viewModel { SandboxPackagesViewModel(get<SandboxController>()) }
    viewModel { SandboxSessionViewModel(get<SandboxController>(), get<DataRepository>()) }

    viewModel { ChatViewModel(get<DataRepository>(), get<TaskScheduler>()) }
}
