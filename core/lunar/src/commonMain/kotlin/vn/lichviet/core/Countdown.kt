package vn.lichviet.core

import kotlin.jvm.JvmStatic
import kotlin.math.min

/** Đếm ngược đến các ngày âm lịch (Tết, rằm, ngày giỗ...). */
object Countdown {
    /** JDN của lần tới (>= hôm nay) của ngày âm lịch lặp hằng năm. Ngày 30 không có thì lùi về 29. */
    @JvmStatic fun nextLunarYearly(lunarDay: Int, lunarMonth: Int, fromD: Int, fromM: Int, fromY: Int): Int {
        val fromJd: Int = LunarCalendar.jdFromDate(fromD, fromM, fromY)
        val ly: Int = LunarCalendar.solarToLunar(fromD, fromM, fromY)[2]
        for (y in ly..(ly + 2)) {
            val jd: Int = lunarToJd(lunarDay, lunarMonth, y)
            if (jd >= fromJd) return jd
        }
        return -1
    }

    /** JDN của ngày âm lịch trong năm âm cho trước; ngày 30 thiếu thì trả ngày cuối tháng. */
    @JvmStatic fun lunarToJd(lunarDay: Int, lunarMonth: Int, lunarYear: Int): Int {
        val s: IntArray = LunarCalendar.lunarToSolar(1, lunarMonth, lunarYear, 0)
        val start: Int = LunarCalendar.jdFromDate(s[0], s[1], s[2])
        val len: Int = LunarCalendar.monthLength(start)
        val day: Int = min(lunarDay, len)
        return start + day - 1
    }

    /** Số ngày từ hôm nay đến Tết Nguyên đán sắp tới (0 nếu hôm nay là mùng 1 Tết). */
    @JvmStatic fun daysToTet(d: Int, m: Int, y: Int): Int {
        val next: Int = nextLunarYearly(1, 1, d, m, y)
        return next - LunarCalendar.jdFromDate(d, m, y)
    }

    /** JDN lần tới của ngày dương lặp hằng năm (29/2 ở năm không nhuận -> 28/2). */
    @JvmStatic fun nextSolarYearly(day: Int, month: Int, fromD: Int, fromM: Int, fromY: Int): Int {
        val fromJd: Int = LunarCalendar.jdFromDate(fromD, fromM, fromY)
        for (y in fromY..(fromY + 1)) {
            val dd: Int = min(day, Holidays.daysInMonth(month, y))
            val jd: Int = LunarCalendar.jdFromDate(dd, month, y)
            if (jd >= fromJd) return jd
        }
        return -1
    }
}
