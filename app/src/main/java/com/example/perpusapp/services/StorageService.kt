
package com.example.perpusapp.services

import android.content.Context
import android.content.SharedPreferences

class StorageService(context: Context) {

    companion object {
        private const val PREF_NAME = "perpus_preferences"
        private const val TOKEN_KEY = "auth_token"
    }

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

    // Cache token di memori
    @Volatile
    private var token: String? = prefs.getString(TOKEN_KEY, null)

    @Synchronized
    fun saveToken(value: String) {
        token = value

        prefs.edit()
            .putString(TOKEN_KEY, value)
            .apply()
    }

    @Synchronized
    fun getToken(): String? {
        return token
    }

    @Synchronized
    fun clearToken() {
        token = null

        prefs.edit()
            .remove(TOKEN_KEY)
            .apply()
    }

    fun hasToken(): Boolean {
        return !getToken().isNullOrBlank()
    }
}
