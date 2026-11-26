#!/usr/bin/env bash
set -e
DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$DIR"
"$DIR/build.sh"
rm -rf "$DIR/bin-test"
mkdir -p "$DIR/bin-test"
find "$DIR/test" -name "*.java" > "$DIR/sources-test.txt"
javac -encoding UTF-8 -cp "$DIR/bin:$DIR/lib/*" -d "$DIR/bin-test" @"$DIR/sources-test.txt"
rm -f "$DIR/sources-test.txt"
java -cp "$DIR/bin:$DIR/bin-test:$DIR/lib/*" br.ufc.cinetrinta.ExecutorTestesCineTrinta
java -cp "$DIR/bin:$DIR/bin-test:$DIR/lib/*" br.ufc.cinetrinta.TesteIntegracaoInterfaceSwing
echo "[OK] Todos os testes unitarios e de UI passaram."
