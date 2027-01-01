package vn.lichviet.data

import vn.lichviet.core.DayInfo
import vn.lichviet.core.LunarCalendar

/** Ngày hiện tại theo giờ Việt Nam (âm lịch luôn tính theo UTC+7, Việt Nam không đổi giờ mùa hè). */
object Today {
    private const val DAY = 86_400_000L
    private const val VN_OFFSET = 7 * 3_600_000L

    /** Số ngày Julius của 1/1/1970. */
    const val EPOCH_JD = 2440588

    private fun localMillis() = nowMillis() + VN_OFFSET

    /** {ngày, tháng, năm} */
    fun ymd(): IntArray = ymdAt(nowMillis())

    internal fun ymdAt(utcMillis: Long): IntArray =
        LunarCalendar.jdToDate(jdAt(utcMillis))

    /** Số ngày Julius theo giờ Việt Nam tại một thời điểm. */
    fun jdAt(utcMillis: Long): Int = (utcMillis + VN_OFFSET).floorDiv(DAY).toInt() + EPOCH_JD

    /** Thời điểm (mili-giây UTC) của [hour] giờ Việt Nam trong ngày [jd]. */
    fun millisAt(jd: Int, hour: Int): Long = (jd - EPOCH_JD) * DAY - VN_OFFSET + hour * 3_600_000L

    /** Giờ hiện tại 0..23. */
    fun hour(): Int = (localMillis().mod(DAY) / 3_600_000L).toInt()

    fun info(): DayInfo = ymd().let { DayInfo.of(it[0], it[1], it[2]) }

    /** Mili-giây tới 00:00:05 ngày mai (giờ VN). */
    fun millisToNextMidnight(): Long = DAY - localMillis().mod(DAY) + 5_000L
}
