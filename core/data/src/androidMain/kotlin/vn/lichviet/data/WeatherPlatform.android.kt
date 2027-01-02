package vn.lichviet.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

internal actual fun hasLocationPermission(ctx: AppContext): Boolean =
    ctx.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ctx.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

@SuppressLint("MissingPermission")
internal actual suspend fun currentLocation(ctx: AppContext): Pair<Double, Double>? {
    if (!hasLocationPermission(ctx)) return null
    val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val best = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.PASSIVE_PROVIDER)
        .mapNotNull { p -> runCatching { lm.getLastKnownLocation(p) }.getOrNull() }
        .maxByOrNull { it.time } ?: return null
    return best.latitude to best.longitude
}

@Suppress("DEPRECATION")
internal actual suspend fun placeName(ctx: AppContext, lat: Double, lon: Double): String? = runCatching {
    if (!Geocoder.isPresent()) return null
    val a = Geocoder(ctx, Locale("vi", "VN")).getFromLocation(lat, lon, 1)?.firstOrNull() ?: return null
    listOfNotNull(a.subAdminArea ?: a.locality, a.adminArea).distinct().joinToString(", ").ifBlank { null }
}.getOrNull()

internal actual suspend fun httpGet(url: String): String {
    val c = URL(url).openConnection() as HttpURLConnection
    c.connectTimeout = 10000; c.readTimeout = 10000
    return try { c.inputStream.bufferedReader().readText() } finally { c.disconnect() }
}

internal actual fun onWeatherUpdated(ctx: AppContext) {
    runCatching { ctx.sendBroadcast(Intent("vn.lichviet.widget.MIDNIGHT").setPackage(ctx.packageName)) }
}
