#!/usr/bin/env bash
# Generate "fish" (dummy) content bundles + index.json into ./public/bundles, to test that the
# app downloads and joins bundles. Two sets:
#   fish-set-a  — plain items, no gate  -> visible immediately after sync
#   fish-set-b  — minAppVersion 0.2.0   -> downloads but stays LOCKED (app is 0.1.0) until update
# Plaintext .json bundles (no key needed for the fish test); real bundles are encrypted .pack
# (PackBuilder). The sync routes .json -> ~/.dansk-app/content/, .pack -> ~/.dansk-app/.
set -euo pipefail
cd "$(dirname "$0")"
OUT=public/bundles
mkdir -p "$OUT"

cat > "$OUT/fish-set-a.json" <<'JSON'
[
  {"id":"fish-a-1","track":"DU2","module":"2","part":"reading","type":"cloze","opgave":1,
   "title":"Morgenmad","text":"Jeg {1} en kop kaffe og {2} et stykke brød.",
   "blanks":[{"n":1,"answer":"drikker","pos":"verbum"},{"n":2,"answer":"spiser","pos":"verbum"}],
   "bank":["drikker","spiser","løber","sover"]},
  {"id":"fish-a-2","track":"DU2","module":"2","part":"reading","type":"cloze","opgave":1,
   "title":"Vejret","text":"I dag er det {1} og lidt {2}.",
   "blanks":[{"n":1,"answer":"koldt","pos":"adjektiv"},{"n":2,"answer":"vådt","pos":"adjektiv"}],
   "bank":["koldt","vådt","varmt","tørt"]}
]
JSON

cat > "$OUT/fish-set-b.json" <<'JSON'
[
  {"id":"fish-b-1","track":"DU2","module":"3","part":"reading","type":"cloze","opgave":1,
   "title":"Fremtid (ny app)","minAppVersion":"0.2.0",
   "text":"Næste år {1} vi til Spanien.",
   "blanks":[{"n":1,"answer":"rejser","pos":"verbum"}],
   "bank":["rejser","rejste","rejst"]}
]
JSON

# index.json with sha256 + size so the sync can verify + skip up-to-date files
entry() {  # name file minApp desc items
    local f="$OUT/$2"
    printf '    {"name":"%s","file":"%s","sha256":"%s","size":%s,"minAppVersion":"%s","items":%s,"description":"%s"}' \
        "$1" "$2" "$(sha256sum "$f" | cut -d' ' -f1)" "$(stat -c%s "$f")" "$3" "$5" "$4"
}
{
    printf '{\n  "schema": 1,\n  "generated": "%s",\n  "bundles": [\n' "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
    entry fish-set-a fish-set-a.json ""      "Fish set A (visible)"          2; printf ',\n'
    entry fish-set-b fish-set-b.json "0.2.0" "Fish set B (needs app 0.2.0)"  1; printf '\n'
    printf '  ]\n}\n'
} > "$OUT/index.json"

echo "wrote:"; ls -la "$OUT"
echo "--- index.json ---"; cat "$OUT/index.json"
