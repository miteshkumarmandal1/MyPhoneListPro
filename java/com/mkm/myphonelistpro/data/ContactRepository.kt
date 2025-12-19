package com.mkm.myphonelistpro.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking

class ContactRepository(
    private val dao: ContactDao,
    private val statusDao: StatusDao,
    private val settingsDataStore: SettingsDataStore
) {
    val allContacts: Flow<List<Contact>> = dao.getAllContacts()
    val allStatuses: Flow<List<Status>> = statusDao.getAllStatuses()
    suspend fun insert(contact: Contact) = dao.insertContact(contact)
    suspend fun update(contact: Contact) = dao.updateContact(contact)
    suspend fun delete(contact: Contact) = dao.deleteContact(contact)
    suspend fun getAllContacts(): List<Contact> = dao.getAllContactsOnce()
    fun getAllContactsBlocking(): List<Contact> {
        return runBlocking {
            dao.getAllContactsOnce()
        }
    }
    // 🔽 New helper: get one contact by number
    suspend fun getContactByNumber(phone: String): Contact? {
        return dao.getContactByNumber(phone)
    }
    // Status Operations
    suspend fun insertStatus(status: Status) = statusDao.insertStatus(status)
    suspend fun updateStatus(status: Status) = statusDao.updateStatus(status)
    suspend fun deleteStatus(status: Status) = statusDao.deleteStatus(status)

    // ✅ Persistent toggle flows
    val statusSharingFlow = settingsDataStore.statusSharingFlow
    val popupDuringCallFlow = settingsDataStore.popupDuringCallFlow
    val ringOnUrgentFlow = settingsDataStore.ringOnUrgentFlow
    val currentStatusFlow = settingsDataStore.currentStatusFlow

    suspend fun setStatusSharing(enabled: Boolean) = settingsDataStore.setStatusSharing(enabled)
    suspend fun setPopupDuringCall(enabled: Boolean) = settingsDataStore.setPopupDuringCall(enabled)
    suspend fun setRingOnUrgent(enabled: Boolean) = settingsDataStore.setRingOnUrgent(enabled)
    suspend fun setCurrentStatus(status: String) = settingsDataStore.setCurrentStatus(status)
}
