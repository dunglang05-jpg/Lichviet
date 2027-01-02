package vn.lichviet.core

import kotlin.jvm.JvmStatic
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * Thuật toán âm lịch Việt Nam (múi giờ UTC+7) theo phương pháp thiên văn của Hồ Ngọc Đức.
 * Mọi hàm đều thuần Java, không phụ thuộc Android.
 */
object LunarCalendar {
    const val TZ: Double = 7.0

    private fun INT(d: Double): Int = floor(d).toInt()

    /** Số ngày Julian (JDN) của ngày dương lịch. */
    @JvmStatic fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a: Int = (14 - mm) / 12
        val y: Int = yy + 4800 - a
        val m: Int = mm + 12 * a - 3
        var jd: Int = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        if (jd < 2299161) {
            jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
        }
        return jd
    }

    /** Ngược lại: JDN -> {ngày, tháng, năm} dương lịch. */
    @JvmStatic fun jdToDate(jd: Int): IntArray {
        val a: Int; var b: Int; var c: Int
        if (jd > 2299160) {
            a = jd + 32044
            b = (4 * a + 3) / 146097
            c = a - (b * 146097) / 4
        } else {
            b = 0
            c = jd + 32082
        }
        val d: Int = (4 * c + 3) / 1461
        val e: Int = c - (1461 * d) / 4
        val m: Int = (5 * e + 2) / 153
        val day: Int = e - (153 * m + 2) / 5 + 1
        val month: Int = m + 3 - 12 * (m / 10)
        val year: Int = b * 100 + d - 4800 + m / 10
        return intArrayOf(day, month, year)
    }

    /** Thời điểm trăng mới thứ k (JD, UT). */
    @JvmStatic fun newMoon(k: Int): Double {
        val T: Double = k / 1236.85
        val T2: Double = T * T
        val T3: Double = T2 * T
        val dr: Double = PI / 180
        var Jd1: Double = 2415020.75933 + 29.53058868 * k + 0.0001178 * T2 - 0.000000155 * T3
        Jd1 = Jd1 + 0.00033 * sin((166.56 + 132.87 * T - 0.009173 * T2) * dr)
        val M: Double = 359.2242 + 29.10535608 * k - 0.0000333 * T2 - 0.00000347 * T3
        val Mpr: Double = 306.0253 + 385.81691806 * k + 0.0107306 * T2 + 0.00001236 * T3
        val F: Double = 21.2964 + 390.67050646 * k - 0.0016528 * T2 - 0.00000239 * T3
        var C1: Double = (0.1734 - 0.000393 * T) * sin(M * dr) + 0.0021 * sin(2 * dr * M)
        C1 = C1 - 0.4068 * sin(Mpr * dr) + 0.0161 * sin(dr * 2 * Mpr)
        C1 = C1 - 0.0004 * sin(dr * 3 * Mpr)
        C1 = C1 + 0.0104 * sin(dr * 2 * F) - 0.0051 * sin(dr * (M + Mpr))
        C1 = C1 - 0.0074 * sin(dr * (M - Mpr)) + 0.0004 * sin(dr * (2 * F + M))
        C1 = C1 - 0.0004 * sin(dr * (2 * F - M)) - 0.0006 * sin(dr * (2 * F + Mpr))
        C1 = C1 + 0.0010 * sin(dr * (2 * F - Mpr)) + 0.0005 * sin(dr * (2 * Mpr + M))
        var deltat: Double
        if (T < -11) {
            deltat = 0.001 + 0.000839 * T + 0.0002261 * T2 - 0.00000845 * T3 - 0.000000081 * T * T3
        } else {
            deltat = -0.000278 + 0.000265 * T + 0.000262 * T2
        }
        return Jd1 + C1 - deltat
    }

    /** Kinh độ Mặt Trời (radian) tại thời điểm JD. */
    @JvmStatic fun sunLongitude(jdn: Double): Double {
        val T: Double = (jdn - 2451545.0) / 36525
        val T2: Double = T * T
        val dr: Double = PI / 180
        val M: Double = 357.52910 + 35999.05030 * T - 0.0001559 * T2 - 0.00000048 * T * T2
        val L0: Double = 280.46645 + 36000.76983 * T + 0.0003032 * T2
        var DL: Double = (1.914600 - 0.004817 * T - 0.000014 * T2) * sin(dr * M)
        DL = DL + (0.019993 - 0.000101 * T) * sin(dr * 2 * M) + 0.000290 * sin(dr * 3 * M)
        var L: Double = L0 + DL
        L = L * dr
        L = L - PI * 2 * (INT(L / (PI * 2)))
        return L
    }

    /** Kinh độ Mặt Trời theo độ [0,360) lúc 0h địa phương của ngày JDN (UTC+7). */
    @JvmStatic fun sunLongitudeDeg(dayNumber: Int, hourOfDay: Double): Double {
        val jd: Double = dayNumber - 0.5 - TZ / 24.0 + hourOfDay / 24.0
        return sunLongitude(jd) * 180.0 / PI
    }

    private fun getSunLongitude(dayNumber: Int, tz: Double): Int = INT(sunLongitude(dayNumber - 0.5 - tz / 24.0) / PI * 6)

    private fun getNewMoonDay(k: Int, tz: Double): Int = INT(newMoon(k) + 0.5 + tz / 24)

    private fun getLunarMonth11(yy: Int, tz: Double): Int {
        val off: Double = jdFromDate(31, 12, yy) - 2415021.076998695
        val k: Int = INT(off / 29.530588853)
        var nm: Int = getNewMoonDay(k, tz)
        val sunLong: Int = getSunLongitude(nm, tz)
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1, tz)
        }
        return nm
    }

    private fun getLeapMonthOffset(a11: Int, tz: Double): Int {
        val k: Int = INT((a11 - 2415021.076998695) / 29.530588853 + 0.5)
        var last: Int
        var i: Int = 1
        var arc: Int = getSunLongitude(getNewMoonDay(k + i, tz), tz)
        do {
            last = arc
            i++
            arc = getSunLongitude(getNewMoonDay(k + i, tz), tz)
        } while (arc != last && i < 14)
        return i - 1
    }

    /** Dương -> âm. Trả về {ngày, tháng, năm, nhuận(0/1)}. */
    @JvmStatic fun solarToLunar(dd: Int, mm: Int, yy: Int): IntArray {
        val tz: Double = TZ
        val dayNumber: Int = jdFromDate(dd, mm, yy)
        val k: Int = INT((dayNumber - 2415021.076998695) / 29.530588853)
        var monthStart: Int = getNewMoonDay(k + 1, tz)
        if (monthStart > dayNumber) {
            monthStart = getNewMoonDay(k, tz)
        }
        var a11: Int = getLunarMonth11(yy, tz)
        var b11: Int = a11
        var lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = yy
            a11 = getLunarMonth11(yy - 1, tz)
        } else {
            lunarYear = yy + 1
            b11 = getLunarMonth11(yy + 1, tz)
        }
        val lunarDay: Int = dayNumber - monthStart + 1
        val diff: Int = (monthStart - a11) / 29
        var lunarLeap: Int = 0
        var lunarMonth: Int = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff: Int = getLeapMonthOffset(a11, tz)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) {
                    lunarLeap = 1
                }
            }
        }
        if (lunarMonth > 12) {
            lunarMonth = lunarMonth - 12
        }
        if (lunarMonth >= 11 && diff < 4) {
            lunarYear -= 1
        }
        return intArrayOf(lunarDay, lunarMonth, lunarYear, lunarLeap)
    }

    /** Âm -> dương. Trả về {ngày, tháng, năm} hoặc {0,0,0} nếu không hợp lệ. */
    @JvmStatic fun lunarToSolar(lunarDay: Int, lunarMonth: Int, lunarYear: Int, lunarLeap: Int): IntArray {
        val tz: Double = TZ
        var a11: Int; var b11: Int
        if (lunarMonth < 11) {
            a11 = getLunarMonth11(lunarYear - 1, tz)
            b11 = getLunarMonth11(lunarYear, tz)
        } else {
            a11 = getLunarMonth11(lunarYear, tz)
            b11 = getLunarMonth11(lunarYear + 1, tz)
        }
        val k: Int = INT(0.5 + (a11 - 2415021.076998695) / 29.530588853)
        var off: Int = lunarMonth - 11
        if (off < 0) {
            off += 12
        }
        if (b11 - a11 > 365) {
            val leapOff: Int = getLeapMonthOffset(a11, tz)
            var leapMonth: Int = leapOff - 2
            if (leapMonth < 0) {
                leapMonth += 12
            }
            if (lunarLeap != 0 && lunarMonth != leapMonth) {
                return intArrayOf(0, 0, 0)
            } else if (lunarLeap != 0 || off >= leapOff) {
                off += 1
            }
        }
        val monthStart: Int = getNewMoonDay(k + off, tz)
        return jdToDate(monthStart + lunarDay - 1)
    }

    /** Tháng nhuận của năm âm (0 nếu không nhuận). */
    @JvmStatic fun leapMonthOf(lunarYear: Int): Int {
        val tz: Double = TZ
        val a11: Int = getLunarMonth11(lunarYear - 1, tz)
        val b11: Int = getLunarMonth11(lunarYear, tz)
        if (b11 - a11 > 365) {
            val leapOff: Int = getLeapMonthOffset(a11, tz)
            var m: Int = leapOff - 2
            if (m <= 0) {
                m += 12
            }
            return m
        }
        return 0
    }

    /** Số ngày của tháng âm (29 hoặc 30) khi biết ngày bắt đầu tháng ở dạng JDN. */
    @JvmStatic fun monthLength(jdStartOfLunarMonth: Int): Int {
        val k: Int = INT((jdStartOfLunarMonth - 2415021.076998695) / 29.530588853 + 0.5)
        val a: Int = getNewMoonDay(k, TZ)
        val b: Int = getNewMoonDay(k + 1, TZ)
        return b - a
    }

    /** Tuổi trăng (ngày) tại thời điểm JD (UT), tính từ lần trăng mới gần nhất. */
    @JvmStatic fun moonAge(jdUt: Double): Double {
        val k: Int = INT((jdUt - 2415021.076998695) / 29.530588853)
        var nm: Double = newMoon(k)
        if (nm > jdUt) {
            nm = newMoon(k - 1)
        }
        return jdUt - nm
    }

    /** JD (UT) của lần trăng mới thứ k gần nhất sau hoặc tại thời điểm jdUt, theo chỉ số. */
    @JvmStatic fun newMoonIndexAtOrBefore(jdUt: Double): Int {
        var k: Int = INT((jdUt - 2415021.076998695) / 29.530588853)
        if (newMoon(k) > jdUt) {
            k -= 1
        }
        return k
    }

    /** Chuyển JD (UT) sang JDN địa phương UTC+7. */
    @JvmStatic fun jdUtToLocalDay(jdUt: Double): Int = INT(jdUt + 0.5 + TZ / 24.0)
}
