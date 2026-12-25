#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if [[ -z "${JAVA_HOME:-}" && -x /usr/libexec/java_home ]]; then
  JAVA_HOME="$(/usr/libexec/java_home -v '17+' 2>/dev/null || true)"
fi
if [[ -z "${JAVA_HOME:-}" ]] && ! javac -version >/dev/null 2>&1; then
  for candidate in "$HOME"/.{cursor,vscode}/extensions/redhat.java-*/jre/*; do
    if [[ -x "$candidate/bin/javac" ]]; then
      JAVA_HOME="$candidate"
      break
    fi
  done
fi
if [[ -n "${JAVA_HOME:-}" ]]; then
  export PATH="$JAVA_HOME/bin:$PATH"
fi
if ! javac -version >/dev/null 2>&1; then
  echo "Install a JDK (17 or later) or set JAVA_HOME." >&2
  exit 1
fi

classes="$(mktemp -d "${TMPDIR:-/tmp}/shop.XXXXXXXX")"
trap 'rm -rf "$classes"' EXIT
roots=(src/main/java)
case "${1:-}" in
  --test) roots+=(src/test/java) ;;
  '') ;;
  *) echo "Usage: ./run.sh [--test]" >&2; exit 2 ;;
esac
find "${roots[@]}" -name '*.java' | sort > "$classes/sources"
javac --release 17 -encoding UTF-8 -d "$classes" @"$classes/sources"
if [[ "${1:-}" == --test ]]; then
  while IFS= read -r source; do
    test_class="${source#src/test/java/}"
    test_class="${test_class%.java}"
    java -ea -cp "$classes" "${test_class//\//.}" </dev/null
  done < <(grep '^src/test/java/.*Test.java$' "$classes/sources")
else
  java -cp "$classes" ir.ac.shop.Main
fi
