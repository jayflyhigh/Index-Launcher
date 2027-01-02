#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
src=app/src/main
pkg=com/jayflyhigh/indexlauncher
code="$src/java/$pkg"
out=build
mkdir -p "$out"
work=$(mktemp -d "$out/work.XXXXXX")
trap 'rm -rf "$work"' EXIT
mkdir "$work/classes" "$work/tests"
compile() { java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 "$@"; }
compile -d "$work/tests" "$code"/{WallpaperCrop,WallpaperPalette,ColorPickerMath,LauncherTheme,ThemeSpacing,GridSpec,SearchPad,SearchGlide,SwipePredictor,FreeSwipe,AlphabetDock,ResultsDock,SearchOpeningMotion,SettingsDock,GlancePolicy,SearchOrder,SearchHeader,BatteryLevel,Pull,PanelState,AliasSearch,WebAddress,WebsiteAlias,WebsiteIconCandidate,WebsiteIconChoice,LauncherBackup}.java tests/*.java
for test in BatteryCheck Check PullCheck SearchCheck PanelCheck SearchPadCheck SearchGlideCheck QwertyCheck SwipePredictorCheck FreeSwipeCheck BackupCheck AliasCheck WebAddressCheck WebsiteCheck GlanceCheck SettingsDockCheck AlphabetDockCheck ResultsDockCheck SearchOpeningCheck ThemeCheck ThemeSpacingCheck WallpaperCropCheck WallpaperPaletteCheck ColorPickerCheck; do
  java -ea -cp "$work/tests" "com.jayflyhigh.indexlauncher.$test"
done
if [[ ${1:-} == test ]]; then exit 0; fi
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
tools=${BUILD_TOOLS:-$sdk/build-tools/35.0.0}
platform=${ANDROID_JAR:-$sdk/platforms/android-35/android.jar}
if [[ ! -f "$platform" || ! -x "$tools/aapt2" ]]; then
  echo "Set ANDROID_HOME to an SDK with Platform 35 and Build Tools 35.0.0." >&2
  exit 1
fi
"$tools/aapt2" compile --dir "$src/res" -o "$work/res.zip"
"$tools/aapt2" link -I "$platform" --manifest "$src/AndroidManifest.xml" -o "$work/raw.apk" "$work/res.zip"
compile -source 8 -target 8 -classpath "$platform" -d "$work/classes" "$code"/*.java
"$tools/d8" --min-api 26 --lib "$platform" --output "$work" "$work/classes/$pkg"/*.class
zip -qj "$work/raw.apk" "$work/classes.dex"
"$tools/zipalign" -f 4 "$work/raw.apk" "$work/aligned.apk"
key="$out/debug.keystore"
if [[ ! -f "$key" ]]; then
  keytool -genkeypair -keystore "$key" -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug"
fi
apk="$out/Index-Launcher-debug.apk"
"$tools/apksigner" sign --ks "$key" --ks-pass pass:android --out "$apk" "$work/aligned.apk"
"$tools/apksigner" verify --verbose "$apk"
"$tools/zipalign" -c 4 "$apk"
echo "Built $apk"
