#!/usr/bin/env bash
# Build the portable uber-jar in a container (no host toolchain needed).
# Output: build/libs/dansk-app.jar  ->  run anywhere with `java -jar dansk-app.jar`
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p .gradle-cache
podman run --rm \
  -v "$PWD":/app:Z -w /app \
  -v "$PWD/.gradle-cache":/gradle-cache:Z \
  -e GRADLE_USER_HOME=/gradle-cache \
  docker.io/library/gradle:8.7-jdk17 \
  gradle shadowJar --no-daemon --console=plain
echo
echo "Done -> build/libs/dansk-app.jar"
