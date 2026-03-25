package com.kerosene.testunisafe.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionManager(private val dataStore: DataStore<Preferences>) {

    private val registrationCodeKey = stringPreferencesKey("registration_code")
    private val authKeyKey = stringPreferencesKey("auth_key")

    val registrationCode: Flow<String?> = dataStore.data.map { preferences ->
        preferences[registrationCodeKey]
    }

    val authKey: Flow<String?> = dataStore.data.map { preferences ->
        preferences[authKeyKey]
    }

    suspend fun saveRegistrationCode(code: String) {
        dataStore.edit { preferences ->
            preferences[registrationCodeKey] = code
        }
    }

    suspend fun saveAuthKey(key: String) {
        dataStore.edit { preferences ->
            preferences[authKeyKey] = key
        }
    }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(registrationCodeKey)
            preferences.remove(authKeyKey)
        }
    }
}
