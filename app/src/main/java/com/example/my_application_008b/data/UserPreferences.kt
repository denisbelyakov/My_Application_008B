package com.example.my_application_008b.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

class UserPreferences(private val context: Context) {

    companion object {
        val KEY_PLAYER_NAME = stringPreferencesKey("player_name")
        val KEY_VIP_STATUS = booleanPreferencesKey("vip_status")
    }

    val playerNameFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_PLAYER_NAME] ?: "Hráč 1"
    }

    val vipStatusFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_VIP_STATUS] ?: false
    }

    suspend fun saveUserSettings(name: String, isVip: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_PLAYER_NAME] = name
            preferences[KEY_VIP_STATUS] = isVip
        }
    }
}
