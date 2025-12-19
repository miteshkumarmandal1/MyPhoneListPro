package com.mkm.myphonelistpro.utils

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Top-level declaration (outside any class or object)
val Context.dataStore: androidx.datastore.core.DataStore<Preferences> by preferencesDataStore(name = "call_screening_prefs")

object CallScreeningPreferencesKeys {
    val IS_CALL_SCREENING_APP = booleanPreferencesKey("is_call_screening_app")
}

class CallScreeningStore(private val context: Context) {

    // Use the property delegate instead of createDataStore
    private val dataStore = context.dataStore

    val isCallScreeningApp: Flow<Boolean> =
        dataStore.data.map { preferences ->
            preferences[CallScreeningPreferencesKeys.IS_CALL_SCREENING_APP] ?: false
        }

    suspend fun setCallScreeningStatus(isGranted: Boolean) {
        dataStore.edit { prefs ->
            prefs[CallScreeningPreferencesKeys.IS_CALL_SCREENING_APP] = isGranted
        }
    }
}

