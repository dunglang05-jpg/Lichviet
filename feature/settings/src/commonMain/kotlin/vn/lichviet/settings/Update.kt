package vn.lichviet.settings

import androidx.compose.runtime.Composable

/** Tự kiểm tra bản mới khi mở app. Android tải APK; iOS cài bằng IPA nên không tự cập nhật. */
@Composable
expect fun AutoUpdateCheck()

/** Thẻ phiên bản trong Cài đặt. */
@Composable
internal expect fun UpdateSection()
