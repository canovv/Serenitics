package com.Srenitics.projectpab.data

import android.content.Context
import android.content.SharedPreferences

/**
 * UserPreferences untuk menyimpan session user yang sedang login dan pengaturan aplikasi
 */
class UserPreferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        "serenitics_prefs",
        Context.MODE_PRIVATE
    )

    companion object {
        // User Session Keys
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"

        // Settings Keys
        private const val KEY_REMINDER_ENABLED = "reminder_enabled"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
    }

    fun saveUserSession(userId: Long, username: String, fullName: String) {
        prefs.edit().apply {
            putLong(KEY_USER_ID, userId)
            putString(KEY_USERNAME, username)
            putString(KEY_FULL_NAME, fullName)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    fun getUserId(): Long {
        return prefs.getLong(KEY_USER_ID, -1)
    }

    fun getUsername(): String {
        return prefs.getString(KEY_USERNAME, "") ?: ""
    }

    fun getFullName(): String {
        return prefs.getString(KEY_FULL_NAME, "User") ?: "User"
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false) && getUserId() != -1L
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_USER_ID)
            .remove(KEY_USERNAME)
            .remove(KEY_FULL_NAME)
            .remove(KEY_IS_LOGGED_IN)
            .apply()
    }

    // --- Reminder Preferences ---

    fun saveReminderSettings(isEnabled: Boolean, hour: Int, minute: Int) {
        prefs.edit().apply {
            putBoolean(KEY_REMINDER_ENABLED, isEnabled)
            putInt(KEY_REMINDER_HOUR, hour)
            putInt(KEY_REMINDER_MINUTE, minute)
            apply()
        }
    }

    fun getReminderSettings(): Triple<Boolean, Int, Int> {
        val isEnabled = prefs.getBoolean(KEY_REMINDER_ENABLED, false)
        val hour = prefs.getInt(KEY_REMINDER_HOUR, 22) // Default to 22:00
        val minute = prefs.getInt(KEY_REMINDER_MINUTE, 0)
        return Triple(isEnabled, hour, minute)
    }
}
