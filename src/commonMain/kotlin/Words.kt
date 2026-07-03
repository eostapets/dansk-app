import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val WPOS_RU = mapOf(
    "verb" to "глагол", "noun" to "сущ.", "adj" to "прил.", "adv" to "нареч.",
    "conj" to "союз", "pron" to "мест.", "prep" to "предлог", "num" to "числит.",
)
private fun wposRu(pos: String) = WPOS_RU[pos] ?: pos
private fun wkey(c: WordCard) = c.da + "|" + c.pos

private val POS_FILTERS = listOf<Pair<String?, String>>(
    null to "Все", "noun" to "сущ.", "verb" to "глаг.", "adj" to "прил.", "adv" to "нареч.",
)

/** Vocabulary flashcards from the podcast/book corpus: filter by POS, tap to flip DA→RU/EN,
 *  next/prev/shuffle, mark "знаю" (drops from rotation). In-memory only for now (SRS later). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordsScreen(words: List<WordCard>, initiallyFlipped: Boolean = false, onBack: () -> Unit) {
    var posFilter by remember { mutableStateOf<String?>(null) }
    var idx by remember { mutableStateOf(0) }
    var flipped by remember { mutableStateOf(initiallyFlipped) }
    var seed by remember { mutableStateOf(0) }
    val known = remember { mutableStateListOf<String>() }

    val base = words.filter { (posFilter == null || it.pos == posFilter) && wkey(it) !in known }
    val deck = if (seed > 0) base.shuffled(kotlin.random.Random(seed.toLong())) else base
    if (idx > deck.lastIndex) idx = maxOf(0, deck.lastIndex)
    val card = deck.getOrNull(idx)

    Column(Modifier.fillMaxSize()) {
        // header
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) { Text("← Меню") }
            Spacer(Modifier.width(8.dp))
            Text("Слова из подкастов", color = colors.primary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(
                if (deck.isEmpty()) "0" else "${idx + 1} / ${deck.size}",
                color = muted, fontSize = 14.sp,
            )
        }
        // POS filter chips
        FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            POS_FILTERS.forEach { (p, label) ->
                val n = words.count { (p == null || it.pos == p) && wkey(it) !in known }
                val sel = posFilter == p
                OutlinedButton(onClick = { posFilter = p; idx = 0; flipped = false }) {
                    Text(
                        "$label ($n)",
                        color = if (sel) colors.primary else muted,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.sp,
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Divider(color = Color(0xFF2A3140))

        // flashcard
        Box(Modifier.weight(1f).fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            if (card == null) {
                Text("Все слова в этом фильтре отмечены как «знаю» 🎉", color = muted, fontSize = 16.sp)
            } else {
                Column(
                    Modifier.fillMaxWidth()
                        .background(colors.surface, RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0xFF2A3140), RoundedCornerShape(16.dp))
                        .clickable { flipped = !flipped }
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(card.da, color = ink, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                        if (card.gender.isNotBlank()) {
                            Spacer(Modifier.width(10.dp))
                            Box(
                                Modifier.background(Color(0xFF222A38), RoundedCornerShape(6.dp))
                                    .border(1.dp, colors.primary, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            ) { Text(card.gender, color = colors.primary, fontSize = 16.sp) }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(wposRu(card.pos) + if (card.eps > 0) " · ${card.eps} эп." else "",
                        color = muted, fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))

                    if (flipped) {
                        Text(card.ru, color = colors.primary, fontSize = 26.sp, fontWeight = FontWeight.Medium)
                        if (card.en.isNotBlank())
                            Text(card.en, color = muted, fontSize = 18.sp)
                        Spacer(Modifier.height(16.dp))
                    }
                    if (card.example.isNotBlank()) {
                        Divider(color = Color(0xFF2A3140), modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(12.dp))
                        Text("«${card.example}»", color = ink, fontSize = 15.sp)
                    }
                    if (!flipped) {
                        Spacer(Modifier.height(16.dp))
                        Text("нажми, чтобы увидеть перевод", color = muted, fontSize = 12.sp)
                    }
                }
            }
        }

        // controls
        Divider(color = Color(0xFF2A3140))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TextButton(onClick = { if (idx > 0) { idx--; flipped = false } }, enabled = idx > 0) { Text("←") }
            Button(onClick = { flipped = !flipped }, enabled = card != null) {
                Text(if (flipped) "Скрыть" else "Перевод")
            }
            TextButton(
                onClick = { if (idx < deck.lastIndex) { idx++; flipped = false } },
                enabled = idx < deck.lastIndex,
            ) { Text("→") }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { seed++; idx = 0; flipped = false }) { Text("🔀 Перемешать") }
            Button(onClick = { card?.let { known.add(wkey(it)); flipped = false } }, enabled = card != null) {
                Text("✓ Знаю")
            }
        }
    }
}
