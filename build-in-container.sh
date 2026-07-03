#!/usr/bin/env bash
# Build the portable uber-jar in a container (no host toolchain needed).
# Compose-Desktop task (project is Kotlin Multiplatform since the src/ restructure).
# Output: build/compose/jars/Dansk-linux-x64-1.0.0.jar -> run with `java -jar <that>`
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p .gradle-cache
podman run --rm \
  -v "$PWD":/app:Z -w /app \
  -v "$PWD/.gradle-cache":/gradle-cache:Z \
  -e GRADLE_USER_HOME=/gradle-cache \
  docker.io/library/gradle:8.7-jdk17 \
  gradle packageUberJarForCurrentOS --no-daemon --console=plain
echo
echo "Done -> $(ls build/compose/jars/*.jar 2>/dev/null | tail -1)"
