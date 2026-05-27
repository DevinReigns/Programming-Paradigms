#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
TOOLS_DIR="$ROOT_DIR/tools"
OUTPUT_DIR="$ROOT_DIR/src/main/java/dsl/gen"
LEXER_SPEC="$ROOT_DIR/src/main/resources/lexer.flex"
PARSER_SPEC="$ROOT_DIR/src/main/resources/parser.cup"

JFLEX_JAR="$TOOLS_DIR/jflex-full-1.9.1.jar"
CUP_JAR="$TOOLS_DIR/java-cup-11b.jar"

if [[ ! -f "$JFLEX_JAR" ]]; then
  echo "Missing $JFLEX_JAR" >&2
  exit 1
fi

if [[ ! -f "$CUP_JAR" ]]; then
  echo "Missing $CUP_JAR" >&2
  exit 1
fi

mkdir -p "$OUTPUT_DIR"

java -cp "$JFLEX_JAR:$CUP_JAR" jflex.Main --encoding UTF-8 -d "$OUTPUT_DIR" "$LEXER_SPEC"
java -cp "$CUP_JAR" java_cup.Main -destdir "$OUTPUT_DIR" -parser Parser -symbols sym "$PARSER_SPEC"

echo "Generated lexer and parser into $OUTPUT_DIR"
