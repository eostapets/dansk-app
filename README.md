# Dansk — a family Danish trainer

A small, offline Danish-learning app built around the real Danish exam system
(Prøve i Dansk / Danskuddannelse, **DU1–DU3**). Its point of difference is a **per-user pivot
language** — glosses in **Russian / Ukrainian / English** — so a learner who doesn't speak English
isn't locked out the way mainstream apps are (most only teach Danish *through* English).

Kotlin Multiplatform + Compose (Desktop today, Android next). Offline-first; all content is plain
data the app loads at runtime.

## What's inside

- **Exercises by level** (DU1/DU2/DU3 → module → variant): banked cloze (*ordvalg*), match
  (annonce ↔ tekst), strike-the-odd-one, dialogue ordering. A part-of-speech scaffold plus a scored
  check with a per-blank *why* (the same-POS traps the exam leans on — `og`/`men`, `også`/`meget`).
- **Word cards** from a text corpus: flashcards (Danish → RU/EN, gender, an example sentence),
  filter by part of speech, tap to flip, shuffle, mark "known". For keeping vocabulary fresh.

## Run (Mac / Windows / Linux)

Needs a Java 17+ runtime (`java -version`; install Temurin 17+ from https://adoptium.net if missing).

```
java -jar Dansk-<os>-<arch>-0.2.0.jar
```

One self-contained uber-jar (skiko natives bundled) runs on all three. Out of the box it runs on the
bundled **sample** content; add your own content as below.

## Content

The app ships with a small set of **clean-room sample** exercises written for this project
(`src/commonMain/resources/items_2_*.json`) — enough to run and demo everything, infringing nothing.

Additional learning content is **assembled from openly-licensed and public-domain sources** — for
example public-domain / Creative-Commons Danish books. The app is **non-commercial and personal**, and
anything we distribute ships **with attribution and a link back to the original source**, in
compliance with that source's licence (e.g. Creative Commons BY-NC-SA). We don't redistribute material
we don't have the right to.

Content is just data loaded at runtime — no rebuild needed. The app merges, in order:

1. the bundled sample items (in the jar),
2. `$DANSK_CONTENT` — a directory of `*.json`,
3. `~/.dansk-app/content/` — a directory of `*.json`: exercises in `items*.json`, vocabulary in `words*.json`.

Later sources win on `id` collision; a missing source is simply skipped. To add content, drop JSON files
into `~/.dansk-app/content/`. (An optional helper for serving content bundles over HTTP lives under
`bundle-host/`.)

## Data model (`Model.kt`)

- **`Item`** (exercise): `text` with `{1}..{N}` blanks · `blanks[{n,answer,pos}]` · `bank[]` (answers +
  distractors) · `distractors[{word,pos,confuses,trap}]`, where `trap ∈ {function, neighbor, antonym,
  minimal-pair}` drives the post-check explanation.
- **`WordCard`** (vocabulary): `da` (lemma) · `pos` · `gender` (en/et) · `ru`/`en` glosses · `example` ·
  `source` · `freq`.

## Build & preview (no host toolchain — runs in a container)

```
./build-in-container.sh    # -> build/compose/jars/Dansk-<os>-<arch>-0.2.0.jar
./screenshot.sh            # -> build/shots/*.png  (headless Skia render — no window/display needed)
```

The screenshot harness (`src/desktopMain/kotlin/Screenshot.kt`) renders screens to PNGs so a change can
be eyeballed without launching the GUI.

## Status / next

- ✅ Level axis DU1–DU3, four exercise renderers, POS-hint scaffold, scored check with per-blank
  explanation, vocabulary flashcards, runtime content loading, headless screenshot harness.
- Next: progress persistence + spaced repetition (per word), sentence audio on cards, Android packaging.

## Licence

- **Code** — MIT (see `LICENSE`).
- **Sample learning content** (clean-room items + example text) — CC BY 4.0 (see `LICENSE-CONTENT.txt`).
- **Corpus content** assembled from openly-licensed / public-domain sources is used non-commercially and
  redistributed only with the required attribution and source links per each source's licence.

© 2026 Eugene Ostapets
