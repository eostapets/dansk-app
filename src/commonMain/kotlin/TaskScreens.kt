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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shared bottom bar: Проверить / Сброс / score. */
@Composable
private fun TaskFooter(checked: Boolean, score: Int, total: Int, onCheck: () -> Unit, onReset: () -> Unit) {
    Divider(color = Color(0xFF2A3140))
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(onClick = onCheck, enabled = !checked) { Text("Проверить") }
        Spacer(Modifier.width(12.dp))
        TextButton(onClick = onReset) { Text("Сброс") }
        Spacer(Modifier.weight(1f))
        if (checked) Text(
            "Результат: $score / $total",
            color = if (score * 3 >= total * 2) ok else bad,
            fontSize = 18.sp, fontWeight = FontWeight.Bold,
        )
    }
}

private fun chipBorder(active: Boolean, correct: Boolean, wrong: Boolean): Color = when {
    correct -> ok
    wrong -> bad
    active -> colors.primary
    else -> Color(0xFF3A4456)
}

@Composable
private fun TaskHeader(title: String, hint: String) {
    if (title.isNotBlank()) {
        Text(title, color = colors.primary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
    }
    Text(hint, color = muted, fontSize = 13.sp)
    Spacer(Modifier.height(16.dp))
}

// ---------------------------------------------------------------- strike: "вычеркнуть лишнее"
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StrikeScreen(item: Item) {
    val struck = remember(item.id) { mutableStateMapOf<Pair<Int, String>, Boolean>() }
    var checked by remember(item.id) { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val score = item.rows.withIndex().count { (ri, row) ->
        row.words.all { w -> (struck[ri to w] == true) == (w == row.strike) }
    }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)
                .padding(start = 28.dp, top = 22.dp, end = 28.dp, bottom = 16.dp),
        ) {
            TaskHeader(item.title, "Вычеркни в каждой строке слово, которое не подходит к остальным.")
            item.rows.forEachIndexed { ri, row ->
                FlowRow(
                    Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.words.forEach { w ->
                        val isStruck = struck[ri to w] == true
                        val correct = checked && w == row.strike && isStruck
                        val wrong = checked && isStruck && w != row.strike
                        val missed = checked && w == row.strike && !isStruck
                        Box(
                            Modifier
                                .border(1.5.dp, chipBorder(isStruck, correct, wrong || missed), RoundedCornerShape(8.dp))
                                .background(Color(0xFF222A38), RoundedCornerShape(8.dp))
                                .clickable { if (!checked) struck[ri to w] = !isStruck }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                w,
                                color = if (isStruck || missed) muted else ink,
                                fontSize = 16.sp,
                                textDecoration = if (isStruck || missed) TextDecoration.LineThrough else TextDecoration.None,
                            )
                        }
                    }
                }
            }
        }
        TaskFooter(checked, score, item.rows.size, { checked = true }, { struck.clear(); checked = false })
    }
}

// ---------------------------------------------------------------- match: anons -> tekst
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatchScreen(item: Item) {
    val assign = remember(item.id) { mutableStateMapOf<Int, String>() }
    var checked by remember(item.id) { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val score = item.prompts.count { assign[it.n] == it.answer }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)
                .padding(start = 28.dp, top = 22.dp, end = 28.dp, bottom = 16.dp),
        ) {
            TaskHeader(item.title, "Подбери к каждому человеку подходящее объявление.")
            Text("Объявления", color = muted, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            item.options.forEach { o ->
                Text("${o.key}.  ${o.text}", color = ink, fontSize = 15.sp, modifier = Modifier.padding(vertical = 3.dp))
            }
            Spacer(Modifier.height(10.dp))
            Divider(color = Color(0xFF2A3140))
            Spacer(Modifier.height(12.dp))
            item.prompts.forEach { p ->
                Text("${p.n})  ${p.text}", color = ink, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                FlowRow(
                    Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item.options.forEach { o ->
                        val sel = assign[p.n] == o.key
                        val correct = checked && sel && o.key == p.answer
                        val wrong = checked && sel && o.key != p.answer
                        Box(
                            Modifier
                                .border(1.5.dp, chipBorder(sel, correct, wrong), RoundedCornerShape(8.dp))
                                .background(Color(0xFF222A38), RoundedCornerShape(8.dp))
                                .clickable { if (!checked) assign[p.n] = o.key }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Text(o.key, color = if (sel) ink else muted, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                if (checked && assign[p.n] != p.answer) {
                    Text("Правильно: ${p.answer}", color = bad, fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
                }
            }
        }
        TaskFooter(checked, score, item.prompts.size, { checked = true }, { assign.clear(); checked = false })
    }
}

// ---------------------------------------------------------------- dialogue: build from phrases (ordering)
@Composable
fun DialogueScreen(item: Item) {
    val n = item.steps.size
    val bank = remember(item.id) { item.steps.sorted() }            // deterministic scramble (alphabetical)
    val seq = remember(item.id) { mutableStateListOf<String>() }
    var checked by remember(item.id) { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val score = seq.withIndex().count { (i, s) -> i < n && item.steps[i] == s }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)
                .padding(start = 28.dp, top = 22.dp, end = 28.dp, bottom = 16.dp),
        ) {
            TaskHeader(item.title, "Собери диалог по порядку: нажимай фразы в правильной последовательности.")
            seq.forEachIndexed { i, s ->
                val correct = checked && item.steps.getOrNull(i) == s
                val wrong = checked && item.steps.getOrNull(i) != s
                Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}.", color = muted, fontSize = 14.sp, modifier = Modifier.width(26.dp))
                    Box(
                        Modifier.weight(1f)
                            .border(1.5.dp, chipBorder(false, correct, wrong), RoundedCornerShape(8.dp))
                            .background(Color(0xFF222A38), RoundedCornerShape(8.dp))
                            .clickable { if (!checked) seq.removeAt(i) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) { Text(s, color = ink, fontSize = 15.sp) }
                }
            }
            Spacer(Modifier.height(10.dp))
            Divider(color = Color(0xFF2A3140))
            Spacer(Modifier.height(12.dp))
            Text("Банк фраз", color = muted, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            bank.filter { it !in seq }.forEach { s ->
                Box(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        .border(1.dp, Color(0xFF3A4456), RoundedCornerShape(8.dp))
                        .background(Color(0xFF1A2230), RoundedCornerShape(8.dp))
                        .clickable { if (!checked && s !in seq) seq.add(s) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) { Text(s, color = ink, fontSize = 15.sp) }
            }
        }
        TaskFooter(checked, score, n, { checked = true }, { seq.clear(); checked = false })
    }
}
