package vn.lichviet.core

import kotlin.test.Test
import kotlin.test.assertEquals
import vn.lichviet.core.fortune.BatTu
import vn.lichviet.core.fortune.Numerology
import vn.lichviet.core.fortune.Person
import vn.lichviet.core.fortune.TuVi

/**
 * Chạy trên cả Android (jvm) và iOS: gom kết quả của nhiều ngày, nhiều người thành một mã băm rồi so với
 * mã đã chốt. Mã chốt lấy từ bản đã đối chiếu khớp hoàn toàn với lõi Java cũ (bản 0.15.1).
 * Chỉ đổi mã chốt khi cố ý đổi cách tính.
 */
class KetQuaMauTest {
    private class Bam {
        private var h = -0x340d631b7bdddcdbL // FNV-1a 64 bit
        fun them(vararg x: Any?) {
            for (o in x) for (c in "$o|") h = (h xor c.code.toLong()) * 0x100000001b3L
        }
        override fun toString() = h.toULong().toString(16)
    }

    private fun moiNgay(buoc: Int, f: (Int, Int, Int) -> Unit) {
        val cuoi = LunarCalendar.jdFromDate(31, 12, 2100)
        for (jd in LunarCalendar.jdFromDate(1, 1, 1900)..cuoi step buoc) {
            val t = LunarCalendar.jdToDate(jd)
            f(t[0], t[1], t[2])
        }
    }

    @Test fun amLichMoiNgay() {
        val b = Bam()
        moiNgay(1) { d, m, y -> LunarCalendar.solarToLunar(d, m, y).forEach { b.them(it) } }
        assertEquals("52b12f2b7d0a52cd", b.toString())
    }

    @Test fun thongTinNgay() {
        val b = Bam()
        moiNgay(11) { d, m, y ->
            val i = DayInfo.of(d, m, y)
            b.them(i.lunarFull(), i.dayCanChi, i.monthCanChi, i.truc, i.than12, i.tu, i.tietKhiToday, i.tietKhiCurrent,
                i.score, i.goodHoursText(), i.luuY.joinToString(), i.holidays.joinToString { it.name })
            val a = i.almanac()
            b.them(a.goodStars.joinToString { it.name }, a.badStars.joinToString { it.name }, a.kyNhat.joinToString { it.name },
                a.khongMinh, a.quanHeCanChi, a.huongText())
        }
        assertEquals("c7e88761ad26870", b.toString())
    }

    @Test fun tietKhiToiPhut() {
        val b = Bam()
        moiNgay(15) { d, m, y ->
            val t = TietKhi(d, m, y)
            b.them(t.name, TietKhi.formatLocal(t.startJdLocal), TietKhi.formatLocal(t.nextJdLocal), t.dayInTerm, t.monthCanChi)
        }
        assertEquals("31723ef3b02737a6", b.toString())
    }

    @Test fun batTuVaTuVi() {
        val b = Bam()
        var k = 0
        moiNgay(53) { d, m, y ->
            k++
            val nam = k % 2 == 0
            val t = BatTu(Person("An", nam, d, m, y, k % 25 - 1))
            for (p in t.pillars) b.them(p.can, p.chi, p.napAm, p.thapThanCan, p.truongSinh, p.tangCan.joinToString(), p.thapThanChi.joinToString())
            b.them(t.daiVan.joinToString())
            val ls = TuVi.lap("An", nam, d, m, y, k % 12)
            for (c in ls.cung) b.them(c.canChi, c.tenCung, c.tuan, c.triet, c.sao.joinToString { "${it.ten} ${it.mieuVuong} ${it.tuHoa}" })
            b.them(TuVi.cachCuc(ls).joinToString { it.ten + it.dieuKien })
        }
        assertEquals("40761dc55a7ae96e", b.toString())
    }

    @Test fun boDauTiengViet() {
        assertEquals("NGUYEN THI YEN DO", Numerology.plain("Nguyễn Thị Yến Đỗ"))
        assertEquals("NGUYEN", Numerology.plain("Nguye\u0302\u0303n"))
        assertEquals("AAAAAEEEEEIIIIIOOOOOUUUUUYYYYY", Numerology.plain("àáảãạèéẻẽẹìíỉĩịòóỏõọùúủũụỳýỷỹỵ"))
    }
}
