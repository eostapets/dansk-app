/**
 * App version + content version-gating.
 *
 * The whole point: data bundles ship on their own cadence and can target a NEWER app than the
 * one installed. A bundle for app x+1 is still downloaded and cached (so the moment the app
 * updates, its content is already there), but any item whose `minAppVersion` is newer than the
 * running app is HIDDEN until the app catches up — the learner never sees a task the current
 * build can't render.
 *
 * Versions are dotted numerics ("0.4.0", "1.2", "2"); compared numerically, field by field,
 * missing fields = 0. Non-numeric / blank gate = "no gate" (always allowed).
 */
object AppInfo {
    // Bumped in lockstep with the build's packageVersion / Android versionName. The single
    // source of truth the gate compares bundle items against.
    const val version: String = "0.1.0"
}

object Semver {
    /** parse "1.2.3" -> [1,2,3]; tolerant of blanks/junk (-> empty -> treated as 0s). */
    private fun parts(v: String): List<Int> =
        v.trim().split('.').map { it.trim().takeWhile(Char::isDigit).toIntOrNull() ?: 0 }

    /** a <=> b : negative / 0 / positive. Shorter is zero-padded ("1.2" == "1.2.0"). */
    fun compare(a: String, b: String): Int {
        val pa = parts(a); val pb = parts(b)
        for (i in 0 until maxOf(pa.size, pb.size)) {
            val c = (pa.getOrElse(i) { 0 }).compareTo(pb.getOrElse(i) { 0 })
            if (c != 0) return c
        }
        return 0
    }

    fun gte(a: String, b: String) = compare(a, b) >= 0
    fun gt(a: String, b: String) = compare(a, b) > 0
}

/**
 * Split a merged item set into what THIS app can show vs. what is locked behind a newer app.
 * `locked` is kept (not discarded) so the UI can surface "N new exercises unlock when you update".
 */
data class GatedContent(val available: List<Item>, val locked: List<Item>) {
    val lockedByVersion: List<String> get() = locked.map { it.minAppVersion }.distinct().sortedWith(Semver::compare)
}

fun gateByAppVersion(items: List<Item>, appVersion: String = AppInfo.version): GatedContent {
    val (locked, available) = items.partition { it.minAppVersion.isNotBlank() && Semver.gt(it.minAppVersion, appVersion) }
    return GatedContent(available = available, locked = locked)
}
