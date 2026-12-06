#!/usr/bin/env bash
# UV-Launcher build script.
# Pure-JDK build (no external dependencies required) — uses only javac/jar
# from a standard JDK 17+. Produces out/classes and a runnable jar.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
SRC="$ROOT/src/main/java"
OUT="$ROOT/out"
CLASSES="$OUT/classes"
JAR="$OUT/uv-launcher.jar"

echo "▶ UV-Launcher build"
echo "  root: $ROOT"

if ! command -v javac >/dev/null 2>&1; then
  echo "✗ javac not found. Install a JDK 17+ (e.g. 'apt install default-jdk' or Adoptium)." >&2
  exit 1
fi

echo "  cleaning $OUT"
rm -rf "$OUT"
mkdir -p "$CLASSES"

echo "  compiling Java sources"
# Compile all sources. The UI is a pure-Java Swing desktop app (no web
# resources), so we just compile and package the classes.
find "$SRC" -name '*.java' > "$OUT/sources.txt"
javac -encoding UTF-8 -d "$CLASSES" @"$OUT/sources.txt"

echo "  packaging jar"
jar --create --file "$JAR" -C "$CLASSES" .

echo "✓ build complete → $JAR"
echo "  run with:  ./run.sh   (or: java -jar $JAR)"
