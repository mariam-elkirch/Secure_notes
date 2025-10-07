package com.example.securenotes.security.encryption

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import timber.log.Timber

class EncryptionManager(private val context: Context) {
    
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()
    
    private val encryptedSharedPrefs = EncryptedSharedPreferences.create(
        context,
        "secure_notes_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    
    fun encryptAndStore(key: String, value: String) {
        try {
            encryptedSharedPrefs.edit()
                .putString(key, value)
                .apply()
            Timber.d("Successfully encrypted and stored data for key: $key")
        } catch (e: Exception) {
            Timber.e(e, "Failed to encrypt and store data for key: $key")
            throw e
        }
    }
    
    fun decryptAndRetrieve(key: String): String? {
        return try {
            val decryptedValue = encryptedSharedPrefs.getString(key, null)
            Timber.d("Successfully decrypted data for key: $key")
            decryptedValue
        } catch (e: Exception) {
            Timber.e(e, "Failed to decrypt data for key: $key")
            null
        }
    }
    
    fun removeEncryptedData(key: String) {
        try {
            encryptedSharedPrefs.edit()
                .remove(key)
                .apply()
            Timber.d("Successfully removed encrypted data for key: $key")
        } catch (e: Exception) {
            Timber.e(e, "Failed to remove encrypted data for key: $key")
            throw e
        }
    }
    
    fun clearAllEncryptedData() {
        try {
            encryptedSharedPrefs.edit()
                .clear()
                .apply()
            Timber.d("Successfully cleared all encrypted data")
        } catch (e: Exception) {
            Timber.e(e, "Failed to clear all encrypted data")
            throw e
        }
    }
}
