# Dansk · Opgave 1 — banked-cloze trainer

A small trainer for **Prøve i Dansk 2 (DU2), Opgave 1** — "подстановка слов" (banked cloze):
pick a bank word to fill each blank, tap a blank to clear/re-select, **"Подсказка: части речи"**
shows the part-of-speech hint (scaffolded mode), **"Проверить"** scores X/6 and explains the
wrong ones (the L2 "why" — same-POS traps like `og`/`men`, `også`/`meget`).

Module selector → per-variant runner → cloze screen. Levels map to the family:
**2.2** (basic everyday vocab), **2.3**, **2.4** (function-word traps), **2.5**.

Tech: Kotlin + Compose for Desktop (JVM, **not** native). The same Compose UI later targets
Android. Built as a cross-OS uber-jar (skiko natives for win/mac/linux bundled) so ONE file
runs on all three laptops.

## Run (Mac / Windows / Linux)

Needs a Java 17+ runtime (JRE/JDK). Check with `java -version`; if missing, install Temurin 17+
(https://adoptium.net).

```
java -jar dansk-app.jar
```

Same jar on Mac, Windows, and Linux. Out of the box it runs on the **bundled sample items**.

## Content: public samples vs. private exam pack

The official Prøve i Dansk materials are **copyrighted**, so they are **not** in this repo.

- **Bundled (public, in the jar):** clean-room **sample** items written for this project
  (`src/main/resources/items_2_*.json`). Enough to run and demo the whole app; infringe nothing.
- **Real exam items (private):** kept out of the repo under `content-private/` (gitignored) and
  shipped only as an **encrypted pack**, with the password shared privately (family).

At startup the bundled samples are the **base**, and external content is **merged on top** —
it extends the set and overrides same-`id` items. **Drop another `.pack` to grow the base; no
rebuild of existing packs.** Sources loaded (all that exist):

| source | how it loads |
|---|---|
| `DANSK_CONTENT` env | a **directory** of `*.json`, or a single **`.pack`** |
| `~/.dansk-app/content/` | conventional directory of `*.json` |
| **every** `~/.dansk-app/*.pack` | AES-256-GCM, key from `DANSK_KEY` env or `~/.dansk-app/key` |

Precedence: bundled → env → `content/` → packs (alphabetical); later wins on `id` collision. A
source that is missing or fails to decrypt is skipped — the rest still load.

Build a pack from the private items:

```
java -cp build/libs/dansk-app.jar PackBuilderKt content-private/items ~/.dansk-app/content.pack
# password via arg 3 or the DANSK_KEY env var
```

Crypto: PBKDF2-HMAC-SHA256 (210k iters) → AES-256-GCM, JVM stdlib only (see `ContentPack.kt`).

## Rebuild (no host toolchain — builds in a container)

```
./build-in-container.sh
# -> build/libs/dansk-app.jar
```

## Item schema (`Model.kt`)

`text` with `{1}..{N}` blanks · `blanks[{n,answer,pos}]` · `bank[]` (answers + distractors) ·
`distractors[{word,pos,confuses,trap}]` where `trap ∈ {function, neighbor, antonym, minimal-pair}`
drives the post-check explanation.

## Status / next
- ✅ data-driven (per-module JSON), module selector + variant nav, POS-hint scaffold, scored check
  with per-blank explanation, public/private content split + encrypted pack.
- Next: persistence (progress per item), the examiner-rubric layer (retteark/testerark), Android packaging.

## License

- **Code** — MIT (see `LICENSE`).
- **Sample learning content** (clean-room exercise items + example text) — CC BY 4.0 (see `LICENSE-CONTENT.txt`).
- **Official Prøve i Dansk / Danskuddannelse exam materials** are third-party copyrighted, are NOT in this
  repo, and load only from a separate password-protected pack — unaffected by the above.

© 2026 Eugene Ostapets
