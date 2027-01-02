@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package vn.lichviet.data

import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.cinterop.useContents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.CoreLocation.CLGeocoder
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLPlacemark
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLLocationAccuracyKilometer
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSLocale
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.Foundation.NSURLRequestReloadIgnoringLocalCacheData
import platform.Foundation.NSURLSession
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataTaskWithRequest

internal actual fun hasLocationPermission(ctx: AppContext): Boolean =
    CLLocationManager().authorizationStatus.let {
        it == kCLAuthorizationStatusAuthorizedWhenInUse || it == kCLAuthorizationStatusAuthorizedAlways
    }

/** CLLocationManager phải tạo và dùng trên luồng chính. Chờ tối đa 10 giây để có vị trí đầu tiên. */
internal actual suspend fun currentLocation(ctx: AppContext): Pair<Double, Double>? = withContext(Dispatchers.Main) {
    if (!hasLocationPermission(ctx)) return@withContext null
    val lm = CLLocationManager()
    lm.desiredAccuracy = kCLLocationAccuracyKilometer
    lm.startUpdatingLocation()
    try {
        var n = 0
        while (lm.location == null && n < 40) { delay(250); n++ }
        lm.location?.coordinate?.useContents { latitude to longitude }
    } finally { lm.stopUpdatingLocation() }
}

internal actual suspend fun placeName(ctx: AppContext, lat: Double, lon: Double): String? = suspendCancellableCoroutine { cont ->
    CLGeocoder().reverseGeocodeLocation(CLLocation(lat, lon), NSLocale("vi_VN")) { marks, _ ->
        val p = marks?.firstOrNull() as? CLPlacemark
        val s = p?.let { listOfNotNull(it.subAdministrativeArea ?: it.locality, it.administrativeArea).distinct().joinToString(", ").ifBlank { null } }
        if (cont.isActive) cont.resume(s)
    }
}

internal actual suspend fun httpGet(url: String): String = suspendCancellableCoroutine { cont ->
    val req = NSURLRequest(NSURL(string = url), NSURLRequestReloadIgnoringLocalCacheData, 15.0)
    val task = NSURLSession.sharedSession.dataTaskWithRequest(req) { data, resp, err ->
        val code = (resp as? NSHTTPURLResponse)?.statusCode?.toInt() ?: 0
        val body = data?.let { NSString.create(it, NSUTF8StringEncoding) as String? }
        if (cont.isActive) {
            if (body != null && code in 200..299) cont.resume(body)
            else cont.resumeWithException(IllegalStateException("HTTP $code ${err?.localizedDescription ?: ""}"))
        }
    }
    cont.invokeOnCancellation { task.cancel() }
    task.resume()
}

internal actual fun onWeatherUpdated(ctx: AppContext) { AppHooks.refreshWidgets?.invoke(ctx) }
