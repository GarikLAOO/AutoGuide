package com.autoguide.app.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveUserSession(userId: Long, userName: String) {
        prefs.edit {
            putLong(KEY_USER_ID, userId)
                .putString(KEY_USER_NAME, userName)
                .putBoolean(KEY_IS_GUEST, false)
        }
    }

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

    companion object {
        private const val PREFS_NAME = "autoguide_session_prefs"
        private const val KEY_USER_ID = "key_user_id"
        private const val KEY_USER_NAME = "key_user_name"
        private const val KEY_IS_GUEST = "key_is_guest"
        const val NO_USER = -1L
        private const val KEY_THEME_MODE = "key_theme_mode"
        const val THEME_SYSTEM = 0
        const val THEME_LIGHT = 1
        const val THEME_DARK = 2
    }
}