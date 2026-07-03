import java.io.File

/**
 * Loads vocabulary cards (podcast/book corpus) from EXTERNAL content only — the deck derives from
 * copyrighted transcripts, so it is never bundled in the app; it ships via ContentPaths like packs.
 * Sources (merged, deduped by da+pos): $DANSK_CONTENT dir, then ContentPaths.contentDir; any file
 * named words*.json. Missing/broken files are skipped. Sorted by frequency (most useful first).
 */
object WordLoader {
    fun load(): List<WordCard> {
        val out = ArrayList<WordCard>()
        val seen = HashSet<String>()
        val roots = buildList {
            System.getenv("DANSK_CONTENT")?.let { add(File(it)) }
            add(ContentPaths.contentDir)
        }
        for (root in roots) {
            if (!root.exists()) continue
            val files = when {
                root.isDirectory -> root.listFiles { f ->
                    f.name.startsWith("words") && f.extension == "json"
                }?.sortedBy { it.name } ?: emptyList()
                else -> listOf(root)
            }
            for (f in files) {
                if (!seen.add(f.canonicalPath)) continue
                runCatching { out += decodeWords(f.readText()) }
                    .onFailure { System.err.println("[dansk] skip ${f.name}: ${it.message}") }
            }
        }
        val byKey = LinkedHashMap<String, WordCard>()
        out.forEach { byKey.putIfAbsent(it.da + "|" + it.pos, it) }
        return byKey.values.sortedWith(compareByDescending<WordCard> { it.freq }.thenBy { it.da })
    }
}
