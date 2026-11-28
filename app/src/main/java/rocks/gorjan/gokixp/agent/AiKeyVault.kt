package rocks.gorjan.gokixp.agent

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Keeps the AI API keys encrypted on this phone.
 *
 * The keys live in their own preferences file ([PREFS_NAME]), which the backup rules leave out,
 * so they never reach a backup, a cloud copy or a device transfer. Each value is AES-GCM
 * encrypted with a key held in the Android Keystore, so copying the file elsewhere does not
 * reveal them. Uninstalling the app or clearing its data removes the Keystore key too, and the
 * keys have to be typed in again - that is intended.
 */
object AiKeyVault {

    private const val TAG = "AiKeyVault"

    /** Preferences file name. Must match the exclusions in backup_rules.xml and data_extraction_rules.xml. */
    const val PREFS_NAME = "agent_ai_keys"

    private const val KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "gokixp_ai_keys"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128
    private const val SEPARATOR = ":"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    /** The decrypted value for [name], or an empty string if it is missing or unreadable. */
    fun get(context: Context, name: String): String {
        val stored = prefs(context).getString(name, null) ?: return ""
        return try {
            val parts = stored.split(SEPARATOR, limit = 2)
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val cipherText = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(cipherText), Charsets.UTF_8)
        } catch (e: Exception) {
            Log.w(TAG, "Could not read $name; it may need to be typed again", e)
            ""
        }
    }

    /**
     * Stores [value] under [name], encrypted. An empty value removes the entry.
     * Returns false, and writes nothing, if the Keystore could not encrypt the value.
     */
    fun put(context: Context, name: String, value: String): Boolean {
        if (value.isEmpty()) {
            return prefs(context).edit().remove(name).commit()
        }
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey())
            val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
            val cipherText = Base64.encodeToString(
                cipher.doFinal(value.toByteArray(Charsets.UTF_8)),
                Base64.NO_WRAP
            )
            prefs(context).edit().putString(name, iv + SEPARATOR + cipherText).commit()
        } catch (e: Exception) {
            Log.w(TAG, "Could not encrypt $name; the key was not saved", e)
            false
        }
    }
}
