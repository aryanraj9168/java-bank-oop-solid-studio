#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
DEFAULT_FX_DIR="$ROOT_DIR/lib/javafx"

if [[ -n "${PATH_TO_FX:-}" && -d "${PATH_TO_FX}" ]]; then
  FX_PATH="$PATH_TO_FX"
else
  if [[ ! -d "$DEFAULT_FX_DIR" ]] || [[ $(find "$DEFAULT_FX_DIR" -maxdepth 1 -name "javafx-*.jar" | wc -l) -lt 3 ]]; then
    "$SCRIPT_DIR/setup-javafx.sh"
  fi
  FX_PATH="$DEFAULT_FX_DIR"
fi

"$SCRIPT_DIR/build.sh"

FX_CACHE="$ROOT_DIR/out/.openjfx-cache"
mkdir -p "$FX_CACHE"

echo "Launching Bank JavaFX Studio..."
java "-Djavafx.cachedir=$FX_CACHE" --module-path "$FX_PATH" --add-modules javafx.controls -cp "$ROOT_DIR/out/main" com.bank.ui.BankFxApp "$@"
