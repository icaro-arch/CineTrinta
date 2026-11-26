#!/usr/bin/env bash
set -e
DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$DIR"
"$DIR/build.sh"
exec java -cp "$DIR/bin:$DIR/lib/*" br.ufc.cinetrinta.main.Main
