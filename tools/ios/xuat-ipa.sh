#!/usr/bin/env bash
# Build bản iPhone và đóng gói IPA CHƯA KÝ (ký khi cài bằng ESign). Kết quả: build/ios/LichViet-<phiên bản>.ipa
set -euo pipefail
cd "$(dirname "$0")/../.."
tools/ios/tao-du-an.sh
xcodebuild -project iosApp/LichViet.xcodeproj -scheme LichViet -configuration Release \
  -destination 'generic/platform=iOS' -derivedDataPath build/ios/dd \
  CODE_SIGNING_ALLOWED=NO CODE_SIGNING_REQUIRED=NO CODE_SIGN_IDENTITY="" build
ten=$(sed -n 's/.*versionName = "\(.*\)".*/\1/p' app/build.gradle.kts)
ra=build/ios/LichViet-$ten.ipa
rm -rf build/ios/goi "$ra"; mkdir -p build/ios/goi/Payload
cp -R build/ios/dd/Build/Products/Release-iphoneos/LichViet.app build/ios/goi/Payload/
(cd build/ios/goi && zip -qry "../LichViet-$ten.ipa" Payload)
app=build/ios/goi/Payload/LichViet.app
test -f "$app/assets/art/thang/t01-1.jpg" && test -f "$app/assets/zodiac/00.jpg" && test -f "$app/fonts/be_vietnam_pro_regular.ttf"
lipo -info "$app/LichViet"
plutil -p "$app/Info.plist" | grep -E 'Version|Identifier|DisplayName|Minimum'
ls -lh "$ra"
