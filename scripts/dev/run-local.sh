#!/usr/bin/env sh
set -eu

if [ -x "./gradlew" ]; then
  GRADLE="./gradlew"
elif command -v gradle >/dev/null 2>&1; then
  GRADLE="gradle"
else
  echo "Gradle is required for local run. Use scripts/dev/run-docker.sh instead." >&2
  exit 1
fi

export AXELOR_CONFIG="${AXELOR_CONFIG:-$(pwd)/config/axelor-local.properties}"
exec "$GRADLE" --no-daemon run
