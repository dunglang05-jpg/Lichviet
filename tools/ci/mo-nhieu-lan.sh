#!/usr/bin/env bash
# Cài mới và mở từng APK nhiều lần để tìm lỗi chập chờn lúc khởi động. Dùng: mo-nhieu-lan.sh <số lần> <a.apk> <b.apk> ...
set -u
n=$1; shift; pkg=vn.lichviet.app; loi=0
for i in $(seq "$n"); do for apk in "$@"; do
  timeout 30 adb uninstall $pkg </dev/null >/dev/null 2>&1
  timeout 60 adb install "$apk" </dev/null >/dev/null || { echo "$i $apk: không cài được"; continue; }
  adb logcat -c
  if timeout 25 adb shell am start -W -n $pkg/.MainActivity </dev/null | grep -q "Status: ok"; then echo "$i $apk: mở được"
  else
    loi=1; echo "$i $apk: KHÔNG MỞ ĐƯỢC, pid=$(timeout 10 adb shell pidof $pkg </dev/null)"
    timeout 20 adb logcat -d -b main,system,crash,events 2>/dev/null | grep -iE "lichviet|AndroidRuntime|FATAL|am_proc|am_kill|am_crash|Zygote" | cut -c1-260 | tail -50
  fi
done; done
exit $loi
