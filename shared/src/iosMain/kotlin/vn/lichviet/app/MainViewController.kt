package vn.lichviet.app

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** Điểm vào cho ứng dụng iOS. Swift truyền [onDarkChange] để đổi màu chữ thanh trạng thái. */
@Suppress("FunctionName")
fun MainViewController(onDarkChange: (Boolean) -> Unit): UIViewController =
    ComposeUIViewController { AppRoot(onDarkChange) }
