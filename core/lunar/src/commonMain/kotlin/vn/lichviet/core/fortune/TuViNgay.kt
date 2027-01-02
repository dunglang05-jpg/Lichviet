package vn.lichviet.core.fortune

import kotlin.jvm.JvmField
import vn.lichviet.core.Almanac
import vn.lichviet.core.DayInfo

/** Quan hệ giữa tuổi và một ngày: chỉ liệt kê theo quy tắc can chi, nạp âm; không chấm điểm, không ngẫu nhiên. */
class TuViNgay(p: Person, d: DayInfo) {
    @JvmField val tot: MutableList<String> = ArrayList()
    @JvmField val xau: MutableList<String> = ArrayList()
    @JvmField val gioTot: String

    init {
        val z: String = "Ngày " + DayInfo.CHI[d.dayChi] + " với tuổi " + DayInfo.CHI[p.chi]
        if (HopTuoi.tamHop(p.chi, d.dayChi)) tot.add(z + ": tam hợp")
        else if (HopTuoi.lucHop(p.chi, d.dayChi)) tot.add(z + ": lục hợp")
        else if (HopTuoi.lucXung(p.chi, d.dayChi)) xau.add(z + ": lục xung")
        else if (HopTuoi.lucHai(p.chi, d.dayChi)) xau.add(z + ": lục hại")
        val hn: String = Almanac.hanhNapAm(d.dayCan, d.dayChi)
        val mh: Int = HopTuoi.quanHeHanh(p.menh(), hn)
        if (mh == 2) tot.add("Hành ngày (" + hn + ") tương sinh mệnh " + p.menh())
        else if (mh == -2) xau.add("Hành ngày (" + hn + ") tương khắc mệnh " + p.menh())
        if (HopTuoi.canHop(p.can, d.dayCan)) tot.add("Can ngày " + DayInfo.CAN[d.dayCan] + " hợp can tuổi " + DayInfo.CAN[p.can])
        else if (HopTuoi.canXung(p.can, d.dayCan)) xau.add("Can ngày " + DayInfo.CAN[d.dayCan] + " xung can tuổi " + DayInfo.CAN[p.can])
        val g: StringBuilder = StringBuilder()
        for (h in d.hours) if (h.good) {
            if (g.length > 0) g.append(", ")
            g.append(h.name).append(" (").append(h.range).append(")")
        }
        gioTot = g.toString()
    }
}
