import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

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
    val minAppVersion: String = "",         // gate: item needs an app >= this (empty = any). A bundle
                                            // for a newer app downloads but its newer items stay hidden
                                            // until the app updates (see Version.kt / ItemLoader).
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

/** A vocabulary card mined from the podcast/book corpus (Reader/SRS source). External content
 *  only (derived from copyrighted transcripts) — loaded from ContentPaths like the .pack items. */
@Serializable
data class WordCard(
    val da: String,                 // lemma (headword)
    val pos: String = "",           // noun | verb | adj | adv | ...
    val gender: String = "",        // en | et  (nouns only)
    val ru: String = "",
    val en: String = "",
    val example: String = "",       // a sentence the word appeared in
    val source: String = "",        // "podcast" | book slug
    val freq: Int = 0,              // corpus frequency
    val eps: Int = 0,               // #episodes it appears in
)

val appJson = Json { ignoreUnknownKeys = true }

fun decodeItems(text: String): List<Item> = appJson.decodeFromString(text)
fun encodeItems(items: List<Item>): String = appJson.encodeToString(items)
fun decodeWords(text: String): List<WordCard> = appJson.decodeFromString(text)
