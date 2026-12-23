#!/usr/bin/env bash
# Build Celenganku APK tanpa Gradle: aapt2 + javac + d8 + zipalign + apksigner.
# Butuh JDK 17 dan Android SDK (platform 34, build-tools 34).
# Pakai: ./build.sh [path-output.apk]   (default: Celenganku.apk)
# Contoh APK uji online: ./build.sh build/Celenganku-online-test.apk
set -euo pipefail
cd "$(dirname "$0")"

export JAVA_HOME="${JAVA_HOME:-$HOME/workspace/android-toolchain/jdk}"
export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-$HOME/workspace/android-toolchain/sdk}"
export PATH="$JAVA_HOME/bin:$PATH"
BT="$ANDROID_SDK_ROOT/build-tools/34.0.0"
ANDROID_JAR="$ANDROID_SDK_ROOT/platforms/android-34/android.jar"
OUT=build
OUTPUT="${1:-Celenganku.apk}"
mkdir -p "$(dirname "$OUTPUT")"
rm -rf "$OUT/classes" "$OUT/dex"
mkdir -p "$OUT/classes" "$OUT/dex" "$OUT/res"

echo "== aapt2 compile =="
"$BT/aapt2" compile --dir app/src/main/res -o "$OUT/res.zip"
echo "== aapt2 link =="
"$BT/aapt2" link -o "$OUT/base.apk" -I "$ANDROID_JAR" \
  --manifest app/src/main/AndroidManifest.xml "$OUT/res.zip" \
  --min-sdk-version 26 --target-sdk-version 34
echo "== javac =="
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 -nowarn \
  -cp "$ANDROID_JAR" -d "$OUT/classes" \
  $(find app/src/main/java -name '*.java')
echo "== d8 =="
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$OUT/dex" \
  "$OUT"/classes/id/abin/celenganku/*.class
echo "== pack =="
cp "$OUT/base.apk" "$OUT/unsigned.apk"
(cd "$OUT/dex" && zip -q ../unsigned.apk classes.dex)
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
if [ ! -f debug.keystore ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore debug.keystore \
    -storepass android -keypass android -alias androiddebugkey \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
fi
"$BT/apksigner" sign --ks debug.keystore --ks-pass pass:android \
  --key-pass pass:android --out "$OUTPUT" "$OUT/aligned.apk"
"$BT/apksigner" verify "$OUTPUT"
echo "OK: $(pwd)/$OUTPUT ($(du -h "$OUTPUT" | cut -f1))"
"$BT/aapt2" dump badging "$OUTPUT" | sed -n '1,8p'
