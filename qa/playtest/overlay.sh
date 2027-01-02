#!/bin/bash
# Copy only into a disposable build directory.
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT=$1
[[ ! -e "$OUT" ]] || { echo "Use a fresh staging directory" >&2;exit 1; }
code=$(python3 -c 'import xml.etree.ElementTree as et; print(int(et.parse("AndroidManifest.xml").getroot().get("{http://schemas.android.com/apk/res/android}versionCode")))')
mkdir -p "$OUT"
cp -R src/. "$OUT/"
sed "s/@VERSION_CODE@/$code/g" qa/playtest/Shop.java.in > "$OUT/studio/cloudhopper/game/Shop.java"
