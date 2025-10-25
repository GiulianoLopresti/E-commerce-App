package com.example.looprex.storage

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.sessionDataStore by preferencesDataStore(name = "session_prefs")

class SessionManager(private val context: Context) {

    companion object {
        private val IS_LOGGED_IN_KEY = booleanPreferencesKey("is_logged_in")
        private val USER_ID_KEY = longPreferencesKey("user_id")
    }

    // Guardar sesión
    suspend fun saveSession(userId: Long) {
        context.sessionDataStore.edit { prefs ->
            prefs[IS_LOGGED_IN_KEY] = true
            prefs[USER_ID_KEY] = userId
        }
    }

    // Limpiar sesión (logout)
    suspend fun clearSession() {
        context.sessionDataStore.edit { prefs ->
            prefs.clear()
        }
    }

    // Observar si hay sesión activa
    val isLoggedIn: Flow<Boolean> = context.sessionDataStore.data
        .map { prefs -> prefs[IS_LOGGED_IN_KEY] ?: false }

    // Obtener ID del usuario logueado
    val userId: Flow<Long?> = context.sessionDataStore.data
        .map { prefs -> prefs[USER_ID_KEY] }
}