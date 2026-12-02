package com.example.movietest.data.repository

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.movietest.domain.repository.SessionRepository

class SessionRepositoryImpl(
    private val context: Context
) : SessionRepository {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "session_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    override suspend fun getGuestSessionToken(): String? {
        return sharedPreferences.getString(KEY_GUEST_TOKEN, null)
    }

    override suspend fun saveGuestSessionToken(token: String) {
        sharedPreferences.edit().putString(KEY_GUEST_TOKEN, token).apply()
    }

    companion object {
        private const val KEY_GUEST_TOKEN = "guest_session_token"
    }
}
