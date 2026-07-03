import java.io.File

/**
 * Where the app keeps downloaded/external content. Desktop defaults to ~/.dansk-app; Android
 * sets `base = context.filesDir` in MainActivity before anything loads (no home dir there).
 * ItemLoader and BundleSync both read this, so the platform difference lives in one place.
 */
object ContentPaths {
    var base: File = File(System.getProperty("user.home") ?: ".", ".dansk-app")
    val contentDir: File get() = File(base, "content")

    /** Family decrypt key for .pack bundles: env DANSK_KEY (desktop) or a `key` file under base. */
    var key: CharArray? = null
    fun resolveKey(): CharArray? = key
        ?: System.getenv("DANSK_KEY")?.toCharArray()
        ?: File(base, "key").takeIf { it.exists() }?.readText()?.trim()?.toCharArray()
}
