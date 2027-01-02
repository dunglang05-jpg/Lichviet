package vn.lichviet.data

internal expect fun hasLocationPermission(ctx: AppContext): Boolean

/** Vĩ độ, kinh độ gần nhất máy biết; null nếu chưa có quyền hoặc chưa định vị được. */
internal expect suspend fun currentLocation(ctx: AppContext): Pair<Double, Double>?

/** Tên địa phương tiếng Việt, null nếu không tra được. */
internal expect suspend fun placeName(ctx: AppContext, lat: Double, lon: Double): String?

/** Tải văn bản; ném lỗi nếu mất mạng hoặc máy chủ báo lỗi. */
internal expect suspend fun httpGet(url: String): String

/** Báo cho widget vẽ lại khi có thời tiết mới. */
internal expect fun onWeatherUpdated(ctx: AppContext)
