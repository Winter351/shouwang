#!/usr/bin/env bash
# Build 全能匣子 APK without Gradle.
# Same keystore is reused forever so new APKs can install over old ones (data kept).
set -euo pipefail
cd "$(dirname "$0")"
ROOT="$PWD"
export JAVA_HOME="$ROOT/../android-allinone/tools/jdk"
export PATH="$JAVA_HOME/bin:$PATH"
BT="$ROOT/../android-allinone/tools/sdk/build-tools/android-14"
ANDROID_JAR="$ROOT/../android-allinone/tools/sdk/platforms/android-34/android.jar"
APP="$ROOT/app"
OUT="$ROOT/out"
mkdir -p "$OUT" "$ROOT/build/gen" "$ROOT/build/classes" "$ROOT/build/dex"

# --- signing key (create once, keep forever) ---
if [ ! -f "$ROOT/release.keystore" ]; then
  PASS="$(head -c 24 /dev/urandom | base64 | tr -d '/+=' | head -c 24)"
  printf '%s' "$PASS" > "$ROOT/keystore.pass"
  chmod 600 "$ROOT/keystore.pass"
  keytool -genkeypair -keystore "$ROOT/release.keystore" -alias location \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$PASS" -keypass "$PASS" \
    -dname "CN=Archer AllInOne, O=Personal, C=CN" >/dev/null 2>&1
  echo "created release.keystore (keep this file + keystore.pass for overlay installs)"
fi
PASS="$(cat "$ROOT/keystore.pass")"

# --- resources + manifest + assets ---
"$BT/aapt2" compile --dir "$APP/res" -o "$ROOT/build/res.zip"
"$BT/aapt2" link -o "$ROOT/build/unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest "$APP/AndroidManifest.xml" \
  -A "$APP/assets" \
  --java "$ROOT/build/gen" \
  "$ROOT/build/res.zip"

# --- java -> dex ---
{ find "$APP/src" -name '*.java'; find "$ROOT/build/gen" -name '*.java'; } > "$ROOT/build/sources.txt"
javac -encoding UTF-8 -source 11 -target 11 -bootclasspath "$ANDROID_JAR" \
  -d "$ROOT/build/classes" @"$ROOT/build/sources.txt" 2>/dev/null || \
javac -encoding UTF-8 --release 11 -cp "$ANDROID_JAR" \
  -d "$ROOT/build/classes" @"$ROOT/build/sources.txt"
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 \
  --output "$ROOT/build/dex" $(find "$ROOT/build/classes" -name '*.class')

# --- pack, align, sign ---
cp "$ROOT/build/unsigned.apk" "$ROOT/build/with-dex.apk"
(cd "$ROOT/build/dex" && zip -q "$ROOT/build/with-dex.apk" classes.dex)
"$BT/zipalign" -f 4 "$ROOT/build/with-dex.apk" "$ROOT/build/aligned.apk"
VERSION="$(grep -o 'android:versionName="[^"]*"' "$APP/AndroidManifest.xml" | head -1 | cut -d'"' -f2)"
APK="$OUT/location-v${VERSION}.apk"
"$BT/apksigner" sign --ks "$ROOT/release.keystore" --ks-key-alias location \
  --ks-pass "pass:$PASS" --key-pass "pass:$PASS" \
  --out "$APK" "$ROOT/build/aligned.apk"
"$BT/apksigner" verify "$APK"
echo "APK: $APK"
ls -lh "$APK"
"$BT/aapt2" dump badging "$APK" | head -5
