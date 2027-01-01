#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
python3 qa/check_icon.py
: "${ANDROID_HOME:?set ANDROID_HOME to your Android SDK}"
BT="${BUILD_TOOLS:-$ANDROID_HOME/build-tools/35.0.0}"
JAR="$ANDROID_HOME/platforms/android-35/android.jar"
if [ ! -e "$JAR" ]; then JAR="$ANDROID_HOME/android-35/android.jar"; fi
: "${KEYSTORE:?set KEYSTORE to a PKCS12 keystore}"
: "${KEYPASS:?set your keystore password in KEYPASS}"
export KEYPASS
O=build
mkdir -p "$O"
T=$(mktemp -d "$O/workXXXXXXXX")
trap 'rm -rf "$T"' EXIT
mkdir -p "$T"/{gen,classes,dex}
"$BT/aapt2" compile --dir res -o "$T/res.zip"
"$BT/aapt2" link -I "$JAR" --manifest AndroidManifest.xml -A assets -0 ogg -0 wav -0 png --java "$T/gen" -o "$T/app.apk" "$T/res.zip"
if [ -n "${ECJ:-}" ]; then
 java -jar "$ECJ" -1.8 -proc:none -nowarn -bootclasspath "$JAR:$BT/core-lambda-stubs.jar" -d "$T/classes" $(find src "$T/gen" -name '*.java')
else
 javac -source 8 -target 8 -encoding UTF-8 -bootclasspath "$JAR:$BT/core-lambda-stubs.jar" -d "$T/classes" $(find src "$T/gen" -name '*.java')
fi
"$BT/d8" --release --min-api 29 --lib "$JAR" --output "$T/dex" $(find "$T/classes" -name '*.class')
(cd "$T/dex"; zip -0q ../app.apk classes.dex)
"$BT/zipalign" -P 16 -f 4 "$T/app.apk" "$T/align.apk"
APK="$O/CloudHopper-0.6.33.apk"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass env:KEYPASS --key-pass env:KEYPASS --v4-signing-enabled false --out "$APK" "$T/align.apk"
"$BT/apksigner" verify --verbose --print-certs "$APK"
"$BT/zipalign" -c -P 16 4 "$APK"
"$BT/aapt2" dump badging "$APK" | head -n 14 || true
sha256sum "$APK"
