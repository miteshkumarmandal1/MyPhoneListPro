package com.mkm.myphonelistpro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.mkm.myphonelistpro.utils.CallScreeningStore
import kotlinx.coroutines.launch

class PermissionsViewModel(
    private val callScreeningStore: CallScreeningStore
) : ViewModel() {

    val isCallScreeningApp = callScreeningStore.isCallScreeningApp.asLiveData()

    fun updateCallScreeningStatus(granted: Boolean) {
        viewModelScope.launch {
            callScreeningStore.setCallScreeningStatus(granted)
        }
    }
}

class PermissionsViewModelFactory(private val store: CallScreeningStore)
    : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return PermissionsViewModel(store) as T
    }
}
