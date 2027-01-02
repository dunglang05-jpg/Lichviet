package vn.lichviet.widget

import kotlin.math.roundToInt
import vn.lichviet.core.DayInfo
import vn.lichviet.core.LunarCalendar
import vn.lichviet.core.MonthGrid
import vn.lichviet.data.EventRepository
import vn.lichviet.data.UserEvent
import vn.lichviet.data.Weather

/** Nội dung chữ của bốn widget iPhone; cùng cách trình bày với Widgets.kt của Android. */
class WidgetDay(
    val weekday: String, val solarDay: String, val monthYear: String, val lunar: String, val lunarLine: String,
    val canChi: String, val weather: String?, val title: String, val verdict: String, val hours: String,
    val nen: String, val event: String,
)

/** [style]: 0 thường, 1 đỏ (Chủ nhật, lễ lớn), 2 ngoài tháng, 3 hôm nay. */
class WidgetCell(val head: String, val solar: String, val lunar: String, val style: Int, val icon: String, val max: String, val min: String)

class WidgetGrid(val title: String, val subtitle: String, val heads: List<String>, val cells: List<WidgetCell>)

object WidgetData {
    private val THU = listOf("CN", "T2", "T3", "T4", "T5", "T6", "T7")
    private const val FRESH = 3 * 60 * 60 * 1000L

    private fun t(v: Double) = "${v.roundToInt()}°"
    private fun dayAt(jd: Int): DayInfo = LunarCalendar.jdToDate(jd).let { DayInfo.of(it[0], it[1], it[2]) }
    private fun lunarShort(d: DayInfo) = if (d.lunarDay == 1) "${d.lunarDay}/${d.lunarMonth}" else d.lunarDay.toString()

    private fun weatherLine(w: Weather?, today: DayInfo, now: Long): String? {
        w ?: return null
        val d = w.day(today.solarYear, today.solarMonth, today.solarDay)
        return if (now - w.fetchedAt < FRESH) "${Weather.emoji(w.code, w.isDay)} ${t(w.temp)}" + (d?.let { " · ${t(it.min)}–${t(it.max)}" } ?: "")
        else d?.let { "${Weather.emoji(it.code)} ${t(it.min)}–${t(it.max)}" }
    }

    fun day(jd: Int, now: Long, events: List<UserEvent>, w: Weather?): WidgetDay {
        val d = dayAt(jd)
        val ev = EventRepository.upcoming(events, d.solarDay, d.solarMonth, d.solarYear).firstOrNull()
        val line = d.holidays.firstOrNull()?.name ?: ev?.let { (e, at) ->
            if (at == jd) "Hôm nay: ${e.title}" else "Còn ${at - jd} ngày: ${e.title}"
        } ?: "Tiết ${d.tietKhiCurrent}"
        return WidgetDay(
            weekday = DayInfo.THU[d.weekday].uppercase(),
            solarDay = d.solarDay.toString(),
            monthYear = "Tháng ${d.solarMonth}, ${d.solarYear}",
            lunar = d.lunarText(),
            lunarLine = "${d.lunarText()} âm lịch",
            canChi = "Ngày ${d.dayCanChi}",
            weather = weatherLine(w, d, now),
            title = "${d.dayCanChi} · ${if (d.hoangDao) "Hoàng đạo" else "Hắc đạo"}",
            verdict = "${d.verdict} ${d.starsText()} · ${d.almanac().khongMinh}",
            hours = "Giờ tốt: " + d.hours.filter { it.good }.joinToString(", ") { it.name },
            nen = "Nên: " + d.nenLam.take(3).joinToString(", "),
            event = line,
        )
    }

    fun week(jd: Int, mondayFirst: Boolean, w: Weather?): WidgetGrid {
        val today = dayAt(jd)
        val start = jd - if (mondayFirst) (today.weekday + 6) % 7 else today.weekday
        val days = (0 until 7).map { dayAt(start + it) }
        val a = days.first(); val b = days.last()
        return WidgetGrid(
            title = "Tuần ${a.solarDay}/${a.solarMonth} – ${b.solarDay}/${b.solarMonth}/${b.solarYear}",
            subtitle = "Tháng ${today.lunarMonth}${if (today.leap) " nhuận" else ""} âm lịch, năm ${today.yearCanChi}" +
                (w?.place?.substringBefore(',')?.takeIf { it.isNotBlank() }?.let { " · $it" } ?: ""),
            heads = days.map { THU[it.weekday] },
            cells = days.map { d -> cell(d, jd, true, w?.day(d.solarYear, d.solarMonth, d.solarDay)) },
        )
    }

    fun month(jd: Int, mondayFirst: Boolean): WidgetGrid {
        val today = dayAt(jd)
        val grid = MonthGrid(today.solarMonth, today.solarYear, mondayFirst)
        return WidgetGrid(
            title = "Tháng ${today.solarMonth} · ${today.solarYear}",
            subtitle = grid.lunarRange(),
            heads = if (mondayFirst) THU.drop(1) + THU[0] else THU,
            cells = grid.cells.mapIndexed { i, d -> cell(d, jd, grid.inMonth[i], null) },
        )
    }

    private fun cell(d: DayInfo, todayJd: Int, inMonth: Boolean, f: Weather.Day?) = WidgetCell(
        head = THU[d.weekday], solar = d.solarDay.toString(), lunar = lunarShort(d),
        style = when {
            d.jd == todayJd -> 3
            !inMonth -> 2
            d.weekday == 0 || d.holidays.any { it.major } -> 1
            else -> 0
        },
        icon = f?.let { Weather.emoji(it.code) } ?: "", max = f?.let { t(it.max) } ?: "", min = f?.let { t(it.min) } ?: "",
    )
}
