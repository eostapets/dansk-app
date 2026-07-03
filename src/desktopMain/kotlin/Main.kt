import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

/** Desktop entry. ContentPaths defaults to ~/.dansk-app, so nothing to set here. */
fun main() {
    val items = ItemLoader.load()
    val words = WordLoader.load()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Dansk · Opgave 1",
            state = rememberWindowState(width = 960.dp, height = 680.dp),
        ) {
            AppRoot(items, words)   // AppRoot themes itself (MaterialTheme + Surface)
        }
    }
}
