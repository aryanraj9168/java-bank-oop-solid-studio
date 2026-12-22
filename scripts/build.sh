#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MAIN_OUT="$ROOT_DIR/out/main"
TEST_OUT="$ROOT_DIR/out/test"
RESOURCES_DIR="$ROOT_DIR/src/main/resources"

FX_PATH=""
if [[ -n "${PATH_TO_FX:-}" && -d "${PATH_TO_FX}" ]]; then
  FX_PATH="$PATH_TO_FX"
elif [[ -d "$ROOT_DIR/lib/javafx" ]] && [[ $(find "$ROOT_DIR/lib/javafx" -maxdepth 1 -name "javafx-*.jar" | wc -l) -ge 3 ]]; then
  FX_PATH="$ROOT_DIR/lib/javafx"
fi

mkdir -p "$MAIN_OUT" "$TEST_OUT"

mapfile -t CORE_FILES < <(find "$ROOT_DIR/src/main/java" -name "*.java" ! -path "*/com/bank/ui/*" | sort)
mapfile -t UI_FILES < <(find "$ROOT_DIR/src/main/java" -path "*/com/bank/ui/*.java" | sort)
mapfile -t TEST_FILES < <(find "$ROOT_DIR/src/test/java" -name "*.java" | sort)

echo "Compiling ${#CORE_FILES[@]} core Java source files..."
javac --release 21 -encoding UTF-8 -d "$MAIN_OUT" "${CORE_FILES[@]}"

if [[ ${#UI_FILES[@]} -gt 0 ]]; then
  if [[ -n "$FX_PATH" ]]; then
    echo "Compiling ${#UI_FILES[@]} JavaFX UI source files (OpenJFX: $FX_PATH)..."
    javac --release 21 -encoding UTF-8 --module-path "$FX_PATH" --add-modules javafx.controls -cp "$MAIN_OUT" -d "$MAIN_OUT" "${UI_FILES[@]}"
  else
    echo "Skipping JavaFX UI compilation (run ./scripts/setup-javafx.sh to enable GUI)."
  fi
fi

if [[ -d "$RESOURCES_DIR" ]]; then
  cp -R "$RESOURCES_DIR/." "$MAIN_OUT/"
fi

echo "Compiling ${#TEST_FILES[@]} test source files..."
javac --release 21 -encoding UTF-8 -cp "$MAIN_OUT" -d "$TEST_OUT" "${TEST_FILES[@]}"

echo "Build succeeded -> $MAIN_OUT & $TEST_OUT"
