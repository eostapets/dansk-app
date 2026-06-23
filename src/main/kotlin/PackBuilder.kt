import java.io.File

/**
 * Build an encrypted content pack from a directory of raw item JSONs.
 *
 *   java -cp build/libs/dansk-app.jar PackBuilderKt <inputDir> <output.pack> [password]
 *
 * Example (password also via DANSK_KEY env):
 *   java -cp build/libs/dansk-app.jar PackBuilderKt content-private/items ~/.dansk-app/content.pack
 *
 * The plaintext is one normalised JSON array of all items, so the runtime loader parses it as a
 * single List<Item>. The inputDir (content-private/) is gitignored — the real exam content never
 * enters the repo; only this encrypted .pack is distributed, with the password shared privately.
 */
fun main(args: Array<String>) {
    if (args.size < 2) {
        System.err.println("usage: PackBuilder <inputDir> <output.pack> [password]   (password also via DANSK_KEY)")
        return
    }
    val inputDir = File(args[0])
    val output = File(args[1])
    val password = (args.getOrNull(2) ?: System.getenv("DANSK_KEY"))?.toCharArray()
        ?: run { System.err.println("no password: pass as arg 3 or set DANSK_KEY"); return }

    val files = inputDir.listFiles { f -> f.extension == "json" }?.sortedBy { it.name }
        ?: run { System.err.println("no *.json found in $inputDir"); return }
    if (files.isEmpty()) { System.err.println("no *.json found in $inputDir"); return }

    // parse each file (validates the schema) then re-emit as ONE array
    val items = files.flatMap { decodeItems(it.readText()) }
    output.parentFile?.mkdirs()
    output.writeBytes(ContentPack.encrypt(encodeItems(items), password))

    // self-check: decrypt what we just wrote and confirm it round-trips
    val back = decodeItems(ContentPack.decrypt(output.readBytes(), password))
    check(back.size == items.size) { "round-trip mismatch: decrypted ${back.size} != ${items.size}" }
    password.fill(' ')
    println("packed ${items.size} items from ${files.size} file(s) -> ${output.path} (${output.length()} bytes); round-trip OK")
}
