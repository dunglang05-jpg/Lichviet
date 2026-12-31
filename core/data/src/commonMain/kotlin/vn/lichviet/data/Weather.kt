package vn.lichviet.data

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

/** Số thập phân dùng dấu chấm, để ghép vào địa chỉ web. */
internal fun fixedUs(v: Double, digits: Int): String {
    var p = 1L; repeat(digits) { p *= 10 }
    val n = (abs(v) * p).roundToLong()
    return (if (v < 0 && n != 0L) "-" else "") + "${n / p}." + (n % p).toString().padStart(digits, '0')
}

/** Mã hóa chuỗi để ghép vào địa chỉ web (UTF-8, dấu cách thành "+"). */
internal fun urlEncode(s: String): String = buildString {
    for (b in s.encodeToByteArray()) {
        val c = (b.toInt() and 0xFF).toChar()
        when {
            c in 'a'..'z' || c in 'A'..'Z' || c in '0'..'9' || c in ".-*_" -> append(c)
            c == ' ' -> append('+')
            else -> append('%').append((b.toInt() and 0xFF).toString(16).uppercase().padStart(2, '0'))
        }
    }
}

/** Thời tiết địa phương lấy từ Open-Meteo (miễn phí, không cần khóa), lưu đệm 30 phút. */
data class Weather(
    val place: String,
    val lat: Double,
    val lon: Double,
    val fetchedAt: Long,
    val temp: Double,
    val feels: Double,
    val humidity: Int,
    val wind: Double,
    val gust: Double,
    /** Hướng gió thổi tới, độ (0 = từ phía Bắc). */
    val windDir: Int,
    val uv: Double,
    val code: Int,
    val isDay: Boolean,
    val hours: List<Hour>,
    val days: List<Day>,
    val air: Air? = null,
) {
    /** Chất lượng không khí (Open-Meteo / CAMS). aqi = chỉ số AQI chuẩn Mỹ. */
    data class Air(val aqi: Int, val pm25: Double, val pm10: Double, val o3: Double, val no2: Double, val hours: List<Pair<String, Int>>)
    data class Hour(val time: String, val temp: Double, val code: Int, val rain: Int)
    /** date = yyyy-MM-dd */
    data class Day(val date: String, val max: Double, val min: Double, val code: Int, val rain: Int, val sunrise: String, val sunset: String,
                   val windMax: Double, val gustMax: Double, val windDir: Int, val uvMax: Double)

    fun day(y: Int, m: Int, d: Int): Day? = days.firstOrNull { it.date == "${y.toString().padStart(4, '0')}-${pad2(m)}-${pad2(d)}" }

    /** Trang AccuWeather của địa điểm (mở trong trình duyệt). */
    fun accuweatherUrl(): String =
        "https://www.accuweather.com/vi/search-locations?query=" + urlEncode(place.ifBlank { "${fixedUs(lat, 3)},${fixedUs(lon, 3)}" })

    companion object {
        private val HUONG = listOf("Bắc", "Đông Bắc", "Đông", "Đông Nam", "Nam", "Tây Nam", "Tây", "Tây Bắc")
        /** Tên hướng gió (gió thổi từ hướng này tới). */
        fun direction(deg: Int) = HUONG[(deg / 45f).roundToInt().mod(8)]

        /** Cấp gió Beaufort theo tốc độ km/h. */
        fun beaufort(kmh: Double): Int = listOf(1, 6, 12, 20, 29, 39, 50, 62, 75, 89, 103, 118).indexOfFirst { kmh < it }.let { if (it < 0) 12 else it }
        fun beaufortText(b: Int) = when (b) {
            0 -> "lặng gió"; 1, 2 -> "gió nhẹ"; 3, 4 -> "gió vừa"; 5 -> "gió khá mạnh"; 6, 7 -> "gió mạnh"
            8, 9 -> "gió rất mạnh – cẩn thận"; else -> "gió bão – nguy hiểm"
        }

        fun uvText(uv: Double) = when {
            uv < 3 -> "Thấp"; uv < 6 -> "Trung bình"; uv < 8 -> "Cao"; uv < 11 -> "Rất cao"; else -> "Cực cao"
        }

        /** Mức AQI chuẩn Mỹ (US EPA): tên, màu ARGB, lời khuyên. */
        fun aqiLevel(aqi: Int): Triple<String, Long, String> = when {
            aqi <= 50 -> Triple("Tốt", 0xFF2E9E44, "Không khí trong lành, thoải mái hoạt động ngoài trời.")
            aqi <= 100 -> Triple("Trung bình", 0xFFE0A800, "Người rất nhạy cảm nên hạn chế gắng sức ngoài trời lâu.")
            aqi <= 150 -> Triple("Kém", 0xFFF07C1B, "Người già, trẻ nhỏ, người bệnh hô hấp nên giảm hoạt động ngoài trời.")
            aqi <= 200 -> Triple("Xấu", 0xFFD93025, "Mọi người nên hạn chế ra ngoài, đeo khẩu trang khi đi đường.")
            aqi <= 300 -> Triple("Rất xấu", 0xFF8E3FA5, "Tránh hoạt động ngoài trời, đóng cửa sổ.")
            else -> Triple("Nguy hại", 0xFF7E0023, "Ở trong nhà, dùng máy lọc không khí nếu có.")
        }

        /** Biểu tượng emoji theo mã WMO (dùng cho widget). */
        fun emoji(code: Int, day: Boolean = true): String = when (code) {
            0 -> if (day) "☀️" else "🌙"
            1 -> if (day) "🌤️" else "🌙"
            2 -> "⛅"
            3 -> "☁️"
            45, 48 -> "🌫️"
            in 51..57, 80 -> "🌦️"
            in 61..67, 81, 82 -> "🌧️"
            in 71..77, 85, 86 -> "❄️"
            in 95..99 -> "⛈️"
            else -> "☁️"
        }

        /** Mô tả theo mã thời tiết WMO. */
        fun describe(code: Int): String = when (code) {
            0 -> "Trời quang"
            1 -> "Ít mây"
            2 -> "Có mây"
            3 -> "Nhiều mây"
            45, 48 -> "Sương mù"
            51, 53, 55 -> "Mưa phùn"
            56, 57 -> "Mưa phùn lạnh"
            61 -> "Mưa nhỏ"
            63 -> "Mưa vừa"
            65 -> "Mưa to"
            66, 67 -> "Mưa lạnh"
            71, 73, 75, 77 -> "Tuyết"
            80 -> "Mưa rào nhẹ"
            81 -> "Mưa rào"
            82 -> "Mưa rào rất to"
            85, 86 -> "Mưa tuyết"
            95 -> "Dông"
            96, 99 -> "Dông kèm mưa đá"
            else -> "—"
        }
    }
}

