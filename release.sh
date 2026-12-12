#!/usr/bin/env bash
#
# Builds the release artifacts required by the Processing Library Guidelines:
#
#   dist/Physics2D.zip    library, reference, examples and source
#   dist/Physics2D.txt    copy of library.properties
#   dist/Physics2D.pdex   identical to the zip, for pde:// links
#
# https://github.com/processing/processing4/wiki/Library-Guidelines

set -euo pipefail
cd "$(dirname "$0")"

NAME="Physics2D"
DIST_DIR="dist"
STAGE_DIR="$DIST_DIR/$NAME"

./build.sh

rm -rf "$DIST_DIR"
mkdir -p "$STAGE_DIR"

cp library.properties LICENSE THIRD_PARTY_NOTICES.md README.md "$STAGE_DIR/"
cp -R library reference examples src "$STAGE_DIR/"

find "$STAGE_DIR" -name ".DS_Store" -delete

(cd "$DIST_DIR" && zip -qr "$NAME.zip" "$NAME" -x "*.DS_Store")
cp "$DIST_DIR/$NAME.zip" "$DIST_DIR/$NAME.pdex"
cp library.properties "$DIST_DIR/$NAME.txt"

echo "Created:"
echo "  $DIST_DIR/$NAME.zip"
echo "  $DIST_DIR/$NAME.txt"
echo "  $DIST_DIR/$NAME.pdex"
