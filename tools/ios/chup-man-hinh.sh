#!/usr/bin/env bash
# Chạy ứng dụng trên máy ảo iPhone, mở từng màn hình và lưu ảnh vào build/ios/anh.
# Tham số: tên lớp kiểm thử cần chạy (ChupManHinh, NhacViecWidget); bỏ trống là chạy tất cả.
set -euo pipefail
cd "$(dirname "$0")/../.."
tools/ios/tao-du-an.sh
mkdir -p build/ios/anh
may=$(xcrun simctl list devices available | grep -E '^ *iPhone' | head -1 | grep -oE '[0-9A-F-]{36}')
xcrun simctl list devices available | grep "$may"
xcrun simctl bootstatus "$may" -b
chon=(); for t in "$@"; do chon+=("-only-testing:ChupManHinh/$t"); done
xcrun simctl location "$may" set 21.0285,105.8542 # Hà Nội
TEST_RUNNER_LV_ANH="$PWD/build/ios/anh" xcodebuild -project iosApp/LichViet.xcodeproj -scheme LichViet \
  -destination "id=$may" -derivedDataPath build/ios/dd-sim \
  CODE_SIGN_IDENTITY=- CODE_SIGN_STYLE=Manual CODE_SIGN_ENTITLEMENTS=may-ao.entitlements ${chon[@]+"${chon[@]}"} test
