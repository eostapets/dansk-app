import androidx.compose.foundation.LocalScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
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
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

internal val colors = darkColorScheme(
    primary = Color(0xFF7FB2FF),
    background = Color(0xFF12151C),
    surface = Color(0xFF1A1F2A),
)
internal val ok = Color(0xFF4CAF7D)
internal val bad = Color(0xFFE0625E)
internal val muted = Color(0xFF9AA4B2)
internal val ink = Color(0xFFE6E9EF)

private val POS_RU = mapOf(
    "verb" to "глагол", "noun" to "сущ.", "adj" to "прил.", "adv" to "нареч.",
    "conj" to "союз", "pron" to "мест.", "prep" to "предлог", "num" to "числит.",
)

private fun posRu(pos: String) = POS_RU[pos] ?: pos
private val blankRegex = Regex("""\{(\d+)\}""")

fun main() {
    val items = ItemLoader.load()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Dansk · Opgave 1",
            state = rememberWindowState(width = 960.dp, height = 680.dp),
        ) {
            MaterialTheme(colorScheme = colors) {
                Surface(Modifier.fillMaxSize(), color = colors.background) {
                    AppRoot(items)
                }
            }
        }
    }
}

@Composable
fun AppRoot(items: List<Item>) {
    var track by remember { mutableStateOf<String?>(null) }
    var module by remember { mutableStateOf<String?>(null) }
    val t = track
    when {
        t == null -> TrackSelector(items) { track = it; module = null }
        module == null -> ModuleSelector(t, items.filter { it.track == t }, onBack = { track = null }) { module = it }
        else -> ModuleRunner(module!!, items.filter { it.track == t && it.module == module }, onBack = { module = null })
    }
}

private data class TrackInfo(val code: String, val desc: String)

private val TRACKS = listOf(
    TrackInfo("DU1", "Лёгкое чтение/письмо — базовый словарь"),
    TrackInfo("DU2", "Бытовые тексты, ловушки функциональных слов"),
    TrackInfo("DU3", "Сложные тексты, аргументация — цель PD3"),
)

