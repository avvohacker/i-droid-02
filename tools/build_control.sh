#!/usr/bin/env bash
# build_control.sh - build and smoke-test the control/pc Java tool with a JDK 17.
#
# Usage (from any directory):
#   bash tools/build_control.sh
#
# The script needs only a JDK 17 or newer (java, javac and jar). It compiles
# control/pc/src/idroid/control/*.java into control/pc/build/classes, packages
# control/pc/build/idroid-control.jar with Main-Class idroid.control.Main, and
# checks the encode and decode smoke runs. Output under control/pc/build/ is
# ignored by git and never committed.

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

CLASSES_DIR="control/pc/build/classes"
JAR_FILE="control/pc/build/idroid-control.jar"
SOURCE_DIR="control/pc/src/idroid/control"

fail() {
    echo "Error: $*" >&2
    exit 1
}

# Return the major version number from a Java version string such as
# "17.0.12", "1.8.0_392" or "17-ea". Return non-zero when there is no number.
major_version() {
    local version="$1"
    local major
    if [[ "$version" == 1.* ]]; then
        version="${version#1.}"
    fi
    major="${version%%[!0-9]*}"
    if [[ -z "$major" ]]; then
        return 1
    fi
    printf '%s\n' "$major"
}

# ---- check the JDK toolchain ------------------------------------------------
if ! command -v javac >/dev/null 2>&1; then
    fail "javac not found on PATH. Install JDK 17 or newer and put java, javac and jar on PATH."
fi
if ! JAVAC_VERSION_LINE="$(javac -version 2>&1)"; then
    fail "javac -version failed: $JAVAC_VERSION_LINE"
fi
JAVAC_VERSION="$(printf '%s\n' "$JAVAC_VERSION_LINE" | awk '/^javac / {print $2; exit}')"
if ! JAVAC_MAJOR="$(major_version "$JAVAC_VERSION")"; then
    fail "cannot read a version from javac -version output: $JAVAC_VERSION_LINE"
fi
if (( JAVAC_MAJOR < 17 )); then
    fail "javac $JAVAC_VERSION is older than 17. JDK 17 or newer is required; put the JDK 17 bin directory first on PATH."
fi

if ! command -v java >/dev/null 2>&1; then
    fail "java not found on PATH. Install JDK 17 or newer and put java, javac and jar on PATH."
fi
if ! JAVA_VERSION_OUTPUT="$(java -version 2>&1)"; then
    fail "java -version failed: $JAVA_VERSION_OUTPUT"
fi
JAVA_VERSION="$(printf '%s\n' "$JAVA_VERSION_OUTPUT" | awk -F'"' '/version "/ {print $2; exit}')"
if ! JAVA_MAJOR="$(major_version "$JAVA_VERSION")"; then
    fail "cannot read a version from java -version output: $JAVA_VERSION_OUTPUT"
fi
if (( JAVA_MAJOR < 17 )); then
    fail "java $JAVA_VERSION is older than 17. JDK 17 or newer is required; put the JDK 17 bin directory first on PATH."
fi

if ! command -v jar >/dev/null 2>&1; then
    fail "jar not found on PATH. Install JDK 17 or newer and put java, javac and jar on PATH."
fi

echo "== Toolchain =="
echo "\$ java -version"
printf '%s\n' "$JAVA_VERSION_OUTPUT"
echo "\$ javac -version"
printf '%s\n' "$JAVAC_VERSION_LINE"
echo

# ---- compile ----------------------------------------------------------------
rm -rf "$CLASSES_DIR"
mkdir -p "$CLASSES_DIR"
echo "== Compile =="
echo "javac --release 17 -d $CLASSES_DIR $SOURCE_DIR/*.java"
javac --release 17 -d "$CLASSES_DIR" "$SOURCE_DIR"/*.java
echo

# ---- package ----------------------------------------------------------------
rm -f "$JAR_FILE"
echo "== Package =="
echo "jar --create --file $JAR_FILE --main-class idroid.control.Main -C $CLASSES_DIR ."
jar --create --file "$JAR_FILE" --main-class idroid.control.Main -C "$CLASSES_DIR" .
echo

# ---- smoke runs -------------------------------------------------------------
smoke() {
    local description="$1"
    local expected="$2"
    shift 2
    local output status
    if output="$("$@" 2>&1)"; then
        status=0
    else
        status=$?
    fi
    if [[ $status -ne 0 || "$output" != *"$expected"* ]]; then
        echo "Error: smoke run failed: $description" >&2
        if [[ $status -ne 0 ]]; then
            echo "Exit code: $status" >&2
        else
            echo "Expected output to contain: $expected" >&2
        fi
        echo "Wrong output:" >&2
        printf '%s\n' "$output" >&2
        exit 1
    fi
    printf '%s\n' "$output"
}

echo "== Smoke run =="
echo "\$ java -jar $JAR_FILE encode GO_FORWARD"
smoke "java -jar $JAR_FILE encode GO_FORWARD" "Bytes: 13 41 01" java -jar "$JAR_FILE" encode GO_FORWARD
echo
echo "\$ java -jar $JAR_FILE decode 13 41 01"
smoke "java -jar $JAR_FILE decode 13 41 01" "Frame: 13 41 01" java -jar "$JAR_FILE" decode 13 41 01
echo
echo "OK: built and smoke-tested $JAR_FILE"
