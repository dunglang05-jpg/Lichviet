#!/usr/bin/env bash
# Sinh iosApp/LichViet.xcodeproj; số phiên bản lấy từ app/build.gradle.kts để hai máy luôn cùng phiên bản.
set -euo pipefail
cd "$(dirname "$0")/../.."
command -v xcodegen >/dev/null || HOMEBREW_NO_AUTO_UPDATE=1 brew install xcodegen
export LV_VERSION_NAME=$(sed -n 's/.*versionName = "\(.*\)".*/\1/p' app/build.gradle.kts)
export LV_VERSION_CODE=$(sed -n 's/.*versionCode = \([0-9]*\).*/\1/p' app/build.gradle.kts)
xcodegen generate --spec iosApp/project.yml
