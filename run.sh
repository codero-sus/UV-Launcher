#!/usr/bin/env bash
# Run UV-Launcher. Builds first if the jar is missing, then launches.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
JAR="$ROOT/out/uv-launcher.jar"

if [ ! -f "$JAR" ]; then
  echo "Jar not found, building…"
  "$ROOT/build.sh"
fi

if ! command -v java >/dev/null 2>&1; then
  echo "✗ java not found. Install a JDK/JRE 17+." >&2
  exit 1
fi

# Default port; override with UV_PORT.
export UV_PORT="${UV_PORT:-8771}"

# --add-modules jdk.httpserver guarantees the embedded HTTP server module is
# resolved (it ships with the JDK but isn't in java.se's default set).
exec java --add-modules jdk.httpserver -jar "$JAR" "$@"
