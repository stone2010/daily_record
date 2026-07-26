package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_settings")

class UserPreferencesRepository(private val context: Context) {

    companion object {
        val KEY_QUICK_MODE = booleanPreferencesKey("quick_mode")
        val KEY_AUTO_SYNC = booleanPreferencesKey("auto_sync")
        val KEY_FONT_SIZE = stringPreferencesKey("font_size") // "Small", "Medium", "Large"
        val KEY_THEME_COLOR = stringPreferencesKey("theme_color") // "Indigo", "Teal", "Amber", "Emerald", "Rose"
        val KEY_STARTUP_SCREEN = stringPreferencesKey("startup_screen") // "home", "calendar", "stats"
        val KEY_USER_ID = stringPreferencesKey("user_id")
        val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        val KEY_USER_TOKEN = stringPreferencesKey("user_token")
        val KEY_USER_NICKNAME = stringPreferencesKey("user_nickname")
        val KEY_CUSTOM_QUOTES = stringSetPreferencesKey("custom_quotes")
    }

    val customQuotesFlow: Flow<List<String>> = context.dataStore.data.map { prefs ->
        prefs[KEY_CUSTOM_QUOTES]?.toList() ?: emptyList()
    }

    val quickModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_QUICK_MODE] ?: true
    }

    val autoSyncFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_AUTO_SYNC] ?: true
    }

    val fontSizeFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_FONT_SIZE] ?: "Medium"
    }

    val themeColorFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_THEME_COLOR] ?: "Indigo"
    }

    val startupScreenFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_STARTUP_SCREEN] ?: "home"
    }

    val userIdFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_USER_ID]
    }

    val userEmailFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_USER_EMAIL]
    }

    val userTokenFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_USER_TOKEN]
    }

    val userNicknameFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_USER_NICKNAME]
    }

    suspend fun setQuickMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_QUICK_MODE] = enabled }
    }

    suspend fun setAutoSync(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_AUTO_SYNC] = enabled }
    }

    suspend fun setFontSize(size: String) {
        context.dataStore.edit { prefs -> prefs[KEY_FONT_SIZE] = size }
    }

    suspend fun setThemeColor(color: String) {
        context.dataStore.edit { prefs -> prefs[KEY_THEME_COLOR] = color }
    }

    suspend fun setStartupScreen(screen: String) {
        context.dataStore.edit { prefs -> prefs[KEY_STARTUP_SCREEN] = screen }
    }

    suspend fun setUserSession(id: String, email: String, token: String, nickname: String = "") {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_ID] = id
            prefs[KEY_USER_EMAIL] = email
            prefs[KEY_USER_TOKEN] = token
            prefs[KEY_USER_NICKNAME] = nickname
        }
    }

    suspend fun clearUserSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_USER_EMAIL)
            prefs.remove(KEY_USER_TOKEN)
            prefs.remove(KEY_USER_NICKNAME)
        }
    }

    suspend fun addCustomQuote(quote: String) {
        val trimmed = quote.trim()
        if (trimmed.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_CUSTOM_QUOTES] ?: emptySet()
            prefs[KEY_CUSTOM_QUOTES] = current + trimmed
        }
    }

    suspend fun removeCustomQuote(quote: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_CUSTOM_QUOTES] ?: emptySet()
            prefs[KEY_CUSTOM_QUOTES] = current - quote
        }
    }
}
