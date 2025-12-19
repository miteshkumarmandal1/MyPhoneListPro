package com.mkm.myphonelistpro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mkm.myphonelistpro.data.Contact
import com.mkm.myphonelistpro.data.ContactRepository
import com.mkm.myphonelistpro.data.Status
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

data class ContactUiState(
    val contacts: List<Contact> = emptyList(),
    val expandedContactId: Int? = null,
    val showConfirmDialog: Boolean = false,
    val dialogAction: DialogAction? = null,
    val pendingContact: Contact? = null,
    val searchQuery: String = "",
    val showOnlyFavorites: Boolean = false
)

data class StatusUiState(
    val isStatusSharingEnabled: Boolean = false,
    val selectedStatusName: String? = null,
    val statusList: List<Status> = emptyList(),
    val showAddEditDialog: Boolean = false,
    val editingStatus: Status? = null,
    val isNamePopupEnabled: Boolean = false,
    val isRingOnUrgentEnabled: Boolean = false
)


enum class DialogAction { DELETE, FAVORITE, UNFAVORITE }

class ContactViewModel(private val repository: ContactRepository) : ViewModel() {
    var editingMood=false;
    val allStatus = repository.allStatuses
    private val _uiState = MutableStateFlow(ContactUiState())
    val uiState: StateFlow<ContactUiState> = _uiState.asStateFlow()

    private val allContactsFlow = repository.allContacts

    private val _statusUiState = MutableStateFlow(StatusUiState())
    val statusUiState: StateFlow<StatusUiState> = _statusUiState.asStateFlow()

    init {
        // Observe Status list from DB in real-time
        viewModelScope.launch {
            repository.allStatuses.collect { list ->
                _statusUiState.update { it.copy(statusList = list) }
            }
        }

        // Observe toggle flows from DataStore (persistent)
        viewModelScope.launch {
            repository.statusSharingFlow.collect { enabled ->
                _statusUiState.update { it.copy(isStatusSharingEnabled = enabled) }
            }
        }

        viewModelScope.launch {
            repository.popupDuringCallFlow.collect { enabled ->
                _statusUiState.update { it.copy(isNamePopupEnabled = enabled) }
            }
        }

        viewModelScope.launch {
            repository.ringOnUrgentFlow.collect { enabled ->
                _statusUiState.update { it.copy(isRingOnUrgentEnabled = enabled) }
            }
        }

        viewModelScope.launch {
            repository.currentStatusFlow.collect { status->
                _statusUiState.update { it.copy(selectedStatusName = status) }
            }
        }
    }


    init {
        viewModelScope.launch {
            combine(
                allContactsFlow,
                _uiState.map { it.searchQuery }.distinctUntilChanged(),
                _uiState.map { it.showOnlyFavorites }.distinctUntilChanged()
            ) { allContacts, searchQuery, favoritesOnly ->
                var filtered = allContacts
                if (favoritesOnly) filtered = filtered.filter { it.isFavorite }
                if (searchQuery.isNotBlank()) {
                    filtered = filtered.filter {
                        it.name.contains(searchQuery, ignoreCase = true) ||
                                it.number.contains(searchQuery, ignoreCase = true)
                    }
                }
                filtered
            }.collect { filteredContacts ->
                _uiState.update { it.copy(contacts = filteredContacts) }
            }
        }
    }


    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleFavoritesFilter() {
        _uiState.update { it.copy(showOnlyFavorites = !it.showOnlyFavorites) }
    }

    fun toggleExpand(contactId: Int) {
        _uiState.update {
            it.copy(
                expandedContactId = if (it.expandedContactId == contactId) null else contactId
            )
        }
    }

    fun requestDelete(contact: Contact) {
        _uiState.update {
            it.copy(
                showConfirmDialog = true,
                dialogAction = DialogAction.DELETE,
                pendingContact = contact
            )
        }
    }

    fun requestFavoriteChange(contact: Contact) {
        val action = if (contact.isFavorite) DialogAction.UNFAVORITE else DialogAction.FAVORITE
        _uiState.update {
            it.copy(
                showConfirmDialog = true,
                dialogAction = action,
                pendingContact = contact
            )
        }
    }

    fun confirmAction() {
        val contact = _uiState.value.pendingContact ?: return
        when (_uiState.value.dialogAction) {
            DialogAction.DELETE -> deleteContact(contact)
            DialogAction.FAVORITE -> updateContact(contact.copy(isFavorite = true))
            DialogAction.UNFAVORITE -> updateContact(contact.copy(isFavorite = false))
            else -> {}
        }
        dismissDialog()
    }

    fun dismissDialog() {
        _uiState.update {
            it.copy(showConfirmDialog = false, dialogAction = null, pendingContact = null)
        }
    }

    fun insertContact(contact: Contact) = viewModelScope.launch {
        repository.insert(contact)
    }

    fun updateContact(contact: Contact) = viewModelScope.launch {
        repository.update(contact)
    }

    fun deleteContact(contact: Contact) = viewModelScope.launch {
        repository.delete(contact)
    }

    fun getAllContactsBlocking(): List<Contact> {
        return runBlocking {
            repository.getAllContacts() // Suspend function converted to blocking
        }
    }


    fun selectStatus(status: Status) {
        _statusUiState.update { currentState ->
            currentState.copy(selectedStatusName = status.name)
        }
       setCurrentStatus()
    }

    // ✅ Database operations
    fun insertStatus(status: Status) = viewModelScope.launch {
        if(editingMood) {
            updateStatus(status)
            editingMood=false;
        }
        else
            repository.insertStatus(status)
    }

    fun updateStatus(status: Status) = viewModelScope.launch {
        repository.updateStatus(status)
    }

    fun deleteStatus(status: Status) = viewModelScope.launch {
        repository.deleteStatus(status)
    }

    // ✅ Toggles — now properly based on current UI state
    fun toggleStatusSharing() = viewModelScope.launch {
        val current = _statusUiState.value.isStatusSharingEnabled
        repository.setStatusSharing(!current)
    }

    fun togglePopupDuringCall() = viewModelScope.launch {
        val current = _statusUiState.value.isNamePopupEnabled
        repository.setPopupDuringCall(!current)
    }

    fun toggleRingOnUrgent() = viewModelScope.launch {
        val current = _statusUiState.value.isRingOnUrgentEnabled
        repository.setRingOnUrgent(!current)
    }

    fun setCurrentStatus() = viewModelScope.launch {
        val status = _statusUiState.value.selectedStatusName
        repository.setCurrentStatus(status?:"Error")
    }

    // ✅ Dialog handling
    fun showAddStatusDialog() {
        _statusUiState.update { currentState ->
            currentState.copy(
                showAddEditDialog = true,
                editingStatus = null // ensures “Add” mode is clean
            )
        }
    }

    fun dismissAddEditDialog() {
        _statusUiState.update { currentState ->
            currentState.copy(
                showAddEditDialog = false,
                editingStatus = null
            )
        }
    }

    fun editStatus(status: Status) {
        editingMood=true;
        _statusUiState.update { currentState ->
            currentState.copy(
                editingStatus = status,
                showAddEditDialog = true
            )
        }
    }




}

//Update aur Edit ko dekh le thik se ki kaise kaam karega yeh.

//Try to understand the view model code carefully, how and why and what?