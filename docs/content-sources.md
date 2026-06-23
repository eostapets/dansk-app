# Content sources — sourcing & evaluation (vocab / decks / verbs phase)

The future "word-cards + audio + top-500 verbs" phase (after the objective task types). Captures
what to harvest, how to judge it, and what NOT to adopt wholesale.

## Canonical vocabulary spine (build ourselves — do NOT inherit a random deck)

The verb/vocab core is **constructed**, not imported:

> **school top-500 verbs ∩ a corpus frequency list**, each lemma carrying its tense forms
> (infinitiv / nutid / datid / førnutid + imperativ), a group tag (regular -ede / -te / strong),
> and a translation under the per-user pivot (RU / UK / EN).

This is the structured asset the trainer needs ("learn verbs with their tense forms"). Community
decks are a **field-harvesting source** (audio, example sentences, translations) mapped onto this
canon — never the spine.

### The "1000 Danish verbs" deck — do not adopt as base
It aligns with neither the school 500 nor a usage-frequency distribution → almost certainly an
auto-dump (a dictionary's verb section, or an LLM list) with no pedagogical or corpus logic. Pulling
it in as the spine imports noise. At most: mine it for conjugation forms IF they verify against a
grammar reference, after intersecting with our canon. Otherwise leave it.

## TODO — Anki community decks (Danish, by topic)
1. Find the candidate decks; record name, author, size, last-updated, **license**.
2. Get each description; extract a field sample (`.apkg` = zip → `collection.anki2` SQLite → notes/fields + media/).
3. Score against the filter below; keep only those that pass; log what was dropped and why.

### Evaluation filter (apply before "touching" any deck)
| criterion | keep if |
|---|---|
| **license** | CC / explicitly redistributable (not "unknown") |
| **curriculum fit** | maps to DU/PD topics + frequency, not a random dump |
| **field quality** | correct conjugations, natural example sentences, accurate RU/UK/EN |
| **audio** | present + clean (feeds the podcast/audio phase) |
| **signal-to-noise** | 200 useful beats 2000 padded — reject bulk-generated filler |

Bias: a small curated set we trust > a large deck we have to police. Most community decks fail SNR
or license; treat adoption as the exception, harvesting-after-mapping as the rule.

## Related future content types (renderers TBD)
- `vocab` / flashcard (lemma ↔ translation, spaced repetition) — the word-cards.
- verb-table view (lemma + tense forms) — drills the top-500.
- `listening` — podcast text + audio (media handling).
