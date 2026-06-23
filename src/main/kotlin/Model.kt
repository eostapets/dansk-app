import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class Item(
    val id: String,
    val track: String = "DU2",              // DU1 | DU2 | DU3  (Danskuddannelse program)
    val module: String = "",                // e.g. "4" (modultest) or "Prøve"
    val part: String = "reading",           // reading | writing | listening | speaking
    val type: String = "cloze",             // renderer discriminator: cloze | mcq | match | order | writing | ...
    val opgave: Int = 1,
    val title: String = "",
    val text: String = "",                  // cloze: {1}..{N} mark the blanks
    val blanks: List<Blank> = emptyList(),
    val bank: List<String> = emptyList(),   // selectable words, printed order
    val distractors: List<Distractor> = emptyList(),
    val options: List<Card> = emptyList(),    // match: pool of announcements, keyed A/B/C…
    val prompts: List<Prompt> = emptyList(),  // match: situations, each answer = an option key
    val rows: List<StrikeRow> = emptyList(),  // strike: rows of words; strike the odd one
    val steps: List<String> = emptyList(),    // dialogue: phrases in CORRECT order
    val note: String = "",                  // optional post-check lesson (e.g. the single-use cascade rule)
) {
    val variant: String get() = id.substringAfterLast('-', id)
    fun answerOf(n: Int): String? = blanks.firstOrNull { it.n == n }?.answer
    fun posOf(n: Int): String = blanks.firstOrNull { it.n == n }?.pos ?: ""
}

@Serializable
data class Blank(val n: Int, val answer: String, val pos: String = "")

@Serializable
data class Distractor(
    val word: String,
    val pos: String = "",
    val confuses: Int? = null,
    val trap: String = "",
)

@Serializable
data class Card(val key: String = "", val text: String)

@Serializable
data class Prompt(val n: Int, val text: String, val answer: String)

@Serializable
data class StrikeRow(val words: List<String>, val strike: String)

val appJson = Json { ignoreUnknownKeys = true }

fun decodeItems(text: String): List<Item> = appJson.decodeFromString(text)
fun encodeItems(items: List<Item>): String = appJson.encodeToString(items)

object ItemLoader {
    // bundled = clean-room SAMPLE items shipped in the public jar (one file per module).
    private val bundled = listOf(
        "items_1_4", "items_2_2", "items_2_3", "items_2_4", "items_2_5",
        "items_2_strike", "items_2_match", "items_2_dialogue",
    )

    /** Real exam content (copyrighted → never in the repo) supersedes the samples when an
     *  external content source is present; otherwise the app runs on the bundled samples. */
    fun load(): List<Item> =
        (loadExternal() ?: loadBundled()).sortedWith(compareBy({ it.module }, { it.id }))

    private fun loadBundled(): List<Item> = bundled.flatMap { name ->
        val stream = javaClass.getResourceAsStream("/$name.json") ?: return@flatMap emptyList()
        stream.use { decodeItems(it.readBytes().decodeToString()) }
    }

    /**
     * External content, loaded at runtime from OUTSIDE the jar:
     *  - `DANSK_CONTENT` env, or default `~/.dansk-app/content[.pack]`.
     *  - a DIRECTORY of `*.json`  → loaded as-is (local dev convenience), or
     *  - a `.pack` file (AES-256-GCM) → decrypted with `DANSK_KEY` env or `~/.dansk-app/key`.
     * Returns null (→ samples) when absent or on any failure.
     */
    private fun loadExternal(): List<Item>? {
        val home = System.getProperty("user.home")
        val candidates = buildList {
            System.getenv("DANSK_CONTENT")?.let { add(File(it)) }
            add(File(home, ".dansk-app/content"))
            add(File(home, ".dansk-app/content.pack"))
        }
        val src = candidates.firstOrNull { it.exists() } ?: return null
        return runCatching {
            val texts: List<String> = when {
                src.isDirectory ->
                    src.listFiles { f -> f.extension == "json" }?.sortedBy { it.name }?.map { it.readText() }
                        ?: emptyList()
                src.name.endsWith(".pack") -> {
                    val pw = System.getenv("DANSK_KEY")
                        ?: File(home, ".dansk-app/key").takeIf { it.exists() }?.readText()?.trim()
                        ?: return null
                    listOf(ContentPack.decrypt(src.readBytes(), pw.toCharArray()))
                }
                else -> listOf(src.readText())
            }
            texts.flatMap { decodeItems(it) }.ifEmpty { null }
        }.getOrElse {
            System.err.println("[dansk] external content load failed: ${it.message} — using bundled samples")
            null
        }
    }
}
