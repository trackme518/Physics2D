#!/usr/bin/env bash
#
# Builds the Physics2D Processing library:
#   * library/Physics2D.jar      - this wrapper
#   * library/box2d-jni-*.jar    - the Box2D Java bindings and native libraries
#   * reference/                 - javadoc
#
# Requires a Processing 4 installation (only its core.jar is needed).
# The box2d-jni jars are downloaded from Maven Central on first run.

set -euo pipefail
cd "$(dirname "$0")"

LIB_VERSION="2.0.0"
LIB_DIR="library"
BUILD_DIR="build"
CLASSES_DIR="$BUILD_DIR/classes"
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

BASE_URL="https://repo1.maven.org/maven2/de/fabmax/box2d-jni/box2d-jni/$LIB_VERSION"
BOX2D_JAR="$LIB_DIR/box2d-jni-$LIB_VERSION.jar"
NATIVE_JARS="natives-windows natives-windows-arm64 natives-linux natives-linux-arm64 natives-macos natives-macos-arm64"

mkdir -p "$LIB_DIR" "$CLASSES_DIR"

download() {
    local name="$1"
    local target="$LIB_DIR/$name"
    if [ ! -f "$target" ]; then
        echo "Downloading $name"
        curl -sSL -o "$target" "$BASE_URL/$name"
    fi
}

download "box2d-jni-$LIB_VERSION.jar"
for variant in $NATIVE_JARS; do
    download "box2d-jni-$LIB_VERSION-$variant.jar"
done

echo "Compiling sources"
rm -rf "$CLASSES_DIR"
mkdir -p "$CLASSES_DIR"
javac --release 17 -Xlint:all,-this-escape \
    -cp "$CORE_JAR:$BOX2D_JAR" \
    -d "$CLASSES_DIR" \
    $(find src -name "*.java")

echo "Creating $LIB_DIR/Physics2D.jar"
jar --create --file "$LIB_DIR/Physics2D.jar" -C "$CLASSES_DIR" .

echo "Generating javadoc in reference/"
rm -rf reference
javadoc -Xdoclint:none -quiet \
    -classpath "$CORE_JAR:$BOX2D_JAR" \
    -d reference \
    -windowtitle "Physics2D" \
    -header "<b>Physics2D</b> - 2D physics for Processing" \
    src/physics2d/*.java

echo "Done."
