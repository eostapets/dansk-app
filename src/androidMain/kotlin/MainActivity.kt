import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import java.io.File

/**
 * Android entry. Point ContentPaths at app-private internal storage (no home dir on
 * Android), then render the shared AppRoot. Synced bundles land under filesDir/dansk.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ContentPaths.base = File(filesDir, "dansk").apply { mkdirs() }
        val items = ItemLoader.load()
        val words = WordLoader.load()
        setContent { AppRoot(items, words) }
    }
}
