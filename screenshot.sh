#!/usr/bin/env bash
# Render screens to build/shots/*.png headlessly (Skia software, no display needed).
# Rebuild the uber-jar first if you changed UI code:  ./build-in-container.sh
set -euo pipefail
cd "$(dirname "$0")"
JAR=$(ls build/compose/jars/*.jar 2>/dev/null | tail -1 || true)
if [ -z "${JAR:-}" ]; then echo "No uber-jar. Run ./build-in-container.sh first."; exit 1; fi
java -Djava.awt.headless=true -Dskiko.renderApi=SOFTWARE -cp "$JAR" ScreenshotKt
echo "shots -> build/shots/"
