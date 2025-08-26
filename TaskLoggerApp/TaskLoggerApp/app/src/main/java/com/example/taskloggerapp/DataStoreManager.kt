package com.example.taskloggerapp

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "login_prefs")


class DataStoreManager(private val context: Context) {
    companion object {
        val NAME_KEY = stringPreferencesKey("name")
        val EMAIL_KEY = stringPreferencesKey("email")
        val PASSWORD_KEY = stringPreferencesKey("password")
        val IS_LOGGED_IN_KEY = booleanPreferencesKey("is_logged_in")
    }

    suspend fun saveLoginData(name: String, email: String, password: String) {
        context.dataStore.edit { prefs ->
            prefs[NAME_KEY] = name
            prefs[EMAIL_KEY] = email
            prefs[PASSWORD_KEY] = password
            prefs[IS_LOGGED_IN_KEY] = true
        }
    }

    val loginData: Flow<LoginData> = context.dataStore.data
        .map { prefs ->
            LoginData(
                name = prefs[NAME_KEY] ?: "",
                email = prefs[EMAIL_KEY] ?: "",
                password = prefs[PASSWORD_KEY] ?: "",
                isLoggedIn = prefs[IS_LOGGED_IN_KEY] ?: false
            )
        }
}

data class LoginData(
    val name: String,
    val email: String,
    val password: String,
    val isLoggedIn: Boolean = false
)