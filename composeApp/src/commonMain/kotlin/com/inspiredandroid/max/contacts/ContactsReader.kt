package com.inspiredandroid.max.contacts

import com.inspiredandroid.max.data.ContactRecord

expect class ContactsReader() {
    fun isSupported(): Boolean
    fun hasPermission(): Boolean
    suspend fun search(query: String, limit: Int): List<ContactRecord>
}
