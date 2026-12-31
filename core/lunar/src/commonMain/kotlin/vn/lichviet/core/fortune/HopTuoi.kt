package vn.lichviet.core.fortune

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic
import vn.lichviet.core.DayInfo

/** Xem hai người hợp nhau: mệnh, thiên can, địa chi, cung phi. Thang điểm 10. */
object HopTuoi {
    @JvmField internal val HANH: Array<String> = arrayOf("Kim", "Thủy", "Mộc", "Hỏa", "Thổ") // Kim sinh Thủy sinh Mộc sinh Hỏa sinh Thổ sinh Kim

    @JvmStatic internal fun hanh(h: String): Int {
        for (i in 0 until 5) if (HANH[i] == h) return i
        return 0
    }

    /** 2 = tương sinh, 1 = bình hòa (cùng hành), -2 = tương khắc. */
    @JvmStatic fun quanHeHanh(a: String, b: String): Int {
        val x: Int = hanh(a); val y: Int = hanh(b)
        if (x == y) return 1
        if ((x + 1) % 5 == y || (y + 1) % 5 == x) return 2
        return -2
    }

    /** Hành sinh ra [h]. */
    @JvmStatic fun sinhRa(h: String): String = HANH[(hanh(h) - 1).mod(5)]
    /** Hành bị [h] khắc. */
    @JvmStatic fun khac(h: String): String = HANH[(hanh(h) + 2).mod(5)]
    /** Hành khắc [h]. */
    @JvmStatic fun biKhac(h: String): String = HANH[(hanh(h) - 2).mod(5)]

    @JvmStatic fun canHop(a: Int, b: Int): Boolean = (a - b).mod(10) == 5
    @JvmStatic fun canXung(a: Int, b: Int): Boolean {
        val d: Int = (a - b).mod(10)
        return d == 4 || d == 6
    }
    @JvmStatic fun tamHop(a: Int, b: Int): Boolean = a != b && (a - b).mod(4) == 0
    @JvmStatic fun lucHop(a: Int, b: Int): Boolean = (a + b).mod(12) == 1
    @JvmStatic fun lucXung(a: Int, b: Int): Boolean = (a - b).mod(12) == 6
    @JvmStatic fun lucHai(a: Int, b: Int): Boolean = (a + b).mod(12) == 7
    @JvmStatic fun tuHanhXung(a: Int, b: Int): Boolean = a != b && (a - b).mod(3) == 0 && !lucXung(a, b)

    /** Kết quả so tuổi: chỉ liệt kê các quan hệ theo quy tắc ngũ hành, can chi, cung phi; không chấm điểm. */
    class Result {
        @JvmField val good: MutableList<String> = ArrayList()
        @JvmField val bad: MutableList<String> = ArrayList()
        @JvmField val neutral: MutableList<String> = ArrayList()
        @JvmField var cungPhiSao: String = "" // sao Bát trạch của cặp cung phi
    }

    @JvmStatic fun compare(a: Person, b: Person): Result {
        val r: Result = Result()
        val mh: Int = quanHeHanh(a.menh(), b.menh())
        val m: String = "Mệnh " + a.menh() + " (" + a.napAm() + ") – " + b.menh() + " (" + b.napAm() + ")"
        if (mh == 2) r.good.add(m + ": tương sinh")
        else if (mh == 1) r.neutral.add(m + ": cùng hành (bình hòa)")
        else r.bad.add(m + ": tương khắc")
        val c: String = "Thiên can " + DayInfo.CAN[a.can] + " – " + DayInfo.CAN[b.can]
        if (canHop(a.can, b.can)) r.good.add(c + ": tương hợp")
        else if (canXung(a.can, b.can)) r.bad.add(c + ": tương xung")
        else r.neutral.add(c + ": không hợp không xung")
        val z: String = "Địa chi " + DayInfo.CHI[a.chi] + " – " + DayInfo.CHI[b.chi]
        if (tamHop(a.chi, b.chi)) r.good.add(z + ": tam hợp")
        else if (lucHop(a.chi, b.chi)) r.good.add(z + ": lục hợp")
        else if (lucXung(a.chi, b.chi)) r.bad.add(z + ": lục xung")
        else if (lucHai(a.chi, b.chi)) r.bad.add(z + ": lục hại")
        else if (tuHanhXung(a.chi, b.chi)) r.bad.add(z + ": cùng nhóm tứ hành xung")
        else if (a.chi == b.chi) r.neutral.add(z + ": cùng tuổi")
        else r.neutral.add(z + ": không hợp không xung")
        val ca: Int = BatTrach.cung(a.lunarYear, a.male); val cb: Int = BatTrach.cung(b.lunarYear, b.male)
        val i: Int = BatTrach.huong(ca).toList().indexOf(BatTrach.PHUONG[cb])
        r.cungPhiSao = BatTrach.HUONG_TEN[i]
        val cp: String = "Cung phi " + BatTrach.CUNG[ca] + " – " + BatTrach.CUNG[cb] + ": " + r.cungPhiSao
        if (i < 4) r.good.add(cp) else r.bad.add(cp)
        return r
    }

