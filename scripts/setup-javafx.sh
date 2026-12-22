#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
FX_VERSION="21.0.6"
FX_DIR="$ROOT_DIR/lib/javafx"
BASE_URL="https://repo1.maven.org/maven2/org/openjfx"

OS="$(uname -s)"
ARCH="$(uname -m)"

case "$OS" in
  Linux*)
    if [[ "$ARCH" == "aarch64" || "$ARCH" == "arm64" ]]; then
      CLASSIFIER="linux-aarch64"
    else
      CLASSIFIER="linux"
    fi
    ;;
  Darwin*)
    if [[ "$ARCH" == "arm64" ]]; then
      CLASSIFIER="mac-aarch64"
    else
      CLASSIFIER="mac"
    fi
    ;;
  MINGW*|MSYS*|CYGWIN*)
    CLASSIFIER="win"
    ;;
  *)
    echo "Unsupported OS: $OS" >&2
    exit 1
    ;;
esac

mkdir -p "$FX_DIR"

for mod in javafx-base javafx-graphics javafx-controls; do
  jar_name="${mod}-${FX_VERSION}-${CLASSIFIER}.jar"
  target="${FX_DIR}/${jar_name}"
  if [[ -f "$target" ]]; then
    echo "Already present: $jar_name"
    continue
  fi
  url="${BASE_URL}/${mod}/${FX_VERSION}/${jar_name}"
  echo "Downloading ${jar_name} from Maven Central..."
  curl -fsSL "$url" -o "$target"
done

echo "OpenJFX ${FX_VERSION} (${CLASSIFIER}) ready in ${FX_DIR}"
