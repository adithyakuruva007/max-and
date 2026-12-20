package com.inspiredandroid.max.contacts

import com.inspiredandroid.max.data.ContactRecord

actual class ContactsReader actual constructor() {
    actual fun isSupported(): Boolean = false
    actual fun hasPermission(): Boolean = false
    actual suspend fun search(query: String, limit: Int): List<ContactRecord> = emptyList()
}
