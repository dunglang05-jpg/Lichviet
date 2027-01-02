#!/usr/bin/env bash
# Cài một APK lên máy ảo Android đang chạy, mở từng màn hình và chụp lại. Báo lỗi nếu ứng dụng bị văng.
# Dùng: chup-man-hinh.sh <file.apk> <thư mục ảnh>
set -u
apk=$1; out=$2; pkg=vn.lichviet.app
mkdir -p "$out"
adb uninstall $pkg >/dev/null 2>&1
adb install "$apk" || exit 1
adb shell pm grant $pkg android.permission.POST_NOTIFICATIONS
adb logcat -c
if ! timeout 60 adb shell am start -W -n $pkg/.MainActivity; then
  echo "KHÔNG MỞ XONG SAU 60 GIÂY: $apk"
  adb exec-out screencap -p > "$out/0-treo.png"
  pid=$(adb shell pidof $pkg); echo "pid=$pid"
  adb shell top -b -n 1 -m 8
  timeout 20 adb root; sleep 3
  adb shell "ls /data/anr; kill -3 $pid"; sleep 4
  adb shell 'f=$(ls -t /data/anr/* | head -1); grep -A45 "\"main\"" $f' | head -70
  adb logcat -d -t 1500 | grep -iE "lichviet|ActivityTaskManager|ActivityManager|WindowManager|AndroidRuntime|ANR" | cut -c1-240 | tail -60
  exit 1
fi
sleep 8
size=$(adb shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1); W=${size%x*}; H=${size#*x}
shot() { sleep 3; adb exec-out screencap -p > "$out/$1.png"; }
tab() { adb shell input tap $((W * (2 * $1 + 1) / 10)) $((H * 94 / 100)); }
shot 1-ngay
adb shell input swipe $((W/2)) $((H*7/10)) $((W/2)) $((H*2/10)) 300; shot 1-ngay-cuon
tab 1; shot 2-thang
tab 2; shot 3-trang
tab 3; shot 4-su-kien
tab 4; shot 5-tien-ich
adb shell input tap $((W/2)) $((H*45/100)); shot 6-mot-tien-ich
adb shell input keyevent BACK; shot 7-quay-lai
tab 0; sleep 2; adb shell input tap $((W*94/100)) $((H*7/100)); shot 8-cai-dat
adb logcat -d -b crash > "$out/crash.txt"
if grep -q "$pkg" "$out/crash.txt" || ! adb shell pidof $pkg >/dev/null; then cat "$out/crash.txt"; echo "ỨNG DỤNG BỊ VĂNG"; exit 1; fi
echo "Chạy ổn: $apk"
