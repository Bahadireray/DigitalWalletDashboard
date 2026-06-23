package com.example.digitalwalletdashboard.core.security

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.digitalwalletdashboard.R
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SecureAuthManager private constructor(context: Context) {

    companion object {
        @Volatile
        private var instance: SecureAuthManager? = null

        fun getInstance(context: Context): SecureAuthManager {
            return instance ?: synchronized(this) {
                instance ?: SecureAuthManager(context.applicationContext).also { instance = it }
            }
        }

        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "digital_wallet_biometric_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH_BITS = 128

        private const val FILE_NAME = "secure_auth_prefs"
        private const val PREF_CIPHER_TEXT = "credential_cipher_text"
        private const val PREF_IV = "credential_iv"

        private const val JSON_TOKEN = "token"
        private const val JSON_WALLET_PIN = "wallet_pin"
    }

    private val appContext = context.applicationContext

    private val securePrefs by lazy {
        val masterKey = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            appContext,
            FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun hasSavedCredentials(): Boolean {
        return securePrefs.contains(PREF_CIPHER_TEXT) &&
                securePrefs.contains(PREF_IV)
    }

    fun saveUserCredentials(
        activity: FragmentActivity,
        token: String,
        walletPin: String,
        completion: (SecureSaveResult) -> Unit
    ) {
        if (!canAuthenticateStrongBiometric()) {
            completion(SecureSaveResult.BiometricUnavailable)
            return
        }

        val cipher = try {
            initEncryptCipher()
        } catch (exception: KeyPermanentlyInvalidatedException) {
            clearStoredData()
            completion(SecureSaveResult.KeyInvalidated)
            return
        } catch (exception: Exception) {
            completion(SecureSaveResult.Error(securityOperationFailedMessage()))
            return
        }

        val prompt = createPrompt(
            activity = activity,
            onSucceeded = { result ->
                val authenticatedCipher = result.cryptoObject?.cipher

                if (authenticatedCipher == null) {
                    completion(
                        SecureSaveResult.Error(
                            appContext.getString(R.string.error_biometric_cipher_missing)
                        )
                    )
                    return@createPrompt
                }

                runCatching {
                    val payload = JSONObject()
                        .put(JSON_TOKEN, token)
                        .put(JSON_WALLET_PIN, walletPin)
                        .toString()

                    val encrypted = authenticatedCipher.doFinal(
                        payload.toByteArray(StandardCharsets.UTF_8)
                    )

                    securePrefs.edit()
                        .putString(PREF_CIPHER_TEXT, encrypted.toBase64())
                        .putString(PREF_IV, authenticatedCipher.iv.toBase64())
                        .apply()

                    completion(SecureSaveResult.Success)
                }.getOrElse {
                    completion(SecureSaveResult.Error(securityOperationFailedMessage()))
                }
            },
            onCancelled = {
                completion(SecureSaveResult.Cancelled)
            },
            onError = { message ->
                completion(SecureSaveResult.Error(message))
            }
        )

        prompt.authenticate(
            createPromptInfo(),
            BiometricPrompt.CryptoObject(cipher)
        )
    }

    fun authenticateWithBiometrics(
        activity: FragmentActivity,
        completion: (SecureAuthResult) -> Unit
    ) {
        if (!hasSavedCredentials()) {
            completion(SecureAuthResult.NoSavedCredentials)
            return
        }

        if (!canAuthenticateStrongBiometric()) {
            completion(SecureAuthResult.BiometricUnavailable)
            return
        }

        val cipher = try {
            val iv = securePrefs.getString(PREF_IV, null)?.fromBase64()

            if (iv == null) {
                completion(SecureAuthResult.NoSavedCredentials)
                return
            }

            initDecryptCipher(iv)
        } catch (exception: KeyPermanentlyInvalidatedException) {
            clearStoredData()
            completion(SecureAuthResult.KeyInvalidated)
            return
        } catch (exception: Exception) {
            completion(SecureAuthResult.Error(securityOperationFailedMessage()))
            return
        }

        val prompt = createPrompt(
            activity = activity,
            onSucceeded = { result ->
                val authenticatedCipher = result.cryptoObject?.cipher

                if (authenticatedCipher == null) {
                    completion(
                        SecureAuthResult.Error(
                            appContext.getString(R.string.error_biometric_cipher_missing)
                        )
                    )
                    return@createPrompt
                }

                runCatching {
                    val cipherText = securePrefs
                        .getString(PREF_CIPHER_TEXT, null)
                        ?.fromBase64()

                    if (cipherText == null) {
                        completion(SecureAuthResult.NoSavedCredentials)
                        return@createPrompt
                    }

                    val plainText = authenticatedCipher
                        .doFinal(cipherText)
                        .toString(StandardCharsets.UTF_8)

                    val json = JSONObject(plainText)

                    completion(
                        SecureAuthResult.Success(
                            SecureCredentials(
                                token = json.getString(JSON_TOKEN),
                                walletPin = json.getString(JSON_WALLET_PIN)
                            )
                        )
                    )
                }.getOrElse {
                    completion(SecureAuthResult.Error(securityOperationFailedMessage()))
                }
            },
            onCancelled = {
                completion(SecureAuthResult.Cancelled)
            },
            onError = { message ->
                completion(SecureAuthResult.Error(message))
            }
        )

        prompt.authenticate(
            createPromptInfo(),
            BiometricPrompt.CryptoObject(cipher)
        )
    }

    fun logout() {
        clearStoredData()
    }

    private fun clearStoredData() {
        securePrefs.edit()
            .remove(PREF_CIPHER_TEXT)
            .remove(PREF_IV)
            .apply()

        runCatching {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
            keyStore.load(null)

            if (keyStore.containsAlias(KEY_ALIAS)) {
                keyStore.deleteEntry(KEY_ALIAS)
            }
        }
    }

    private fun canAuthenticateStrongBiometric(): Boolean {
        val result = BiometricManager.from(appContext)
            .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)

        return result == BiometricManager.BIOMETRIC_SUCCESS
    }

    private fun createPromptInfo(): BiometricPrompt.PromptInfo {
        return BiometricPrompt.PromptInfo.Builder()
            .setTitle(appContext.getString(R.string.biometric_prompt_title))
            .setSubtitle(appContext.getString(R.string.biometric_prompt_subtitle))
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .setNegativeButtonText(
                appContext.getString(R.string.biometric_prompt_negative_button)
            )
            .setConfirmationRequired(true)
            .build()
    }

    private fun createPrompt(
        activity: FragmentActivity,
        onSucceeded: (BiometricPrompt.AuthenticationResult) -> Unit,
        onCancelled: () -> Unit,
        onError: (String) -> Unit
    ): BiometricPrompt {
        return BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult
                ) {
                    onSucceeded(result)
                }

                override fun onAuthenticationError(
                    errorCode: Int,
                    errString: CharSequence
                ) {
                    if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                        errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                        errorCode == BiometricPrompt.ERROR_CANCELED
                    ) {
                        onCancelled()
                    } else {
                        onError(errString.toString())
                    }
                }

                override fun onAuthenticationFailed() {
                    // The prompt remains visible. A failed attempt should not be
                    // treated as success, logout, or a terminal error.
                }
            }
        )
    }

    private fun initEncryptCipher(): Cipher {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        return cipher
    }

    private fun initDecryptCipher(iv: ByteArray): Cipher {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getOrCreateSecretKey(),
            GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        )
        return cipher
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)

        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { key ->
            return key
        }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )

        val builder = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setKeySize(256)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(true)
            .setInvalidatedByBiometricEnrollment(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setUserAuthenticationParameters(
                0,
                KeyProperties.AUTH_BIOMETRIC_STRONG
            )
        } else {
            @Suppress("DEPRECATION")
            builder.setUserAuthenticationValidityDurationSeconds(-1)
        }

        keyGenerator.init(builder.build())
        return keyGenerator.generateKey()
    }

    private fun securityOperationFailedMessage(): String {
        return appContext.getString(R.string.error_security_operation_failed)
    }

    private fun ByteArray.toBase64(): String {
        return Base64.encodeToString(this, Base64.NO_WRAP)
    }

    private fun String.fromBase64(): ByteArray {
        return Base64.decode(this, Base64.NO_WRAP)
    }
}