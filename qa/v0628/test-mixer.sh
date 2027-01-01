#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")/../.."
bash qa/v0628/test-records.sh
BT="${BUILD_TOOLS:-$ANDROID_HOME/build-tools/35.0.0}"
A="$ANDROID_HOME/platforms/android-35/android.jar"
if [[ ! -f "$A" ]]; then A="$ANDROID_HOME/android-35/android.jar"; fi
if [[ -n "${ECJ:-}" ]]; then
  compiler=(java -jar "$ECJ" -1.8 -proc:none -nowarn)
else
  compiler=(javac -source 8 -target 8)
fi
python3 qa/v0628/mock.py
out=build/mock628
"${compiler[@]}" -encoding UTF-8 -bootclasspath "$A:$BT/core-lambda-stubs.jar" -cp build/check628 -d "$out" "$out"/*.java
java -cp "$out":build/check628:"$A" studio.cloudhopper.game.MockTest
