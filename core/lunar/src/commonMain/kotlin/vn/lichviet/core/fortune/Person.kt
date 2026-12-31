package vn.lichviet.core.fortune

import kotlin.jvm.JvmField
import vn.lichviet.core.Almanac
import vn.lichviet.core.DayInfo
import vn.lichviet.core.LunarCalendar

/** Một người để xem tử vi: tên, giới tính và ngày sinh dương lịch. */
class Person {
    @JvmField val name: String
    @JvmField val male: Boolean
    @JvmField val day: Int
    @JvmField val month: Int
    @JvmField val year: Int // dương lịch
    @JvmField val lunarDay: Int
    @JvmField val lunarMonth: Int
    @JvmField val lunarYear: Int
    @JvmField val can: Int
    @JvmField val chi: Int // can chi năm sinh âm lịch
    /** Giờ sinh 0..23 (giờ Việt Nam), -1 nếu không rõ. */
    @JvmField val hour: Int

    constructor(name: String?, male: Boolean, day: Int, month: Int, year: Int) : this(name, male, day, month, year, -1)

    constructor(name: String?, male: Boolean, day: Int, month: Int, year: Int, hour: Int) {
        this.hour = hour
        this.name = name?.trim() ?: ""
        this.male = male
        this.day = day
        this.month = month
        this.year = year
        val l: IntArray = LunarCalendar.solarToLunar(day, month, year)
        lunarDay = l[0]
        lunarMonth = l[1]
        lunarYear = l[2]
        can = (lunarYear + 6).mod(10)
        chi = (lunarYear + 8).mod(12)
    }

    /** Tuổi mụ (tuổi âm) trong năm âm lịch [y]. */
    fun tuoiMu(y: Int): Int = y - lunarYear + 1

    fun canChi(): String = DayInfo.CAN[can] + " " + DayInfo.CHI[chi]
    fun conGiap(): String = DayInfo.CON_GIAP[chi]
    fun napAm(): String = Almanac.napAm(can, chi)
    fun menh(): String = Almanac.hanhNapAm(can, chi)
    fun gioi(): String = (if (male) "Nam" else "Nữ")
}
