/**
 * CLI: pull content bundles from a remote folder into ~/.dansk-app, then show what loaded
 * (merged + version-gated). The end-to-end "do bundles download and join?" check.
 *
 *   java -cp build/libs/dansk-app.jar SyncMainKt <baseUrl> [user] [pass]
 *   java -cp ... SyncMainKt http://localhost:8088            # local nginx, no auth
 *   java -cp ... SyncMainKt https://bundles.example.com u p  # internet, HTTP Basic
 *
 * baseUrl also from DANSK_BUNDLE_URL; user/pass from DANSK_BUNDLE_USER / DANSK_BUNDLE_PASS.
 */
fun main(args: Array<String>) {
    val base = args.getOrNull(0) ?: System.getenv("DANSK_BUNDLE_URL")
        ?: run { System.err.println("usage: SyncMain <baseUrl> [user] [pass]  (or DANSK_BUNDLE_URL)"); return }
    val user = args.getOrNull(1) ?: System.getenv("DANSK_BUNDLE_USER")
    val pass = args.getOrNull(2) ?: System.getenv("DANSK_BUNDLE_PASS")

    val res = BundleSync.sync(base, user, pass)
    println(res)

    val gated = ItemLoader.loadGated()
    println("after sync: ${gated.available.size} items available, ${gated.locked.size} locked behind a newer app (app ${AppInfo.version})")
    if (gated.locked.isNotEmpty())
        println("  locked needs: ${gated.lockedByVersion}  (downloaded, hidden until update)")
}