object WeatherRepository {
    private val _state = MutableStateFlow<Weather?>(null)
    val state: StateFlow<Weather?> = _state
    private const val TTL = 30 * 60 * 1000L

    fun hasPermission(ctx: AppContext) = hasLocationPermission(ctx)

    /** Lấy dữ liệu (dùng bản đệm nếu còn mới). Trả về null nếu không có vị trí hoặc lỗi mạng. */
    /** Bản đệm gần nhất (đọc đồng bộ, dùng cho widget). */
    fun cached(ctx: AppContext): Weather? {
        val prefs = ctx.kvStore("weather")
        return prefs.getString("json", null)?.let { runCatching { parse(jsonObject(it), prefs.getString("place", "") ?: "", prefs.getLong("at", 0), prefs.getString("air", null)) }.getOrNull() }
    }

    fun isStale(w: Weather?) = w == null || nowMillis() - w.fetchedAt >= TTL

    suspend fun load(ctx: AppContext, force: Boolean = false): Weather? = withContext(ioDispatcher) {
        val prefs = ctx.kvStore("weather")
        val cached = cached(ctx)
        if (_state.value == null && cached != null) _state.value = cached
        if (!force && cached != null && nowMillis() - cached.fetchedAt < TTL) return@withContext cached
        val loc = currentLocation(ctx) ?: cached?.let { it.lat to it.lon } ?: return@withContext cached
        val url = "https://api.open-meteo.com/v1/forecast?latitude=${fixedUs(loc.first, 4)}&longitude=${fixedUs(loc.second, 4)}" +
            "&current=temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,wind_gusts_10m,wind_direction_10m,uv_index,weather_code,is_day" +
            "&hourly=temperature_2m,weather_code,precipitation_probability&forecast_hours=24" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset," +
            "wind_speed_10m_max,wind_gusts_10m_max,wind_direction_10m_dominant,uv_index_max" +
            "&timezone=auto&forecast_days=7"
        val body = runCatching { httpGet(url) }.getOrNull() ?: return@withContext cached
        val airUrl = "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=${fixedUs(loc.first, 4)}&longitude=${fixedUs(loc.second, 4)}" +
            "&current=us_aqi,pm2_5,pm10,ozone,nitrogen_dioxide&hourly=us_aqi&forecast_hours=24&timezone=auto"
        val airBody = runCatching { httpGet(airUrl) }.getOrNull() ?: prefs.getString("air", null)
        val place = placeName(ctx, loc.first, loc.second) ?: cached?.place ?: ""
        val now = nowMillis()
        val w = runCatching { parse(jsonObject(body), place, now, airBody) }.getOrNull() ?: return@withContext cached
        prefs.put("json" to body, "air" to airBody, "place" to place, "at" to now)
        _state.value = w
        // báo widget vẽ lại với thời tiết mới
        onWeatherUpdated(ctx)
        w
    }