    /** Các chi hợp với chi [c] (tam hợp + lục hợp). */
    @JvmStatic fun chiHop(c: Int): String {
        val sb: StringBuilder = StringBuilder()
        for (i in 0 until 12) if (tamHop(c, i) || lucHop(c, i)) {
            if (sb.length > 0) sb.append(", ")
            sb.append(DayInfo.CHI[i])
        }
        return sb.toString()
    }

    @JvmStatic fun chiKy(c: Int): String {
        val sb: StringBuilder = StringBuilder()
        for (i in 0 until 12) if (lucXung(c, i) || lucHai(c, i) || tuHanhXung(c, i)) {
            if (sb.length > 0) sb.append(", ")
            sb.append(DayInfo.CHI[i])
        }
        return sb.toString()
    }

    /** Một tiêu chí trong phép chấm điểm hợp tuổi (0–2 điểm). */
    class Criterion internal constructor(name: String, detail: String, point: Int) {
        @JvmField val name: String
        @JvmField val detail: String
        @JvmField val point: Int
        init { this.name = name; this.detail = detail; this.point = point }
    }

    /**
     * Chấm điểm 10 theo cách các trang lịch vạn niên Việt Nam dùng (ngaydep.com, xem tuổi vợ chồng):
     * 5 tiêu chí mệnh nạp âm, thiên can, địa chi, cung phi bát trạch, thiên mệnh (hành của cung phi), mỗi tiêu chí 0–2 điểm.
     */
    @JvmStatic fun score(a: Person, b: Person): List<Criterion> {
        val r: MutableList<Criterion> = ArrayList()
        val mh: Int = quanHeHanh(a.menh(), b.menh())
        val rel: String = (if (mh == 2) (if (sinhRa(b.menh()) == a.menh()) a.menh() + " sinh " + b.menh() else b.menh() + " sinh " + a.menh()) + " (tương sinh)" else (if (mh == 1) "cùng hành " + a.menh() + " (bình hòa)" else "tương khắc"))
        r.add(Criterion("Mệnh (ngũ hành nạp âm)", a.napAm() + " – " + b.napAm() + ": " + rel, (if (mh == 2) 2 else (if (mh == 1) 1 else 0))))

        val c: String = DayInfo.CAN[a.can] + " – " + DayInfo.CAN[b.can] + ": "
        if (canHop(a.can, b.can)) r.add(Criterion("Thiên can", c + "tương hợp", 2))
        else if (canXung(a.can, b.can)) r.add(Criterion("Thiên can", c + "tương xung", 0))
        else r.add(Criterion("Thiên can", c + "bình thường", 1))

        val z: String = DayInfo.CHI[a.chi] + " – " + DayInfo.CHI[b.chi] + ": "
        if (tamHop(a.chi, b.chi)) r.add(Criterion("Địa chi", z + "tam hợp", 2))
        else if (lucHop(a.chi, b.chi)) r.add(Criterion("Địa chi", z + "lục hợp", 2))
        else if (lucXung(a.chi, b.chi)) r.add(Criterion("Địa chi", z + "lục xung", 0))
        else if (lucHai(a.chi, b.chi)) r.add(Criterion("Địa chi", z + "lục hại", 0))
        else r.add(Criterion("Địa chi", z + "bình thường", 1))

        val ca: Int = BatTrach.cung(a.lunarYear, a.male); val cb: Int = BatTrach.cung(b.lunarYear, b.male)
        val i: Int = BatTrach.huong(ca).toList().indexOf(BatTrach.PHUONG[cb])
        r.add(Criterion("Cung phi (Bát trạch)", BatTrach.CUNG[ca] + " – " + BatTrach.CUNG[cb] + ": " + BatTrach.HUONG_TEN[i] +
              (if (i < 4) " (tốt)" else " (xấu)"), (if (i < 4) 2 else 0)))

        val ha: String = BatTrach.HANH_CUNG[ca]; val hb: String = BatTrach.HANH_CUNG[cb]
        val th: Int = quanHeHanh(ha, hb)
        val t: String = ha + " – " + hb + ": " + (if (th == 2) (if (sinhRa(hb) == ha) ha + " sinh " + hb else hb + " sinh " + ha) + " (tương sinh)" else (if (th == 1) "cùng hành (bình hòa)" else "tương khắc"))
        r.add(Criterion("Thiên mệnh", t, (if (th == 2) 2 else (if (th == 1) 1 else 0))))
        return r
    }

    @JvmStatic fun total(l: List<Criterion>): Int { var s: Int = 0; for (c in l) s += c.point; return s }

    /** Từ 8 điểm: rất hợp · 6–7: hợp · 4–5: trung bình · dưới 4: không hợp. */
    @JvmStatic fun rating(total: Int): String = (if (total >= 8) "Rất hợp" else (if (total >= 6) "Hợp" else (if (total >= 4) "Trung bình" else "Không hợp")))
}
