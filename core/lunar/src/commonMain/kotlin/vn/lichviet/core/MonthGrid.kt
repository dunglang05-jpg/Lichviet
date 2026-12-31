package vn.lichviet.core

import kotlin.jvm.JvmField

/** Lưới 6x7 ô của một tháng dương lịch, dùng cho lịch tháng và widget. */
class MonthGrid(month: Int, year: Int, mondayFirst: Boolean) {
    @JvmField val month: Int
    @JvmField val year: Int
    @JvmField val cells: Array<DayInfo>
    @JvmField val inMonth: BooleanArray = BooleanArray(42)

    init {
        this.month = month
        this.year = year
        val first: Int = LunarCalendar.jdFromDate(1, month, year)
        val wd: Int = (first + 1) % 7 // 0 = CN
        val offset: Int = (if (mondayFirst) (wd + 6) % 7 else wd)
        val start: Int = first - offset
        cells = Array(42) { i ->
            val dt: IntArray = LunarCalendar.jdToDate(start + i)
            inMonth[i] = dt[1] == month
            DayInfo.of(dt[0], dt[1], dt[2])
        }
    }

    /** Mô tả tháng âm tương ứng, ví dụ "Tháng 9 – 10 năm Bính Ngọ". */
    fun lunarRange(): String {
        val a: DayInfo = DayInfo.of(1, month, year)
        val b: DayInfo = DayInfo.of(Holidays.daysInMonth(month, year), month, year)
        val ma: String = "" + a.lunarMonth + (if (a.leap) " nhuận" else "")
        val mb: String = "" + b.lunarMonth + (if (b.leap) " nhuận" else "")
        val years: String = (if (a.lunarYear == b.lunarYear) "năm " + b.yearCanChi else a.yearCanChi + " – " + b.yearCanChi)
        return (if (ma == mb) "Tháng " + ma else "Tháng " + ma + " – " + mb) + " " + years
    }
}
