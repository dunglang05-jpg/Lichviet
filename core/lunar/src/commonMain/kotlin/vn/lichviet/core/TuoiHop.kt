package vn.lichviet.core

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Chỉ số hợp tuổi (Nhân mệnh): so can chi năm sinh với can chi của ngày, tháng, năm.
 * Công thức của Lịch Việt, mang tính tham khảo:
 *   chi: lục hợp +25, tam hợp +20, xung −30, hình −15, hại −15, phá −10
 *   can: ngũ hợp +15, sinh +10, khắc −10
 *   nạp âm: được sinh +10, đồng hành +5, bị khắc −15, mình khắc −5
 * Bắt đầu 50 điểm, giới hạn 5..95. Tổng = 50% ngày + 25% tháng + 25% năm.
 */
object TuoiHop {
    private val HANH: Array<String> = arrayOf("Mộc", "Hỏa", "Thổ", "Kim", "Thủy")
    private val LUC_HOP: IntArray = intArrayOf(1, 0, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2)
    private val HAI: IntArray = intArrayOf(7, 6, 5, 4, 3, 2, 1, 0, 11, 10, 9, 8)
    private val PHA: IntArray = intArrayOf(9, 4, 11, 6, 1, 8, 3, 10, 5, 0, 7, 2)

    class Result internal constructor(score: Int, reasons: List<String>) {
        @JvmField val score: Int
        @JvmField val reasons: List<String>
        init {
            this.score = score
            this.reasons = reasons
        }
    }

    class Report internal constructor(day: Result, month: Result, year: Result) {
        @JvmField val day: Result
        @JvmField val month: Result
        @JvmField val year: Result
        @JvmField val total: Int
        init {
            this.day = day
            this.month = month
            this.year = year
            this.total = (day.score * 0.5f + month.score * 0.25f + year.score * 0.25f).roundToInt()
        }
    }

    private fun hanhIdx(h: String): Int {
        for (i in 0 until 5) if (HANH[i] == h) return i
        return -1
    }

    private fun napHanh(can: Int, chi: Int): String {
        val n: String = AlmanacData.NAP_AM[Almanac.canChiIndex(can, chi)]
        return n.substring(n.lastIndexOf(' ') + 1)
    }

    private fun hinh(a: Int, b: Int): Boolean {
        if (a == b) return a == 4 || a == 6 || a == 9 || a == 11 // tự hình Thìn, Ngọ, Dậu, Hợi
        val groups: Array<IntArray> = arrayOf(intArrayOf(0, 3), intArrayOf(2, 5, 8), intArrayOf(1, 10, 7))
        for (g in groups) {
            var ia: Boolean = false; var ib: Boolean = false
            for (x in g) { ia = ia or (x == a); ib = ib or (x == b) }
            if (ia && ib) return true
        }
        return false
    }

    /** So tuổi (canTuoi, chiTuoi) với một can chi. */
    @JvmStatic fun compare(canTuoi: Int, chiTuoi: Int, can: Int, chi: Int): Result {
        var s: Int = 50
        val r: MutableList<String> = ArrayList()
        val ten: String = DayInfo.CAN[can] + " " + DayInfo.CHI[chi]
        if (LUC_HOP[chiTuoi] == chi) { s += 25; r.add("Lục hợp " + DayInfo.CHI[chiTuoi] + " – " + DayInfo.CHI[chi]) } else if (chiTuoi % 4 == chi % 4 && chiTuoi != chi) { s += 20; r.add("Tam hợp " + DayInfo.CHI[chiTuoi] + " – " + DayInfo.CHI[chi]) }
        if ((chiTuoi + 6) % 12 == chi) { s -= 30; r.add("Xung " + DayInfo.CHI[chiTuoi] + " – " + DayInfo.CHI[chi]) }
        if (hinh(chiTuoi, chi)) { s -= 15; r.add("Hình " + DayInfo.CHI[chiTuoi] + " – " + DayInfo.CHI[chi]) }
        if (HAI[chiTuoi] == chi) { s -= 15; r.add("Hại " + DayInfo.CHI[chiTuoi] + " – " + DayInfo.CHI[chi]) }
        if (PHA[chiTuoi] == chi) { s -= 10; r.add("Phá " + DayInfo.CHI[chiTuoi] + " – " + DayInfo.CHI[chi]) }

        if ((canTuoi + 5) % 10 == can) { s += 15; r.add("Thiên can hợp " + DayInfo.CAN[canTuoi] + " – " + DayInfo.CAN[can]) }
        val ht: Int = hanhIdx(Almanac.HANH_CAN[canTuoi]); val hc: Int = hanhIdx(Almanac.HANH_CAN[can])
        if ((hc + 1) % 5 == ht) { s += 10; r.add("Can " + DayInfo.CAN[can] + " sinh can tuổi") } else if ((hc + 2) % 5 == ht) { s -= 10; r.add("Can " + DayInfo.CAN[can] + " khắc can tuổi") }

        val nt: String = napHanh(canTuoi, chiTuoi); val nd: String = napHanh(can, chi)
        val a: Int = hanhIdx(nt); val b: Int = hanhIdx(nd)
        if ((b + 1) % 5 == a) { s += 10; r.add(nd + " sinh " + nt + " (nạp âm)") } else if (a == b) { s += 5; r.add("Cùng hành " + nt + " (nạp âm)") } else if ((b + 2) % 5 == a) { s -= 15; r.add(nd + " khắc " + nt + " (nạp âm)") } else if ((a + 2) % 5 == b) { s -= 5; r.add(nt + " khắc " + nd + " (nạp âm)") }

        if (r.isEmpty()) r.add("Không hợp không xung với " + ten)
        return Result(max(5, min(95, s)), r)
    }

    /** Báo cáo cho một ngày với tuổi theo năm sinh âm lịch. */
    @JvmStatic fun report(birthLunarYear: Int, d: DayInfo): Report {
        val ct: Int = (birthLunarYear + 6) % 10; val zt: Int = (birthLunarYear + 8) % 12
        val monthCan: Int = (d.lunarYear * 12 + d.lunarMonth + 3) % 10; val monthChi: Int = (d.lunarMonth + 1) % 12
        val yearCan: Int = (d.lunarYear + 6) % 10; val yearChi: Int = (d.lunarYear + 8) % 12
        return Report(
            compare(ct, zt, d.dayCan, d.dayChi),
            compare(ct, zt, monthCan, monthChi),
            compare(ct, zt, yearCan, yearChi))
    }

    @JvmStatic fun tuoiName(birthLunarYear: Int): String = DayInfo.CAN[(birthLunarYear + 6) % 10] + " " + DayInfo.CHI[(birthLunarYear + 8) % 12]
}
