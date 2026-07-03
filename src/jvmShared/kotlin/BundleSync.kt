import kotlinx.serialization.Serializable
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Base64

/**
 * Pull content bundles from a remote HTTPS folder into ~/.dansk-app, where ItemLoader already
 * picks them up. The whole point of the project: new bundles land automatically and grow the
 * learning set with NO app rebuild; version-gating (Version.kt) hides items that need a newer app.
 *
 * Remote layout (served by plain nginx — see examples/bundle-host/):
 *     <base>/bundles/index.json          catalog (this schema)
 *     <base>/bundles/<file>.pack         encrypted content packs (AES-GCM, family password)
 *     <base>/bundles/<file>.json         OR plaintext bundles (for fish/dev)
 *
 * Auth: none for the local test; HTTP Basic for the internet host (set user/pass). No extra deps —
 * just java.net + a SHA-256 integrity check + atomic replace.
 */
@Serializable
data class BundleEntry(
    val name: String,
    val file: String,                 // filename under <base>/bundles/
    val sha256: String = "",          // hex; verified if present
    val size: Long = 0,
    val minAppVersion: String = "",   // informational here; per-item gating is the real gate
    val items: Int = 0,
    val description: String = "",
)

@Serializable
data class BundleIndex(
    val schema: Int = 1,
    val generated: String = "",
    val bundles: List<BundleEntry> = emptyList(),
)

data class SyncResult(val downloaded: List<String>, val upToDate: List<String>, val failed: List<String>) {
    override fun toString() =
        "synced: ${downloaded.size} new ${downloaded}, ${upToDate.size} up-to-date, ${failed.size} failed ${failed}"
}

object BundleSync {
    private val home get() = File(System.getProperty("user.home"), ".dansk-app")

    /** Where a downloaded bundle file lands so ItemLoader finds it:
     *  *.pack -> ~/.dansk-app/ ; *.json -> ~/.dansk-app/content/ */
    private fun targetFor(file: String): File =
        if (file.endsWith(".pack")) File(home, file) else File(File(home, "content"), file)

    fun sync(baseUrl: String, user: String? = null, pass: String? = null): SyncResult {
        val base = baseUrl.trimEnd('/')
        val auth = if (user != null && pass != null)
            "Basic " + Base64.getEncoder().encodeToString("$user:$pass".toByteArray()) else null

        val indexBytes = httpGet("$base/bundles/index.json", auth)
        val index = appJson.decodeFromString<BundleIndex>(indexBytes.decodeToString())
        println("[sync] index: ${index.bundles.size} bundle(s) from $base")

        val downloaded = ArrayList<String>(); val upToDate = ArrayList<String>(); val failed = ArrayList<String>()
        for (b in index.bundles) {
            val dst = targetFor(b.file)
            if (dst.exists() && (b.sha256.isBlank() || sha256(dst.readBytes()) == b.sha256.lowercase())) {
                upToDate += b.name; continue
            }
            runCatching {
                val bytes = httpGet("$base/bundles/${b.file}", auth)
                if (b.sha256.isNotBlank()) {
                    val got = sha256(bytes)
                    require(got == b.sha256.lowercase()) { "sha256 mismatch for ${b.file}: $got != ${b.sha256}" }
                }
                dst.parentFile?.mkdirs()
                val tmp = File(dst.parentFile, dst.name + ".part")
                tmp.writeBytes(bytes); tmp.renameTo(dst)        // atomic-ish publish
                println("[sync] + ${b.name} (${b.file}, ${bytes.size} B)${if (b.minAppVersion.isNotBlank()) " minApp=${b.minAppVersion}" else ""}")
                downloaded += b.name
            }.onFailure { System.err.println("[sync] FAILED ${b.name}: ${it.message}"); failed += b.name }
        }
        return SyncResult(downloaded, upToDate, failed)
    }

    private fun httpGet(url: String, auth: String?): ByteArray {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 10_000; c.readTimeout = 30_000
        auth?.let { c.setRequestProperty("Authorization", it) }
        try {
            val code = c.responseCode
            require(code == 200) { "HTTP $code for $url" }
            return c.inputStream.use { it.readBytes() }
        } finally { c.disconnect() }
    }

    private fun sha256(b: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) }
}
