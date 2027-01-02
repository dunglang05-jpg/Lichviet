package vn.lichviet.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import kotlin.math.PI
import vn.lichviet.data.AppContext

/** Ngữ cảnh hệ điều hành của màn hình đang vẽ. */
@Composable
expect fun appContext(): AppContext

/** Bắt nút/cử chỉ quay lại của hệ thống. iOS không có nút này nên không làm gì (đã có nút quay lại trên màn hình). */
@Composable
expect fun BackHandler(enabled: Boolean = true, onBack: () -> Unit)

/** Ảnh trong thư mục assets, null nếu không có. */
expect fun loadImage(ctx: AppContext, path: String): ImageBitmap?

/** Văn bản trong thư mục assets, null nếu không có. */
expect fun readAssetText(ctx: AppContext, path: String): String?

/** Mở trang web bằng trình duyệt của máy. */
expect fun openUrl(ctx: AppContext, url: String)

/** Trạng thái quyền vị trí và hàm xin quyền. */
class LocationPermission(val granted: Boolean, val request: () -> Unit)

/** [onGranted] chạy khi người dùng vừa đồng ý. */
@Composable
expect fun rememberLocationPermission(onGranted: () -> Unit): LocationPermission

/** Nghe la bàn khi [active]; [onHeading] nhận độ 0..360 so với Bắc từ. Trả về false nếu máy không có cảm biến. */
@Composable
expect fun compassSensor(active: Boolean, onHeading: (Float) -> Unit): Boolean

/** Be Vietnam Pro – font chữ do người Việt thiết kế, hiển thị dấu tiếng Việt rõ ràng. */
internal expect fun beVietnamFont(): FontFamily

fun toRadians(deg: Double): Double = deg / 180.0 * PI
fun toDegrees(rad: Double): Double = rad * 180.0 / PI

/** Mũi tên tam giác. iOS vẽ ◀ ▶ thành biểu tượng cảm xúc nên dùng ký tự khác. */
expect val MUI_TRAI: String
expect val MUI_PHAI: String

/** Độ tương phản WCAG giữa hai màu đục (1..21). */
fun contrast(a: Color, b: Color): Float {
    val x = a.luminance() + .05f; val y = b.luminance() + .05f
    return if (x > y) x / y else y / x
}

/** Dùng [wish] làm màu chữ nếu đọc rõ trên [bg], không thì dùng [safe]. */
fun readable(wish: Color, bg: Color, safe: Color): Color = if (contrast(wish, bg) >= 4.5f) wish else safe
