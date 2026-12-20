package com.omnipad.data.repository

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import java.io.IOException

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
        context.dataStore.data
            .retryWhen { cause, attempt ->

                if (cause is IOException) {

                    val retryDelay = (
                            1_000L * (1L shl attempt.coerceAtMost(5).toInt())
                            ).coerceAtMost(30_000L)

                    Log.e(
                        "SettingsRepository",
                        "Failed to read settings. Retrying in ${retryDelay}ms.",
                        cause
                    )

                    delay(retryDelay)
                    true

                } else {
                    false
                }
            }
            .map { preferences ->
                preferences[ACTIVE_LAYOUT_ID]
            }

    suspend fun saveActiveLayoutId(id: String) {
        context.dataStore.edit { preferences ->
            preferences[ACTIVE_LAYOUT_ID] = id
        }
    }
}