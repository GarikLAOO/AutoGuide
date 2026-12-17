package com.autoguide.app.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.autoguide.app.util.CurrencyFormatter

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _currencyCode = MutableLiveData(getCurrencyCode())
    val currencyCode: LiveData<String> = _currencyCode

    fun saveUserSession(userId: Long, userName: String) {
        prefs.edit {
            putLong(KEY_USER_ID, userId)
                .putString(KEY_USER_NAME, userName)
                .putBoolean(KEY_IS_GUEST, false)
        }
    }

    fun saveCurrencyCode(code: String) {
        prefs.edit { putString(KEY_CURRENCY_CODE, code) }
        _currencyCode.value = code
    }

    fun getCurrencyCode(): String =
        prefs.getString(KEY_CURRENCY_CODE, CurrencyFormatter.USD) ?: CurrencyFormatter.USD
    fun startGuestSession() {
        prefs.edit {
            putLong(KEY_USER_ID, NO_USER)
                .putString(KEY_USER_NAME, "Гість")
                .putBoolean(KEY_IS_GUEST, true)
        }
    }

    fun getCurrentUserId(): Long = prefs.getLong(KEY_USER_ID, NO_USER)

    fun getCurrentUserName(): String = prefs.getString(KEY_USER_NAME, "") ?: ""

    fun isLoggedIn(): Boolean = getCurrentUserId() != NO_USER

    fun isGuest(): Boolean = prefs.getBoolean(KEY_IS_GUEST, false)

    fun hasActiveSession(): Boolean = isLoggedIn() || isGuest()

    fun saveThemeMode(mode: Int) {
        prefs.edit { putInt(KEY_THEME_MODE, mode) }
    }

    fun getThemeMode(): Int = prefs.getInt(KEY_THEME_MODE, THEME_SYSTEM)

    fun clearSession() {
        prefs.edit {
            remove(KEY_USER_ID)
                .remove(KEY_USER_NAME)
                .remove(KEY_IS_GUEST)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply()
    }

    fun isNotificationsEnabled(): Boolean =
        prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, false)

    fun setAutoSyncWifiEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SYNC_WIFI, enabled).apply()
    }

    fun isAutoSyncWifiEnabled(): Boolean =
        prefs.getBoolean(KEY_AUTO_SYNC_WIFI, true)

    companion object {
        private const val PREFS_NAME = "autoguide_session_prefs"
        private const val KEY_USER_ID = "key_user_id"
        private const val KEY_USER_NAME = "key_user_name"
        private const val KEY_IS_GUEST = "key_is_guest"
        const val NO_USER = -1L
        private const val KEY_CURRENCY_CODE = "key_currency_code"
        private const val KEY_THEME_MODE = "key_theme_mode"
        private const val KEY_NOTIFICATIONS_ENABLED = "key_notifications_enabled"
        private const val KEY_AUTO_SYNC_WIFI = "key_auto_sync_wifi"
        const val THEME_SYSTEM = 0
        const val THEME_LIGHT = 1
        const val THEME_DARK = 2
    }
}