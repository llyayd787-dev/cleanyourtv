#!/bin/bash
# $1 = phone apk, $2 = tv apk (debug), output in out/
mkdir -p out
shot() { adb exec-out screencap -p > "out/$1.png"; }
hook() { adb shell am broadcast -n com.gathin.tvhome/.TestHook --es do "$@" >/dev/null; }
adb logcat -c
adb install -r "$1" && adb install -r -g "$2"
adb shell am start -W -n com.gathin.tvconnect/.MainActivity > out/phone-start.txt 2>&1
sleep 5; shot 01-phone-first-open
adb shell pidof com.gathin.tvconnect > out/phone-alive.txt || echo DEAD > out/phone-alive.txt

adb push e2e/test.pulse /data/local/tmp/test.pulse
adb shell "cat /data/local/tmp/test.pulse | run-as com.gathin.tvhome sh -c 'mkdir -p files && cat > files/test.pulse'"
adb shell cmd package set-home-activity com.gathin.tvhome/.HomeRouterActivity
adb shell am start -n com.gathin.tvhome/.MainActivity >/dev/null 2>&1; sleep 4
adb shell settings put secure enabled_accessibility_services com.gathin.tvhome/com.gathin.tvhome.NotificationOverlayService
adb shell settings put secure accessibility_enabled 1
sleep 8
hook setup; sleep 6
hook pairing; sleep 2
PAIR=$(adb logcat -d -s E2E:I | grep -o 'mytvconnect://pair[^ ]*' | tail -1 | tr -d '\r')
echo "pair link: ${PAIR%%&k=*}"
adb shell cmd notification allow_listener com.gathin.tvconnect/com.gathin.tvconnect.ForwardService
adb shell "am start -a android.intent.action.VIEW -d '$PAIR' -p com.gathin.tvconnect"
sleep 3; shot 02-phone-pair-dialog
python3 e2e/tap.py ربط
sleep 10; shot 03-phone-linked
adb shell am start -n com.gathin.tvconnect/.MainActivity >/dev/null; sleep 3
sleep 6; adb shell input swipe 960 900 960 200 400; sleep 3; shot 03b-phone-options
adb shell input tap 960 440; sleep 3; shot 03c-test-card
adb shell input keyevent KEYCODE_HOME; sleep 14

hook message; sleep 4; shot 04-message
adb shell input tap 960 150; sleep 3; shot 05-message-expanded
adb shell input keyevent KEYCODE_DPAD_RIGHT; sleep 1; shot 06-focus-moved
adb shell input keyevent KEYCODE_BACK; sleep 3
hook command --es cmd action --ei index 1; sleep 3
hook command --es cmd reply --es text تمام; sleep 3
sleep 6; hook call; sleep 4; shot 07-call
adb shell input tap 960 150; sleep 3; shot 08-call-expanded
adb shell input keyevent KEYCODE_BACK; sleep 2
hook command --es cmd answer; sleep 3
hook cancel --ei id 2; sleep 5; shot 09-after-call-ended
adb shell cmd notification post -S bigtext -t 'Server' e2e2 'A second app notification with a long enough line to check wrapping on the card' >/dev/null; sleep 4; shot 10-other

sleep 8; hook pages; sleep 4; shot 11-pulses
key() { for k in "$@"; do adb shell input keyevent KEYCODE_DPAD_$k; sleep 1; done; }
key DOWN DOWN DOWN DOWN DOWN; shot 11b-on-pulse
key CENTER; sleep 2; shot 12-pulse-detail
key DOWN DOWN DOWN; shot 12b-detail-focus
key CENTER; sleep 2; shot 13-pulse-settings
key DOWN DOWN DOWN DOWN; shot 14-settings-a
key DOWN DOWN DOWN DOWN DOWN DOWN; shot 15-settings-b
key DOWN DOWN DOWN DOWN DOWN DOWN DOWN DOWN; shot 16-settings-c
key DOWN DOWN DOWN DOWN DOWN DOWN DOWN DOWN; shot 17-settings-d

adb logcat -d -s E2E:V > out/e2e.log
adb logcat -d -b crash > out/crash.log
adb logcat -d -s AndroidRuntime:E ActivityManager:W | tail -200 > out/errors.log
exit 0
