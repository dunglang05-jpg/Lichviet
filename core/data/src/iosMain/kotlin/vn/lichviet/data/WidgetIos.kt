package vn.lichviet.data

import platform.Foundation.NSUserDefaults
import vn.lichviet.widget.WidgetData
import vn.lichviet.widget.WidgetDay
import vn.lichviet.widget.WidgetGrid

/**
 * Chép phần dữ liệu widget cần sang kho chung của nhóm ứng dụng. Chỉ chép tên và ngày sự kiện, không chép ghi chú.
 * Chứng chỉ không có nhóm ứng dụng thì [groups] rỗng và widget chỉ hiện phần lịch.
 */
object WidgetShare {
    fun write(groups: List<String>) {
        val weather = DefaultsStore("weather")
        for (g in groups) {
            val d = NSUserDefaults(suiteName = g)
            DefaultsStore("settings", d).put("mondayFirst" to SettingsRepository.get(IosContext).settings.value.mondayFirst)
            DefaultsStore("events", d).put("list" to EventRepository.encode(EventRepository.get(IosContext).events.value.map { it.copy(note = "") }))
            val to = DefaultsStore("weather", d)
            val at = weather.getLong("at", 0)
            if (at > to.getLong("at", 0)) {
                to.put("json" to weather.getString("json", null), "air" to weather.getString("air", null),
                    "place" to weather.getString("place", null), "at" to at)
            }
            DefaultsStore("widget", d).put("v" to 1)
        }
    }

    /** Ứng dụng đã từng ghi dữ liệu vào nhóm này chưa. */
    fun hasData(group: String): Boolean = DefaultsStore("widget", NSUserDefaults(suiteName = group)).getInt("v", 0) > 0
}

/** Điểm vào cho widget viết bằng Swift. */
object WidgetSource {
    /** Gọi trước mỗi lần dựng widget. null = không có kho chung. */
    fun use(group: String?) {
        iosDefaults = if (group == null) NSUserDefaults.standardUserDefaults else NSUserDefaults(suiteName = group)
    }

    private val monday get() = IosContext.kvStore("settings").getBoolean("mondayFirst", true)
    private fun events() = IosContext.kvStore("events").getString("list", null)?.let { EventRepository.decode(it) } ?: emptyList()

    fun todayJd(): Int = Today.jdAt(nowMillis())
    /** Giây (từ 1970) lúc bắt đầu ngày [jd] theo giờ Việt Nam. */
    fun startOfDay(jd: Int): Double = Today.millisAt(jd, 0) / 1000.0

    fun hasWeather(): Boolean = WeatherRepository.cached(IosContext) != null
    /** Tải lại thời tiết ở vị trí ứng dụng đã lưu, nếu bản đệm đã cũ. */
    @Throws(Exception::class)
    suspend fun refreshWeather() { if (hasWeather()) WeatherRepository.load(IosContext) }

    fun day(jd: Int, atSeconds: Double): WidgetDay = WidgetData.day(jd, (atSeconds * 1000).toLong(), events(), WeatherRepository.cached(IosContext))
    fun week(jd: Int): WidgetGrid = WidgetData.week(jd, monday, WeatherRepository.cached(IosContext))
    fun month(jd: Int): WidgetGrid = WidgetData.month(jd, monday)
}
