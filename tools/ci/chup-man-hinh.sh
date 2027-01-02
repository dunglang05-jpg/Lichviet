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
if ! timeout 60 adb shell am start -W -n $pkg/.MainActivity </dev/null; then
  # Máy ảo đôi khi không tạo được tiến trình: ghi nhật ký, thử mở lại một lần, không được nữa thì báo lỗi.
  echo "KHÔNG MỞ XONG SAU 60 GIÂY: $apk, pid=$(timeout 10 adb shell pidof $pkg </dev/null)"
  timeout 20 adb exec-out screencap -p > "$out/0-treo.png"
  timeout 20 adb logcat -d -b main,system,crash,events > "$out/logcat.txt"
  grep -iE "lichviet|AndroidRuntime|ANR|Zygote|am_proc|am_crash|FATAL|watchdog|lowmemory|lmkd" "$out/logcat.txt" | cut -c1-260 | tail -90
  timeout 20 adb shell dumpsys activity processes </dev/null | grep -iE -A12 "lichviet" | head -60
  timeout 20 adb shell am force-stop $pkg </dev/null; sleep 3
  echo "THỬ LẠI"; timeout 60 adb shell am start -W -n $pkg/.MainActivity </dev/null || { echo "ỨNG DỤNG KHÔNG MỞ ĐƯỢC"; exit 1; }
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
