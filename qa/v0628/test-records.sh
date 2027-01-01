#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")/../.."
: "${ANDROID_HOME:?set ANDROID_HOME}"
BT="${BUILD_TOOLS:-$ANDROID_HOME/build-tools/35.0.0}"
A="$ANDROID_HOME/platforms/android-35/android.jar"
if [[ ! -f "$A" ]]; then A="$ANDROID_HOME/android-35/android.jar"; fi
if [[ -n "${ECJ:-}" ]]; then
  compiler=(java -jar "$ECJ" -1.8 -proc:none -nowarn)
else
  compiler=(javac -source 8 -target 8)
fi
mkdir -p build/check628
"${compiler[@]}" -encoding UTF-8 -bootclasspath "$A:$BT/core-lambda-stubs.jar" -d build/check628 src/studio/cloudhopper/game/*.java qa/v0628/RecordsTest.java
java -cp build/check628:"$A" studio.cloudhopper.game.RecordsTest
