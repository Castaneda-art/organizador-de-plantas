// Ubicación MVVM: app/src/main/java/com/univalle/organizadorplantas/data/local/datastore/UserPreferencesRepository.kt
package com.univalle.organizadorplantas.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val store: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.dataStore)
    private val preferences = store.data.catch { e ->
        if (e is IOException) {
            android.util.Log.e("Preferencias", "Error de lectura", e)
            emit(emptyPreferences())
        } else throw e
    }

    companion object {
        val DARK_THEME_KEY = booleanPreferencesKey("dark_theme_enabled")
        val WATERING_REMINDERS_KEY = booleanPreferencesKey("watering_reminders_enabled")
        val SEASONAL_TIPS_KEY = booleanPreferencesKey("seasonal_tips_enabled")
        val IS_LOGGED_IN_KEY = booleanPreferencesKey("is_logged_in")
        val USER_NAME_KEY = stringPreferencesKey("user_name")
        val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        val USER_PASSWORD_HASH_KEY = stringPreferencesKey("user_password_hash")
    }

    // Preferencias observables. Los valores por defecto coinciden con los de Ajustes.
    val isDarkTheme: Flow<Boolean> = preferences
        .map { preferences -> preferences[DARK_THEME_KEY] ?: false }

    val areWateringRemindersEnabled: Flow<Boolean> = preferences
        .map { preferences -> preferences[WATERING_REMINDERS_KEY] ?: true }

    val areSeasonalTipsEnabled: Flow<Boolean> = preferences
        .map { preferences -> preferences[SEASONAL_TIPS_KEY] ?: false }

    val isLoggedIn: Flow<Boolean> = preferences
        .map { preferences -> preferences[IS_LOGGED_IN_KEY] ?: false }

    val userName: Flow<String> = preferences
        .map { preferences -> preferences[USER_NAME_KEY] ?: "" }

    val userEmail: Flow<String> = preferences
        .map { preferences -> preferences[USER_EMAIL_KEY] ?: "" }

    val userPasswordHash: Flow<String> = preferences
        .map { preferences -> preferences[USER_PASSWORD_HASH_KEY] ?: "" }

    // Escrituras persistentes y asíncronas en DataStore.
    suspend fun setDarkTheme(enabled: Boolean) {
        store.edit { preferences ->
            preferences[DARK_THEME_KEY] = enabled
        }
    }

    suspend fun setWateringRemindersEnabled(enabled: Boolean) {
        store.edit { preferences ->
            preferences[WATERING_REMINDERS_KEY] = enabled
        }
    }

    suspend fun setSeasonalTipsEnabled(enabled: Boolean) {
        store.edit { preferences ->
            preferences[SEASONAL_TIPS_KEY] = enabled
        }
    }

    suspend fun registrarCuenta(nombre: String, correo: String, passwordHash: String) {
        store.edit { preferences ->
            preferences[USER_NAME_KEY] = nombre.trim()
            preferences[USER_EMAIL_KEY] = correo.trim().lowercase()
            preferences[USER_PASSWORD_HASH_KEY] = passwordHash
            preferences[IS_LOGGED_IN_KEY] = true
        }
    }

    suspend fun establecerSesionIniciada(iniciada: Boolean) {
        store.edit { preferences ->
            preferences[IS_LOGGED_IN_KEY] = iniciada
        }
    }

    suspend fun borrarCuenta() {
        store.edit { preferences ->
            preferences.remove(USER_NAME_KEY)
            preferences.remove(USER_EMAIL_KEY)
            preferences.remove(USER_PASSWORD_HASH_KEY)
            preferences[IS_LOGGED_IN_KEY] = false
        }
    }
}
