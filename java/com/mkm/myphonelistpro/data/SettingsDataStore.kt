package com.mkm.myphonelistpro.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsDataStore(private val context: Context) {

    companion object {
        private val KEY_STATUS_SHARING = booleanPreferencesKey("status_sharing_enabled")
        private val KEY_POPUP_DURING_CALL = booleanPreferencesKey("popup_during_call_enabled")
        private val KEY_RING_ON_URGENT = booleanPreferencesKey("ring_on_urgent_enabled")

        // ⭐ New String Key
        val KEY_CURRENT_STATUS = stringPreferencesKey("current_status")
    }

    // Existing Boolean Flows
    val statusSharingFlow: Flow<Boolean> =
        context.dataStore.data.map { prefs -> prefs[KEY_STATUS_SHARING] ?: false }

    val popupDuringCallFlow: Flow<Boolean> =
        context.dataStore.data.map { prefs -> prefs[KEY_POPUP_DURING_CALL] ?: false }

    val ringOnUrgentFlow: Flow<Boolean> =
        context.dataStore.data.map { prefs -> prefs[KEY_RING_ON_URGENT] ?: false }

    // ⭐ New String Flow (Default = null)
    val currentStatusFlow: Flow<String?> =
        context.dataStore.data.map { prefs -> prefs[KEY_CURRENT_STATUS] }

    // Existing Boolean Writers
    suspend fun setStatusSharing(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_STATUS_SHARING] = enabled }
    }

    suspend fun setPopupDuringCall(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_POPUP_DURING_CALL] = enabled }
    }

    suspend fun setRingOnUrgent(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_RING_ON_URGENT] = enabled }
    }

    // ⭐ Writer for new String Preference
    suspend fun setCurrentStatus(status: String?) {
        context.dataStore.edit { prefs ->
            if (status == null) {
                prefs.remove(KEY_CURRENT_STATUS)   // default = null
            } else {
                prefs[KEY_CURRENT_STATUS] = status
            }
        }
    }
}
