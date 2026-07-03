@file:OptIn(ExperimentalComposeUiApi::class)

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import org.jetbrains.skia.EncodedImageFormat
import java.io.File

/**
 * Headless screenshot harness — renders screens to PNGs under build/shots/ via Skia (ImageComposeScene),
 * NO window/display/Xvfb needed. Handy for a quick "does it look right?" review without launching.
 *
 *   ./screenshot.sh                 (builds the jar if needed, then runs this)
 *   java -Dskiko.renderApi=SOFTWARE -cp build/compose/jars/Dansk-linux-x64-0.2.0.jar ScreenshotKt
 *
 * Add a screen: call shot("name") { YourScreen(...) }. Private composables need `internal`.
 */
private fun shot(name: String, w: Int = 960, h: Int = 680, themed: Boolean = true, content: @Composable () -> Unit) {
    val scene = ImageComposeScene(width = w, height = h, density = Density(1f)) {
        if (themed) {
            MaterialTheme(colorScheme = colors) {
                Surface(Modifier.fillMaxSize(), color = colors.background) { content() }
            }
        } else content()
    }
    try {
        val out = File("build/shots/$name.png").apply { parentFile.mkdirs() }
        scene.render().encodeToData(EncodedImageFormat.PNG)?.let { out.writeBytes(it.bytes) }
        println("wrote ${out.path}")
    } finally {
        scene.close()
    }
}

fun main() {
    val items = ItemLoader.load()
    val words = WordLoader.load()
    println("loaded ${items.size} items, ${words.size} words")

    // AppRoot themes itself → render raw (home screen: tracks + the "Слова из подкастов" button)
    shot("home", themed = false) { AppRoot(items, words) }
    shot("words_front") { WordsScreen(words) {} }
    shot("words_back") { WordsScreen(words, initiallyFlipped = true) {} }

    val cloze = items.firstOrNull { it.module == "2.4" && it.type == "cloze" }
        ?: items.firstOrNull { it.type == "cloze" }
    if (cloze != null) shot("cloze_${cloze.id.replace('.', '_').replace('-', '_')}") { ClozeScreen(cloze) }

    println("done -> build/shots/")
}
