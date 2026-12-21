#!/bin/sh
set -e
cd "$(dirname "$0")"
AJ=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf out && mkdir -p out/classes
javac --release 8 -nowarn -cp $AJ -d out/classes $(find src -name '*.java') 2>&1 | grep -v "JAVA_TOOL\|warning" || true
dx --dex --output=out/classes.dex out/classes
aapt package -f -M AndroidManifest.xml -I $AJ -F out/unsigned.apk
(cd out && aapt add unsigned.apk classes.dex >/dev/null)
[ -f debug.keystore ] || keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias debug -keyalg RSA -keysize 2048 -validity 10000 -dname CN=debug >/dev/null 2>&1
apksigner sign --ks debug.keystore --ks-pass pass:android --out out/gmsprobe.apk out/unsigned.apk
echo built out/gmsprobe.apk
