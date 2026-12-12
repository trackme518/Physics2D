#!/usr/bin/env bash
#
# Builds the library and runs the headless smoke tests.

set -euo pipefail
cd "$(dirname "$0")"

./build.sh

PROCESSING_HOME="${PROCESSING_HOME:-/Applications/Processing.app/Contents/app/resources}"
if [ -d "$PROCESSING_HOME/core/library" ]; then
    CORE_JAR=$(ls "$PROCESSING_HOME"/core/library/core-*.jar | head -1)
elif [ -n "${PROCESSING_CORE_JAR:-}" ]; then
    CORE_JAR="$PROCESSING_CORE_JAR"
else
    echo "Could not find Processing core.jar." >&2
    echo "Set PROCESSING_HOME or PROCESSING_CORE_JAR." >&2
    exit 1
fi

BOX2D_JAR="library/box2d-jni-2.0.0.jar"
mkdir -p build/test

javac --release 17 \
    -cp "build/classes:$CORE_JAR:$BOX2D_JAR" \
    -d build/test \
    test/Physics2DHeadlessTest.java

java -cp "build/test:build/classes:$CORE_JAR:library/*" Physics2DHeadlessTest
