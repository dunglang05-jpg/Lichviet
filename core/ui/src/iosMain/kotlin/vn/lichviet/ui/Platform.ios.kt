@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package vn.lichviet.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.Image
import platform.CoreLocation.CLHeading
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.NSURL
import platform.Foundation.dataWithContentsOfFile
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.darwin.NSObject
import platform.posix.memcpy
import vn.lichviet.data.AppContext
import vn.lichviet.data.IosContext
import vn.lichviet.data.WeatherRepository

@Composable
actual fun appContext(): AppContext = IosContext

@Composable
actual fun BackHandler(enabled: Boolean, onBack: () -> Unit) = Unit

/** Tệp đóng gói trong ứng dụng: assets/... và fonts/... */
private fun bundleBytes(path: String): ByteArray? {
    val data = NSData.dataWithContentsOfFile("${NSBundle.mainBundle.resourcePath}/$path") ?: return null
    val out = ByteArray(data.length.toInt())
    if (out.isNotEmpty()) out.usePinned { memcpy(it.addressOf(0), data.bytes, data.length) }
    return out
}

actual fun loadImage(ctx: AppContext, path: String): ImageBitmap? =
    runCatching { bundleBytes("assets/$path")?.let { Image.makeFromEncoded(it).toComposeImageBitmap() } }.getOrNull()

actual fun readAssetText(ctx: AppContext, path: String): String? = bundleBytes("assets/$path")?.decodeToString()

actual fun openUrl(ctx: AppContext, url: String) {
    val u = NSURL.URLWithString(url) ?: return
    UIApplication.sharedApplication.openURL(u, emptyMap<Any?, Any>(), null)
}

private class LocationDelegate(
    var onAuth: () -> Unit = {},
    var onHeading: (Float) -> Unit = {},
) : NSObject(), CLLocationManagerDelegateProtocol {
    override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) = onAuth()
    override fun locationManager(manager: CLLocationManager, didUpdateHeading: CLHeading) {
        if (didUpdateHeading.headingAccuracy >= 0) onHeading(didUpdateHeading.magneticHeading.toFloat())
    }
}

@Composable
actual fun rememberLocationPermission(onGranted: () -> Unit): LocationPermission {
    val ctx = IosContext
    var granted by remember { mutableStateOf(WeatherRepository.hasPermission(ctx)) }
    val latest by rememberUpdatedState(onGranted)
    val delegate = remember { LocationDelegate() }
    val lm = remember { CLLocationManager() }
    DisposableEffect(Unit) {
        delegate.onAuth = {
            val ok = WeatherRepository.hasPermission(ctx)
            val fresh = ok && !granted
            granted = ok
            if (fresh) latest()
        }
        lm.delegate = delegate
        onDispose { lm.delegate = null }
    }
    return LocationPermission(granted) {
        // iOS chỉ hỏi một lần; đã từ chối thì phải bật lại trong Cài đặt.
        if (lm.authorizationStatus == kCLAuthorizationStatusNotDetermined) lm.requestWhenInUseAuthorization()
        else openUrl(ctx, UIApplicationOpenSettingsURLString)
    }
}

@Composable
actual fun compassSensor(active: Boolean, onHeading: (Float) -> Unit): Boolean {
    val latest by rememberUpdatedState(onHeading)
    val has = remember { CLLocationManager.headingAvailable() }
    DisposableEffect(active) {
        val lm = CLLocationManager()
        val delegate = LocationDelegate(onHeading = { latest(it) })
        lm.delegate = delegate
        if (has && active) lm.startUpdatingHeading()
        onDispose { lm.stopUpdatingHeading(); lm.delegate = null; delegate.onHeading = {} }
    }
    return has
}

internal actual fun beVietnamFont(): FontFamily {
    val fonts = listOf(
        "regular" to FontWeight.Normal, "medium" to FontWeight.Medium, "semibold" to FontWeight.SemiBold,
        "bold" to FontWeight.Bold, "extrabold" to FontWeight.ExtraBold, "extrabold" to FontWeight.Black,
    ).mapNotNull { (name, w) ->
        bundleBytes("fonts/be_vietnam_pro_$name.ttf")?.let { Font("be_vietnam_pro_$name-${w.weight}", it, w) }
    }
    return if (fonts.isEmpty()) FontFamily.Default else FontFamily(fonts)
}

actual val MUI_TRAI = "◂"
actual val MUI_PHAI = "▸"
