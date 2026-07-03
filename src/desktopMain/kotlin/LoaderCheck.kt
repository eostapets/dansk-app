import java.io.File

/**
 * Headless diagnostic: shows what ItemLoader.load() resolves (bundled samples merged with any
 * external packs/dirs) without opening the GUI. Prints METADATA ONLY — never item text.
 *
 *   java -cp build/libs/dansk-app.jar LoaderCheckKt
 *   DANSK_KEY=… java -cp build/libs/dansk-app.jar LoaderCheckKt   # to decrypt .pack(s)
 */
fun main() {
    val home = System.getProperty("user.home")
    val dir = File(home, ".dansk-app")
    val packs = dir.listFiles { f -> f.extension == "pack" }?.map { it.name }?.sorted() ?: emptyList()
    println("external sources:")
    println("  DANSK_CONTENT:           ${System.getenv("DANSK_CONTENT") ?: "(unset)"}")
    println("  ~/.dansk-app/content/:   ${File(dir, "content").exists()}")
    println("  ~/.dansk-app/*.pack:     ${if (packs.isEmpty()) "(none)" else packs.joinToString()}")
    println("  key available:           ${System.getenv("DANSK_KEY") != null || File(dir, "key").exists()}")

    val gated = ItemLoader.loadGated()
    val items = gated.available
    println("app version: ${AppInfo.version}")
    if (gated.locked.isNotEmpty()) {
        println("  LOCKED behind a newer app: ${gated.locked.size} item(s) need ${gated.lockedByVersion} " +
                "(downloaded, hidden until the app updates)")
    }
    println("loaded ${items.size} items available (bundled samples ⊕ external, merged by id, version-gated)")
    println("  by track:  " + items.groupBy { it.track }.mapValues { it.value.size }.toSortedMap())
    println("  by type:   " + items.groupBy { it.type }.mapValues { it.value.size })
    println("  by module: " + items.groupBy { it.module }.mapValues { it.value.size }.toSortedMap())
    println("  items (id | track | module | type | textLen | blanks):")
    items.forEach {
        println("    ${it.id} | ${it.track} | ${it.module} | ${it.type} | textLen=${it.text.length} | blanks=${it.blanks.size}")
    }
}