    private fun parseAir(s: String?): Weather.Air? = runCatching {
        val o = jsonObject(s ?: return null)
        val c = o.needObject("current")
        val h = o["hourly"] as? JsonObject
        val hours = h?.let { hh ->
            val t = hh.needArray("time"); val a = hh.needArray("us_aqi")
            (0 until t.size).filter { a[it] !is JsonNull }.map { t.needString(it).substringAfter('T') to a.needInt(it) }
        } ?: emptyList()
        Weather.Air(c.needInt("us_aqi"), c.optDouble("pm2_5", 0.0), c.optDouble("pm10", 0.0), c.optDouble("ozone", 0.0), c.optDouble("nitrogen_dioxide", 0.0), hours)
    }.getOrNull()

    internal fun parse(o: JsonObject, place: String, at: Long, air: String?): Weather {
        val cur = o.needObject("current")
        val h = o.needObject("hourly")
        val ht = h.needArray("time"); val htemp = h.needArray("temperature_2m"); val hc = h.needArray("weather_code")
        val hr = h.optArray("precipitation_probability")
        val hours = (0 until ht.size).map { i ->
            Weather.Hour(ht.needString(i).substringAfter('T'), htemp.needDouble(i), hc.needInt(i), hr?.getOrNull(i).int() ?: 0)
        }
        val d = o.needObject("daily")
        val dt = d.needArray("time")
        val days = (0 until dt.size).map { i ->
            Weather.Day(
                dt.needString(i), d.needArray("temperature_2m_max").needDouble(i), d.needArray("temperature_2m_min").needDouble(i),
                d.needArray("weather_code").needInt(i), d.optArray("precipitation_probability_max")?.getOrNull(i).int() ?: 0,
                d.needArray("sunrise").needString(i).substringAfter('T'), d.needArray("sunset").needString(i).substringAfter('T'),
                d.optArray("wind_speed_10m_max")?.getOrNull(i).double() ?: 0.0, d.optArray("wind_gusts_10m_max")?.getOrNull(i).double() ?: 0.0,
                d.optArray("wind_direction_10m_dominant")?.getOrNull(i).int() ?: 0, d.optArray("uv_index_max")?.getOrNull(i).double() ?: 0.0,
            )
        }
        return Weather(
            place, o.needDouble("latitude"), o.needDouble("longitude"), at,
            cur.needDouble("temperature_2m"), cur.needDouble("apparent_temperature"), cur.needInt("relative_humidity_2m"),
            cur.needDouble("wind_speed_10m"), cur.optDouble("wind_gusts_10m", 0.0), cur.optInt("wind_direction_10m", 0), cur.optDouble("uv_index", 0.0),
            cur.needInt("weather_code"), cur.optInt("is_day", 1) == 1, hours, days, parseAir(air),
        )
    }
}
