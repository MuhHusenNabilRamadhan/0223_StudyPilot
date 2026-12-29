package com.example.studypilot.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.studyPilotDataStore: DataStore<Preferences>
        by preferencesDataStore(name = "studypilot_session")

data class BasicUserInfo(
    val name: String = "",
    val email: String = "",
    val studyProgram: String = ""
)

class SessionManager(private val context: Context) {

    private val appContext = context.applicationContext

    companion object {

        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "studypilot_auth_token_key"
        private const val AES_MODE = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128

        private val KEY_ENCRYPTED_TOKEN =
            stringPreferencesKey("encrypted_bearer_token")

        private val KEY_ONBOARDING_DONE =
            booleanPreferencesKey("onboarding_done")

        private val KEY_USER_NAME =
            stringPreferencesKey("cached_user_name")

        private val KEY_USER_EMAIL =
            stringPreferencesKey("cached_user_email")

        private val KEY_USER_STUDY_PROGRAM =
            stringPreferencesKey("cached_user_program")

        private val initMutex = Mutex()

        // Dibagikan antar instance agar cache token selalu sinkron.
        @Volatile
        private var cachedToken: String? = null

        @Volatile
        private var isInitialized: Boolean = false

        // Cache SecretKey supaya tidak memanggil AndroidKeyStore berulang kali.
        @Volatile
        private var cachedSecretKey: SecretKey? = null
    }

    private val _sessionExpiredEvents = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1
    )

    val sessionExpiredEvents: SharedFlow<Unit> =
        _sessionExpiredEvents.asSharedFlow()

    suspend fun initialize() {
        if (isInitialized) return
        initMutex.withLock {
            if (!isInitialized) {
                getToken()
            }
        }
    }

    fun isInitialized(): Boolean = isInitialized

    fun getCachedToken(): String? = cachedToken

    suspend fun saveSession(
        token: String,
        name: String,
        email: String,
        studyProgram: String
    ) {
        val encrypted = encrypt(token)

        // Satu transaksi disk write agar lebih cepat dan atomik.
        appContext.studyPilotDataStore.edit { prefs ->
            prefs[KEY_ENCRYPTED_TOKEN] = encrypted
            prefs[KEY_USER_NAME] = name
            prefs[KEY_USER_EMAIL] = email
            prefs[KEY_USER_STUDY_PROGRAM] = studyProgram
        }

        cachedToken = token
        isInitialized = true
    }

    suspend fun saveToken(token: String) {
        val encrypted = encrypt(token)

        appContext.studyPilotDataStore.edit { prefs ->
            prefs[KEY_ENCRYPTED_TOKEN] = encrypted
        }

        cachedToken = token
        isInitialized = true
    }

    suspend fun getToken(): String? {
        val prefs = appContext.studyPilotDataStore.data.first()
        val encrypted = prefs[KEY_ENCRYPTED_TOKEN]

        if (encrypted.isNullOrBlank()) {
            cachedToken = null
            isInitialized = true
            return null
        }

        val decrypted = decrypt(encrypted)

        if (decrypted == null) {
            appContext.studyPilotDataStore.edit {
                it.remove(KEY_ENCRYPTED_TOKEN)
            }
        }

        cachedToken = decrypted
        isInitialized = true

        return decrypted
    }

    fun hasTokenFlow(): Flow<Boolean> {
        return appContext.studyPilotDataStore.data.map { prefs ->
            !prefs[KEY_ENCRYPTED_TOKEN].isNullOrBlank()
        }
    }

    suspend fun saveBasicUserInfo(
        name: String,
        email: String,
        studyProgram: String
    ) {
        appContext.studyPilotDataStore.edit { prefs ->
            prefs[KEY_USER_NAME] = name
            prefs[KEY_USER_EMAIL] = email
            prefs[KEY_USER_STUDY_PROGRAM] = studyProgram
        }
    }

    suspend fun getBasicUserInfo(): BasicUserInfo {
        val prefs = appContext.studyPilotDataStore.data.first()
        return BasicUserInfo(
            name = prefs[KEY_USER_NAME].orEmpty(),
            email = prefs[KEY_USER_EMAIL].orEmpty(),
            studyProgram = prefs[KEY_USER_STUDY_PROGRAM].orEmpty()
        )
    }

    fun cachedUserNameFlow(): Flow<String?> =
        appContext.studyPilotDataStore.data.map {
            it[KEY_USER_NAME]
        }

    suspend fun setOnboardingDone(done: Boolean) {
        appContext.studyPilotDataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_DONE] = done
        }
    }

    suspend fun isOnboardingDone(): Boolean {
        return appContext.studyPilotDataStore.data.first()[
            KEY_ONBOARDING_DONE
        ] ?: false
    }

    suspend fun clearSession() {
        cachedToken = null
        isInitialized = true

        appContext.studyPilotDataStore.edit { prefs ->
            prefs.remove(KEY_ENCRYPTED_TOKEN)
            prefs.remove(KEY_USER_NAME)
            prefs.remove(KEY_USER_EMAIL)
            prefs.remove(KEY_USER_STUDY_PROGRAM)
        }
    }

    // Mencegah 401 lama menghapus sesi baru yang baru saja login.
    suspend fun clearSessionIfTokenUnchanged() {
        if (cachedToken != null) return
        clearSession()
    }

    fun clearCachedTokenSync() {
        cachedToken = null
        isInitialized = true
    }

    fun notifySessionExpired() {
        cachedToken = null
        isInitialized = true
        _sessionExpiredEvents.tryEmit(Unit)
    }

    @Synchronized
    private fun getOrCreateSecretKey(): SecretKey {
        cachedSecretKey?.let { return it }

        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply {
            load(null)
        }

        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) {
            cachedSecretKey = existing
            return existing
        }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            KEYSTORE_PROVIDER
        )

        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE
            )
            .setKeySize(256)
            .build()

        keyGenerator.init(spec)

        return keyGenerator.generateKey().also {
            cachedSecretKey = it
        }
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(AES_MODE)

        cipher.init(
            Cipher.ENCRYPT_MODE,
            getOrCreateSecretKey()
        )

        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(
            plainText.toByteArray(StandardCharsets.UTF_8)
        )

        val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
        val cipherB64 = Base64.encodeToString(cipherBytes, Base64.NO_WRAP)

        return "$ivB64:$cipherB64"
    }

    private fun decrypt(payload: String): String? {
        return try {
            val parts = payload.split(":")
            if (parts.size != 2) return null

            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val cipherBytes = Base64.decode(parts[1], Base64.NO_WRAP)

            val cipher = Cipher.getInstance(AES_MODE)
            cipher.init(
                Cipher.DECRYPT_MODE,
                getOrCreateSecretKey(),
                GCMParameterSpec(GCM_TAG_BITS, iv)
            )

            String(
                cipher.doFinal(cipherBytes),
                StandardCharsets.UTF_8
            )
        } catch (_: Exception) {
            null
        }
    }
}