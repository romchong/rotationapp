package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.OrientationMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.rotateProDataStore: DataStore<Preferences> by preferencesDataStore(name = "rotate_pro_prefs")

enum class ThemePreference(val key: String) {
    SYSTEM("system"),
    DARK("dark"),
    LIGHT("light");

    companion object {
        fun fromKey(key: String?): ThemePreference =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

data class UserPreferences(
    val serviceEnabled: Boolean = false,
    val globalMode: OrientationMode = OrientationMode.AUTO_LANDSCAPE,
    val perAppRulesEnabled: Boolean = true,
    val protectHomeScreen: Boolean = true,
    val startOnBoot: Boolean = false,
    val showQuickNotification: Boolean = true,
    val languageCode: String = "km",
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
) {
    val isKhmer: Boolean get() = languageCode == "km"
}

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val SERVICE_ENABLED = booleanPreferencesKey("service_enabled")
        val GLOBAL_MODE = stringPreferencesKey("global_mode")
        val PER_APP_RULES_ENABLED = booleanPreferencesKey("per_app_rules_enabled")
        val PROTECT_HOME_SCREEN = booleanPreferencesKey("protect_home_screen")
        val START_ON_BOOT = booleanPreferencesKey("start_on_boot")
        val SHOW_QUICK_NOTIFICATION = booleanPreferencesKey("show_quick_notification")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
    }

    val preferencesFlow: Flow<UserPreferences> = context.rotateProDataStore.data.map { prefs ->
        UserPreferences(
            serviceEnabled = prefs[Keys.SERVICE_ENABLED] ?: false,
            globalMode = OrientationMode.fromKey(prefs[Keys.GLOBAL_MODE]),
            perAppRulesEnabled = prefs[Keys.PER_APP_RULES_ENABLED] ?: true,
            protectHomeScreen = prefs[Keys.PROTECT_HOME_SCREEN] ?: true,
            startOnBoot = prefs[Keys.START_ON_BOOT] ?: false,
            showQuickNotification = prefs[Keys.SHOW_QUICK_NOTIFICATION] ?: true,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "km",
            themePreference = ThemePreference.fromKey(prefs[Keys.THEME_PREFERENCE]),
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun setServiceEnabled(enabled: Boolean) {
        context.rotateProDataStore.edit { it[Keys.SERVICE_ENABLED] = enabled }
    }

    suspend fun setGlobalMode(mode: OrientationMode) {
        context.rotateProDataStore.edit { it[Keys.GLOBAL_MODE] = mode.key }
    }

    suspend fun setPerAppRulesEnabled(enabled: Boolean) {
        context.rotateProDataStore.edit { it[Keys.PER_APP_RULES_ENABLED] = enabled }
    }

    suspend fun setProtectHomeScreen(enabled: Boolean) {
        context.rotateProDataStore.edit { it[Keys.PROTECT_HOME_SCREEN] = enabled }
    }

    suspend fun setStartOnBoot(enabled: Boolean) {
        context.rotateProDataStore.edit { it[Keys.START_ON_BOOT] = enabled }
    }

    suspend fun setShowQuickNotification(enabled: Boolean) {
        context.rotateProDataStore.edit { it[Keys.SHOW_QUICK_NOTIFICATION] = enabled }
    }

    suspend fun setLanguageCode(code: String) {
        context.rotateProDataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.rotateProDataStore.edit { it[Keys.THEME_PREFERENCE] = theme.key }
    }
}
