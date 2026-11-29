package com.omnipad.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(
    name = "omnipad_settings"
)

class SettingsRepository(
    private val context: Context
) {

    companion object {
        private val ACTIVE_LAYOUT_ID =
            stringPreferencesKey("active_layout_id")
    }

    val activeLayoutId: Flow<String?> =
        context.dataStore.data.map { preferences ->
            preferences[ACTIVE_LAYOUT_ID]
        }

    suspend fun saveActiveLayoutId(id: String) {
        context.dataStore.edit { preferences ->
            preferences[ACTIVE_LAYOUT_ID] = id
        }
    }
}