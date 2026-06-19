package com.example.kopiqueapps.core

import android.content.Context

object PreferenceManager {

    private const val PREF_NAME = "kopique_prefs"

    private const val KEY_USERNAME = "username"
    private const val KEY_ROLE = "role"
    private const val KEY_IS_LOGIN = "is_login"

    private const val KEY_FAVORITES = "favorites"

    // =========================
    // SESSION LOGIN
    // =========================

    fun saveLogin(
        context: Context,
        username: String,
        role: String
    ) {

        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        pref.edit()
            .putBoolean(KEY_IS_LOGIN, true)
            .putString(KEY_USERNAME, username)
            .putString(KEY_ROLE, role)
            .apply()
    }

    fun logout(context: Context) {

        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        pref.edit()
            .clear()
            .apply()
    }

    fun isLoggedIn(context: Context): Boolean {

        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return pref.getBoolean(KEY_IS_LOGIN, false)
    }

    fun getUsername(context: Context): String {

        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return pref.getString(KEY_USERNAME, "") ?: ""
    }

    fun getRole(context: Context): String {

        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return pref.getString(KEY_ROLE, "") ?: ""
    }

    // =========================
    // FAVORITES
    // =========================

    fun saveFavorites(
        context: Context,
        favorites: Set<String>
    ) {

        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        pref.edit()
            .putStringSet(KEY_FAVORITES, favorites)
            .apply()
    }

    fun getFavorites(context: Context): Set<String> {

        val pref = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return pref.getStringSet(
            KEY_FAVORITES,
            emptySet()
        ) ?: emptySet()
    }
}