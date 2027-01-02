#!/bin/bash
# $1 = apk, $2 = language (1 Arabic, 0 English), $3 = group
mkdir -p out
adb logcat -G 8M; adb logcat -c
adb install -r -g "$1"
adb shell cmd package set-home-activity com.gathin.tvhome/.HomeRouterActivity
adb shell am start -n com.gathin.tvhome/.MainActivity >/dev/null 2>&1; sleep 5
adb shell settings put secure enabled_accessibility_services com.gathin.tvhome/com.gathin.tvhome.NotificationOverlayService
adb shell settings put secure accessibility_enabled 1
sleep 4
python3 audit/crawl.py "$2" "$3"
adb logcat -d -b crash > out/crash.log
adb logcat -d -s HOOK:* > out/hook.log
exit 0
