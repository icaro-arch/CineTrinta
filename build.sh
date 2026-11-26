#!/usr/bin/env bash
set -e
DIR="$(cd "$(dirname "$0")" && pwd)"
rm -rf "$DIR/bin"
mkdir -p "$DIR/bin"
find "$DIR/src" -name "*.java" > "$DIR/sources.txt"
javac -encoding UTF-8 -cp "$DIR/lib/*" -d "$DIR/bin" @"$DIR/sources.txt"
rm -f "$DIR/sources.txt"
echo "[OK] Compilacao concluida em bin/"
