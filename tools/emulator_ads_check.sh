#!/usr/bin/env bash
# Runs on the CI emulator: installs the debug APK, copies a result, and captures what the screen shows.
set -euo pipefail
PKG=com.qassem.fatoura
OUT=${1:-/tmp/shots}
mkdir -p "$OUT"
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n "$PKG/.MainActivity"
sleep 10
adb exec-out screencap -p > "$OUT/01-app.png"
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
adb pull /sdcard/ui.xml "$OUT/ui.xml" >/dev/null 2>&1 || true
COORDS=$(python3 - "$OUT/ui.xml" <<'PY'
import re, sys
try:
    xml = open(sys.argv[1], encoding='utf-8').read()
except Exception:
    print(""); raise SystemExit
nodes = [n for n in re.findall(r'<node[^>]*/>', xml) if ('انسخ' in n) or ('Copy the result' in n)]
if not nodes:
    print(""); raise SystemExit
b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', nodes[0])
if not b:
    print(""); raise SystemExit
x1, y1, x2, y2 = map(int, b.groups())
print(f"{(x1+x2)//2} {(y1+y2)//2}")
PY
)
if [ -n "${COORDS// /}" ]; then adb shell input tap $COORDS; else adb shell input tap 540 1500; fi
sleep 3
adb exec-out screencap -p > "$OUT/02-after-copy.png"
sleep 10
adb exec-out screencap -p > "$OUT/03-ad.png"
adb logcat -d | grep -iE 'notix|interstitial' | tail -40 > "$OUT/logcat-ads.txt" || true
ls -la "$OUT"
