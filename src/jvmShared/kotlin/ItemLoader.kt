import java.io.File

/**
 * Loads content: bundled clean-room SAMPLE items (classpath resources, in the app) merged with
 * external bundles synced into ContentPaths.base (~/.dansk-app on desktop, filesDir on Android).
 * External wins on id collision; everything is then version-gated (see Version.kt).
 */
object ItemLoader {
    private val bundled = listOf(
        "items_1_4", "items_2_2", "items_2_3", "items_2_4", "items_2_5",
        "items_2_strike", "items_2_match", "items_2_dialogue",
    )

    fun load(): List<Item> = loadGated().available

    /** Full merged set split by app-version gate. `available` = renderable now; `locked` = items
     *  from a bundle that targets a newer app (kept, surfaced as "unlocks on update"). */
    fun loadGated(): GatedContent {
        val byId = LinkedHashMap<String, Item>()
        loadBundled().forEach { byId[it.id] = it }
        loadExternal().forEach { byId[it.id] = it }
        val merged = byId.values.sortedWith(compareBy({ it.module }, { it.id }))
        return gateByAppVersion(merged)
    }

    private fun loadBundled(): List<Item> = bundled.flatMap { name ->
        val stream = javaClass.getResourceAsStream("/$name.json") ?: return@flatMap emptyList()
        stream.use { decodeItems(it.readBytes().decodeToString()) }
    }

    /**
     * External content under ContentPaths.base, MERGED:
     *  - optional DANSK_CONTENT env (a dir of json, or a single pack),
     *  - the content subdir   (plaintext json bundles synced by BundleSync),
     *  - any pack files in base (encrypted; AES-256-GCM, family key).
     * Missing or undecryptable sources are skipped; the rest still load.
     * (NB: avoid the slash-star sequence in this comment — Kotlin nests block comments.)
     */
    private fun loadExternal(): List<Item> {
        val dir = ContentPaths.base
        val sources = buildList {
            System.getenv("DANSK_CONTENT")?.let { add(File(it)) }
            add(ContentPaths.contentDir)
            dir.listFiles { f -> f.extension == "pack" }?.sortedBy { it.name }?.let { addAll(it) }
        }
        val key = ContentPaths.resolveKey()
        val out = ArrayList<Item>()
        val seen = HashSet<String>()
        for (src in sources) {
            if (!src.exists() || !seen.add(src.canonicalPath)) continue
            runCatching {
                when {
                    src.isDirectory ->
                        src.listFiles { f -> f.extension == "json" }?.sortedBy { it.name }
                            ?.forEach { out += decodeItems(it.readText()) }
                    src.name.endsWith(".pack") ->
                        key?.let { out += decodeItems(ContentPack.decrypt(src.readBytes(), it)) }
                    else -> out += decodeItems(src.readText())
                }
            }.onFailure { System.err.println("[dansk] skip ${src.name}: ${it.message}") }
        }
        return out
    }
}
