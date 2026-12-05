#!/usr/bin/env bash
# Resolve a JDK and run the online shop CLI (or smoke tests with --test).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"

resolve_java_home() {
  if [[ -n "${JAVA_HOME:-}" && -x "$JAVA_HOME/bin/javac" ]]; then
    printf '%s\n' "$JAVA_HOME"
    return
  fi
  if command -v /usr/libexec/java_home >/dev/null 2>&1; then
    if home="$(/usr/libexec/java_home 2>/dev/null)" && [[ -x "$home/bin/javac" ]]; then
      printf '%s\n' "$home"
      return
    fi
  fi
  # Cursor / VS Code Red Hat Java extension embeds a Temurin runtime with javac.
  local candidate
  for candidate in \
    "$HOME/.cursor/extensions"/redhat.java-*/jre/*/ \
    "$HOME/.vscode/extensions"/redhat.java-*/jre/*/
  do
    if [[ -x "${candidate}bin/javac" ]]; then
      printf '%s\n' "$(cd "$candidate" && pwd)"
      return
    fi
  done
  echo "No JDK found. Install JDK 17+ or set JAVA_HOME." >&2
  exit 1
}

JAVA_HOME="$(resolve_java_home)"
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"

mkdir -p out
MAIN_SOURCES=$(find src/main/java -name '*.java')

if [[ "${1:-}" == "--test" ]]; then
  TEST_SOURCES=$(find src/test/java -name '*.java')
  # shellcheck disable=SC2086
  javac -encoding UTF-8 -d out $MAIN_SOURCES $TEST_SOURCES
  exec java -cp out ir.ac.shop.ShopSmokeTest
fi

# shellcheck disable=SC2086
javac -encoding UTF-8 -d out $MAIN_SOURCES
exec java -cp out ir.ac.shop.Main
