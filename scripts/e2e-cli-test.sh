#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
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
  echo "No JDK found" >&2
  exit 1
}

JAVA_HOME="$(resolve_java_home)"
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"

mkdir -p out
# shellcheck disable=SC2046
javac -encoding UTF-8 -d out $(find src/main/java -name '*.java') \
  src/test/java/ir/ac/shop/ShopSmokeTest.java \
  src/test/java/ir/ac/shop/FullFeatureE2ETest.java \
  src/test/java/ir/ac/shop/CliFeatureE2ETest.java

echo "=== Smoke tests ==="
java -cp out ir.ac.shop.ShopSmokeTest
echo
echo "=== Full feature service checks (36 user stories) ==="
java -cp out ir.ac.shop.FullFeatureE2ETest
echo
echo "=== Interactive CLI checks ==="
java -cp out ir.ac.shop.CliFeatureE2ETest
echo
echo "OVERALL: ALL FEATURES VERIFIED"
