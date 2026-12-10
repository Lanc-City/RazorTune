package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.authDataStore by preferencesDataStore(name = "razortune_auth")

class AuthPreferencesStore(private val context: Context) {

    private object Keys {
        val YOUTUBE_COOKIE = stringPreferencesKey("youtube_cookie")
        val ACCOUNT_NAME = stringPreferencesKey("account_name")
        val ACCOUNT_EMAIL = stringPreferencesKey("account_email")
        val ACCOUNT_AVATAR_URL = stringPreferencesKey("account_avatar_url")
    }

    val cookieFlow: Flow<String?> = context.authDataStore.data.map { prefs ->
        prefs[Keys.YOUTUBE_COOKIE]?.takeIf { it.isNotBlank() }
    }

    val accountNameFlow: Flow<String?> = context.authDataStore.data.map { prefs ->
        prefs[Keys.ACCOUNT_NAME]?.takeIf { it.isNotBlank() }
    }

    val accountEmailFlow: Flow<String?> = context.authDataStore.data.map { prefs ->
        prefs[Keys.ACCOUNT_EMAIL]?.takeIf { it.isNotBlank() }
    }

    val accountAvatarUrlFlow: Flow<String?> = context.authDataStore.data.map { prefs ->
        prefs[Keys.ACCOUNT_AVATAR_URL]?.takeIf { it.isNotBlank() }
    }

    suspend fun getCookie(): String? = cookieFlow.first()

    suspend fun saveCookie(cookie: String) {
        context.authDataStore.edit { prefs ->
            prefs[Keys.YOUTUBE_COOKIE] = cookie
        }
    }

    suspend fun saveAccountInfo(name: String?, email: String?, avatarUrl: String?) {
        context.authDataStore.edit { prefs ->
            if (name != null) prefs[Keys.ACCOUNT_NAME] = name else prefs.remove(Keys.ACCOUNT_NAME)
            if (email != null) prefs[Keys.ACCOUNT_EMAIL] = email else prefs.remove(Keys.ACCOUNT_EMAIL)
            if (avatarUrl != null) prefs[Keys.ACCOUNT_AVATAR_URL] = avatarUrl else prefs.remove(Keys.ACCOUNT_AVATAR_URL)
        }
    }

    suspend fun clearCookie() {
        context.authDataStore.edit { prefs ->
            prefs.remove(Keys.YOUTUBE_COOKIE)
            prefs.remove(Keys.ACCOUNT_NAME)
            prefs.remove(Keys.ACCOUNT_EMAIL)
            prefs.remove(Keys.ACCOUNT_AVATAR_URL)
        }
    }

    suspend fun clearAccountInfo() {
        context.authDataStore.edit { prefs ->
            prefs.remove(Keys.ACCOUNT_NAME)
            prefs.remove(Keys.ACCOUNT_EMAIL)
            prefs.remove(Keys.ACCOUNT_AVATAR_URL)
        }
    }
}
