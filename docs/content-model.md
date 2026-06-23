# Content model — levels, parts, task types

The trainer is organised as a tree. The **level (Danskuddannelse track) is the spine**; the
proprietary content pack and every renderer hang off it.

```
Track (DU1 | DU2 | DU3)
  └─ Stage         modultest (modules 1–6)  |  Prøve (the final PD1/PD2/PD3 exam)
       └─ Part     reading | writing | listening | speaking
            └─ Opgave (task #) ── type ──► renderer
```

Goal: self-train to **Prøve i Dansk 3 (PD3)**. DU1/DU2 task types are well understood and
designable now; **DU3 task types are still being mapped from source material** — the model below
is deliberately open so DU3 becomes *data-only* additions (new `type` values + a renderer), not a
re-architecture.

## Data model (`Item`)

One flat record with a `type` discriminator (kotlinx.serialization, all new fields defaulted →
old item JSON still parses):

| field | meaning |
|---|---|
| `track` | `DU1` / `DU2` / `DU3` (default `DU2`) |
| `module` | `"4"` for a modultest, or `"Prøve"` for the exam |
| `part` | `reading` / `writing` / `listening` / `speaking` |
| `type` | renderer discriminator (see matrix) |
| `opgave`, `title`, `note` | task number, heading, optional post-check lesson |
| `text`,`blanks`,`bank`,`distractors` | **cloze payload** (other types add their own fields later) |

Navigation: **TrackSelector → ModuleSelector → ModuleRunner → typed renderer**. A `type` with no
renderer yet falls back to `UnsupportedTask` (the content still has a home and is reachable).

## Task-type → renderer matrix

`✓` = renderer built · `▢` = schema slot, renderer TODO · `?` = confirm against source.

| type | what the learner does | DU1 | DU2 | DU3 | renderer |
|---|---|---|---|---|---|
| `cloze` | banked word-choice (ordvalg), single-use bank | ✓ | ✓ | ? | **✓ built** |
| `mcq` | read text → multiple-choice questions | ▢ | ▢ | ? | TODO |
| `match` | match items (heading↔text, word↔picture, Q↔A) | ▢ | ▢ | ? | TODO |
| `trueFalse` | rigtigt / forkert / står ikke | ▢ | ▢ | ? | TODO |
| `order` | put sentences/events in order | – | ▢ | ? | TODO |
| `shortAnswer` | free short text answer (self-graded vs key) | – | ▢ | ▢ | TODO |
| `writing` | prompt + structured writing vs an examiner rubric | ▢ | ▢ | ▢ | TODO |
| `listening` | audio → questions (needs media handling) | ▢ | ▢ | ▢ | later |
| `speaking` | prompt + self-record / checklist | ▢ | ▢ | ▢ | later |

Notes:
- **DU2 reading Opgave 1 = `cloze`** — the one fully built. The single-use bank enables *cascade*
  traps (burn a wh-word early → a later question is starved → two errors from one greedy pick),
  taught via the `note` field. Same pattern generalises to any function-word family.
- **The examiner-rubric layer** (the `retteark`/`testerark` correction sheets) feeds the `writing`
  and `shortAnswer` self-grading — a cross-cutting scoring module, not a task type.
- **DU3**: reading leans on longer texts with `mcq` / heading-`match` / `cloze`; writing is
  rubric-scored argumentation. Exact opgave breakdown to be fixed from the source set, then the `?`
  cells resolve to `▢`→`✓`.

## Why no per-student level inference

We can't authoritatively place a learner by da/når/hvor performance, nor track level drift. So the
app does **not** adapt level — the learner picks the track, and the content *drills the format
discipline* (use the grammatically-licensed word; don't outsmart the formal test).
