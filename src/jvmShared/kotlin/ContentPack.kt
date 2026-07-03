import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Symmetric content pack for the proprietary exam items: PBKDF2(HMAC-SHA256) key + AES-256-GCM.
 *
 * Keeps copyrighted Prøve i Dansk content OUT of the public repo: the real items live only in the
 * encrypted `.pack`, distributed out-of-band, with the password shared with family only. The public
 * jar ships clean-room sample items and runs fine without any pack.
 *
 * Wire format:  MAGIC(8) | salt(16) | iv(12) | ciphertext+GCM-tag
 * Only the JVM standard library — no third-party crypto deps.
 */
object ContentPack {
    private val MAGIC = "DANSKPK1".toByteArray(Charsets.US_ASCII)
    private const val ITERATIONS = 210_000
    private const val KEY_BITS = 256
    private const val SALT_LEN = 16
    private const val IV_LEN = 12
    private const val TAG_BITS = 128

    private fun deriveKey(password: CharArray, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password, salt, ITERATIONS, KEY_BITS)
        try {
            val raw = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            return SecretKeySpec(raw, "AES")
        } finally {
            spec.clearPassword()
        }
    }

    fun encrypt(plaintext: String, password: CharArray): ByteArray {
        val rnd = SecureRandom()
        val salt = ByteArray(SALT_LEN).also { rnd.nextBytes(it) }
        val iv = ByteArray(IV_LEN).also { rnd.nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.ENCRYPT_MODE, deriveKey(password, salt), GCMParameterSpec(TAG_BITS, iv))
        }
        val ct = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        return MAGIC + salt + iv + ct
    }

    fun decrypt(packed: ByteArray, password: CharArray): String {
        require(packed.size > MAGIC.size + SALT_LEN + IV_LEN) { "pack too short" }
        require(packed.copyOfRange(0, MAGIC.size).contentEquals(MAGIC)) { "bad magic — not a dansk pack" }
        var off = MAGIC.size
        val salt = packed.copyOfRange(off, off + SALT_LEN); off += SALT_LEN
        val iv = packed.copyOfRange(off, off + IV_LEN); off += IV_LEN
        val ct = packed.copyOfRange(off, packed.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.DECRYPT_MODE, deriveKey(password, salt), GCMParameterSpec(TAG_BITS, iv))
        }
        return cipher.doFinal(ct).toString(Charsets.UTF_8)
    }
}
