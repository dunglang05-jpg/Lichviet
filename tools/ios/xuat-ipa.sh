#!/usr/bin/env bash
# Build bản iPhone và đóng gói IPA CHƯA KÝ (ký khi cài bằng ESign). Kết quả trong build/ios:
#   LichViet-<phiên bản>.ipa               đầy đủ, có widget
#   LichViet-<phiên bản>-khong-widget.ipa  dùng khi chứng chỉ không ký được phần widget
set -euo pipefail
cd "$(dirname "$0")/../.."
tools/ios/tao-du-an.sh
xcodebuild -project iosApp/LichViet.xcodeproj -scheme LichViet -configuration Release \
  -destination 'generic/platform=iOS' -derivedDataPath build/ios/dd \
  CODE_SIGNING_ALLOWED=NO CODE_SIGNING_REQUIRED=NO CODE_SIGN_IDENTITY="" build
ten=$(sed -n 's/.*versionName = "\(.*\)".*/\1/p' app/build.gradle.kts)
ra=build/ios/LichViet-$ten.ipa
ra2=build/ios/LichViet-$ten-khong-widget.ipa
rm -rf build/ios/goi "$ra" "$ra2"; mkdir -p build/ios/goi/Payload
cp -R build/ios/dd/Build/Products/Release-iphoneos/LichViet.app build/ios/goi/Payload/
(cd build/ios/goi && zip -qry "../LichViet-$ten.ipa" Payload)
app=build/ios/goi/Payload/LichViet.app
test -f "$app/assets/art/thang/t01-1.jpg" && test -f "$app/assets/zodiac/00.jpg" && test -f "$app/fonts/be_vietnam_pro_regular.ttf"
test -f "$app/PlugIns/LichVietWidget.appex/LichVietWidget"
lipo -info "$app/LichViet"
plutil -p "$app/Info.plist" | grep -E 'Version|Identifier|DisplayName|Minimum'
plutil -p "$app/PlugIns/LichVietWidget.appex/Info.plist" | grep -E 'Version|Identifier|DisplayName|Minimum'
ls -lh "$app/PlugIns/LichVietWidget.appex"
rm -rf "$app/PlugIns"
(cd build/ios/goi && zip -qry "../$(basename "$ra2")" Payload)
ls -lh "$ra" "$ra2"
