package vn.lichviet.app

import androidx.compose.runtime.ExperimentalComposeApi
import androidx.compose.ui.platform.AccessibilitySyncOptions
import androidx.compose.ui.window.ComposeUIViewController
import platform.Foundation.NSProcessInfo
import platform.UIKit.UIViewController
import vn.lichviet.data.AppHooks

/** Điểm vào cho ứng dụng iOS. Swift truyền [onDarkChange] để đổi màu chữ thanh trạng thái. */
@OptIn(ExperimentalComposeApi::class)
@Suppress("FunctionName")
fun MainViewController(onDarkChange: (Boolean) -> Unit): UIViewController = ComposeUIViewController(
    configure = {
        // Bài kiểm thử tự động cần đọc được chữ trên màn hình; người dùng thường thì chỉ khi bật VoiceOver.
        val env = NSProcessInfo.processInfo.environment
        AppHooks.openTool = env["LV_MO"] as? String
        AppHooks.fullChart = env["LV_LASO"] != null
        if (env["LV_CHUP"] != null)
            accessibilitySyncOptions = AccessibilitySyncOptions.Always(debugLogger = null)
    },
) { AppRoot { headerDark, _ -> onDarkChange(headerDark) } }