@Composable
private fun TrackSelector(items: List<Item>, onPick: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(32.dp)) {
        Text("Датский · тренажёр", color = colors.primary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Выбери программу (Danskuddannelse):", color = muted, fontSize = 15.sp)
        Spacer(Modifier.height(24.dp))
        TRACKS.forEach { tr ->
            val count = items.count { it.track == tr.code }
            Button(
                onClick = { onPick(tr.code) },
                enabled = count > 0,
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(tr.code, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    Text(tr.desc, fontSize = 12.sp, color = Color(0xFF20304A))
                }
                Text(
                    if (count > 0) "$count заданий" else "контент позже",
                    fontSize = 13.sp, color = Color(0xFF20304A),
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "Контент подвязывается по уровню → части (чтение/письмо/устн.) → типу задания.",
            color = muted, fontSize = 12.sp,
        )
    }
}

@Composable
private fun ModuleSelector(track: String, items: List<Item>, onBack: () -> Unit, onPick: (String) -> Unit) {
    val modules = items.groupBy { it.module }.toSortedMap()
    Column(Modifier.fillMaxSize().padding(32.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Программы") }
            Spacer(Modifier.width(8.dp))
            Text("$track · тренажёр", color = colors.primary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Text("Выбери модуль / часть:", color = muted, fontSize = 15.sp)
        Spacer(Modifier.height(24.dp))
        if (modules.isEmpty()) {
            Text("Нет загруженных заданий.", color = bad, fontSize = 16.sp)
        }
        modules.forEach { (mod, list) ->
            Button(
                onClick = { onPick(mod) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            ) {
                Text("Модуль $mod", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.weight(1f))
                Text("${list.size} заданий", fontSize = 14.sp, color = Color(0xFF20304A))
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "Подсказка: дочери — 2.2 (бытовая лексика), жене — 2.4 (ловушки og/men, ikke/meget).",
            color = muted, fontSize = 12.sp,
        )
    }
}

@Composable
private fun ModuleRunner(module: String, items: List<Item>, onBack: () -> Unit) {
    var idx by remember(module) { mutableStateOf(0) }
    val item = items.getOrNull(idx) ?: return
    Column(Modifier.fillMaxSize()) {
        // top navigation bar (fixed)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) { Text("← Модули") }
            Spacer(Modifier.width(8.dp))
            Text(
                "Модуль $module · вариант ${item.variant} · ${idx + 1}/${items.size}",
                color = muted, fontSize = 14.sp,
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { if (idx > 0) idx-- }, enabled = idx > 0) { Text("←") }
            TextButton(onClick = { if (idx < items.size - 1) idx++ }, enabled = idx < items.size - 1) { Text("→") }
        }
        Divider(color = Color(0xFF2A3140))
        Box(Modifier.weight(1f)) {
            when (item.type) {
                "cloze" -> ClozeScreen(item)
                "match" -> MatchScreen(item)
                "strike" -> StrikeScreen(item)
                "dialogue" -> DialogueScreen(item)
                else -> UnsupportedTask(item)
            }
        }
    }
}

@Composable
private fun UnsupportedTask(item: Item) {
    Column(Modifier.fillMaxSize().padding(28.dp)) {
        if (item.title.isNotBlank())
            Text(item.title, color = colors.primary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(
            "Тип задания «${item.type}» — часть «${item.part}», opgave ${item.opgave}.",
            color = ink, fontSize = 15.sp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Контент уже подвязан к уровню — рендерер для этого типа добавим следующим.",
            color = muted, fontSize = 13.sp,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClozeScreen(item: Item) {
    val n = item.blanks.size
    val filled = remember(item.id) { mutableStateListOf<String?>().apply { repeat(n) { add(null) } } }
    var active by remember(item.id) { mutableStateOf<Int?>(null) }
    var checked by remember(item.id) { mutableStateOf(false) }
    var showPos by remember(item.id) { mutableStateOf(false) }
    val scroll = rememberScrollState()

    fun place(word: String) {
        if (checked) return
        val target = active ?: filled.indexOfFirst { it == null }
        if (target in 0 until n) {
            val prev = filled.indexOf(word)
            if (prev >= 0) filled[prev] = null
            filled[target] = word
            active = null
        }
    }

    fun onBlank(b: Int) {
        if (checked) return
        if (filled[b - 1] != null) filled[b - 1] = null
        active = b - 1
    }

    val score = (1..n).count { filled[it - 1] != null && filled[it - 1] == item.answerOf(it) }
    val used = filled.filterNotNull().toSet()

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Column(
                Modifier.fillMaxSize().verticalScroll(scroll)
                    .padding(start = 28.dp, top = 22.dp, end = 44.dp, bottom = 16.dp),
            ) {
                if (item.title.isNotBlank()) {
                    Text(item.title, color = colors.primary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                }
                Text(
                    "Вставь пропущенные слова. Каждое слово — один раз. Часть слов лишняя.",
                    color = muted, fontSize = 13.sp,
                )
                Spacer(Modifier.height(16.dp))

                item.text.split("\n").filter { it.isNotBlank() }.forEach { para ->
                    FlowRow(
                        Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        para.trim().split(" ").forEach { tok ->
                            val m = blankRegex.find(tok)
                            if (m == null) {
                                Text(tok, color = ink, fontSize = 17.sp)
                            } else {
                                val b = m.groupValues[1].toInt()
                                val post = tok.substring(m.range.last + 1)
                                val word = filled.getOrNull(b - 1)
                                BlankChip(
                                    label = word ?: "($b)",
                                    posHint = if (showPos && word == null && !checked) posRu(item.posOf(b)) else null,
                                    isActive = active == b - 1,
                                    correct = checked && word == item.answerOf(b),
                                    wrong = checked && word != item.answerOf(b),
                                ) { onBlank(b) }
                                if (post.isNotEmpty()) Text(post, color = ink, fontSize = 17.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Divider(color = Color(0xFF2A3140))
                Spacer(Modifier.height(12.dp))
                Text("Банк слов", color = muted, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item.bank.forEach { w ->
                        val isUsed = w in used
                        OutlinedButton(onClick = { place(w) }, enabled = !checked && !isUsed) {
                            Text(w, fontSize = 16.sp, color = if (isUsed) muted else ink)
                        }
                    }
                }

                if (checked) {
                    Spacer(Modifier.height(16.dp))
                    if (item.note.isNotBlank()) {
                        Box(
                            Modifier.fillMaxWidth()
                                .background(Color(0xFF1C2630), RoundedCornerShape(8.dp))
                                .border(1.dp, colors.primary, RoundedCornerShape(8.dp))
                                .padding(12.dp),
                        ) { Text("💡 " + item.note, color = ink, fontSize = 13.sp) }
                        Spacer(Modifier.height(12.dp))
                    }
                    Text(
                        "Стратегия: уверенные части речи собери, на спорных не зависай — двигайся дальше.",
                        color = muted, fontSize = 13.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    (1..n).filter { filled[it - 1] != item.answerOf(it) }.forEach { b ->
                        Text(
                            "($b)  ${item.answerOf(b)} (${posRu(item.posOf(b))})" +
                                (filled[b - 1]?.let { "   — твой ответ: $it" } ?: "   — пусто"),
                            color = bad, fontSize = 14.sp, modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
            Box(
                Modifier.align(Alignment.CenterEnd).fillMaxHeight()
                    .width(14.dp).background(Color(0x26FFFFFF)),
            ) {
                VerticalScrollbar(
                    adapter = androidx.compose.foundation.rememberScrollbarAdapter(scroll),
                    modifier = Modifier.fillMaxHeight(),
                    style = LocalScrollbarStyle.current.copy(
                        thickness = 12.dp,
                        unhoverColor = Color(0xAAFFFFFF),
                        hoverColor = Color(0xE6FFFFFF),
                    ),
                )
            }
        }

        Divider(color = Color(0xFF2A3140))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(onClick = { checked = true; active = null }, enabled = !checked) { Text("Проверить") }
            Spacer(Modifier.width(12.dp))
            TextButton(onClick = {
                for (i in 0 until n) filled[i] = null
                checked = false; active = null
            }) { Text("Сброс") }
            Spacer(Modifier.width(12.dp))
            TextButton(onClick = { showPos = !showPos }) {
                Text(if (showPos) "Скрыть части речи" else "Подсказка: части речи")
            }
            Spacer(Modifier.weight(1f))
            if (checked) {
                Text(
                    "Результат: $score / $n",
                    color = if (score * 3 >= n * 2) ok else bad,
                    fontSize = 18.sp, fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun BlankChip(
    label: String,
    posHint: String?,
    isActive: Boolean,
    correct: Boolean,
    wrong: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = when {
        correct -> ok
        wrong -> bad
        isActive -> colors.primary
        else -> Color(0xFF3A4456)
    }
    Box(
        Modifier
            .border(1.5.dp, borderColor, RoundedCornerShape(8.dp))
            .background(Color(0xFF222A38), RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                label,
                color = if (label.startsWith("(")) muted else ink,
                fontSize = 17.sp,
                fontWeight = if (label.startsWith("(")) FontWeight.Normal else FontWeight.Medium,
            )
            if (posHint != null) Text(posHint, color = colors.primary, fontSize = 11.sp)
        }
    }
}
