package vn.lichviet.core.fortune

import kotlin.jvm.JvmField
import vn.lichviet.core.Almanac
import vn.lichviet.core.DayInfo
import vn.lichviet.core.Holidays
import vn.lichviet.core.LunarCalendar

/**
 * Lá số Bát tự (Tứ trụ), viết lại theo cách tính của thư viện lunar-java (6tail, MIT), thuật ngữ tiếng Việt.
 * Giờ sinh nhập theo giờ Việt Nam (UTC+7) được đổi sang UTC+8 trước khi tính.
 */
class BatTu(p: Person) {
    class Pillar {
        @JvmField var can: String = ""
        @JvmField var chi: String = ""
        @JvmField var napAm: String = ""
        @JvmField var hanhCan: String = ""
        @JvmField var hanhChi: String = ""
        @JvmField var thapThanCan: String = ""
        @JvmField var truongSinh: String = ""
        @JvmField val tangCan: MutableList<String> = ArrayList()
        @JvmField val thapThanChi: MutableList<String> = ArrayList()
    }

    @JvmField val pillars: Array<Pillar> // 3 hoặc 4 trụ (không có giờ thì 3)
    @JvmField val hanhCount: IntArray = IntArray(5) // Kim, Thủy, Mộc, Hỏa, Thổ
    @JvmField val nhatChu: String
    @JvmField val hanhNhatChu: String
    @JvmField val daiVan: MutableList<String> = ArrayList()

    init {
        // Giờ Việt Nam + 1 = giờ UTC+8 của bảng tiết khí; không rõ giờ sinh thì lấy giữa trưa.
        val h0 = (if (p.hour < 0) 12 else p.hour) + 1
        val jdn = LunarCalendar.jdFromDate(p.day, p.month, p.year) + h0 / 24
        val h = h0 % 24
        val ngay = LunarCalendar.jdToDate(jdn)
        val sinh = TietKhiBatTu.moc(jdn, h * 3600 + 30 * 60)

        // Trụ năm đổi ở Lập xuân, trụ tháng đổi ở tiết đầu tháng.
        val tiet = TietKhiBatTu.tietTruoc(sinh)
        val thang = (tiet - 21).mod(24) / 2 // 0 = tháng Dần (từ Lập xuân)
        val nam = if (thang == 11 || (thang == 10 && ngay[1] == 1)) ngay[2] - 1 else ngay[2]
        val canNam = (nam - 4).mod(10)
        val chiNam = (nam - 4).mod(12)
        val canThang = (canNam % 5 * 2 + 2 + thang) % 10
        val chiThang = (thang + 2) % 12
        val canNgay = (jdn + 9) % 10
        val chiNgay = (jdn + 1) % 12
        val chiGio = chiCuaGio(h)
        // Giờ Tý đêm (23 giờ) tính can theo ngày hôm sau, trụ ngày vẫn giữ ngày hiện tại.
        val canGio = ((canNgay + (if (h == 23) 1 else 0)) % 5 * 2 + chiGio) % 10

        val tru = arrayListOf(
            pillar(canNam, chiNam, canNgay),
            pillar(canThang, chiThang, canNgay),
            pillar(canNgay, chiNgay, canNgay),
        )
        tru[2].thapThanCan = "Nhật Chủ"
        if (p.hour >= 0) tru.add(pillar(canGio, chiGio, canNgay))
        pillars = tru.toTypedArray()

        // Đếm hành của 8 chữ (4 can, 4 chi) – chỉ đếm, không trọng số
        for (pl in pillars) {
            hanhCount[idx(pl.hanhCan)]++
            hanhCount[idx(pl.hanhChi)]++
        }
        nhatChu = pillars[2].can
        hanhNhatChu = pillars[2].hanhCan

        // Đại vận: dương nam, âm nữ đi thuận; 3 ngày tới tiết kế (hoặc trước) tính 1 năm, 1 giờ (canh) tính 10 ngày.
        val thuan = (canNam % 2 == 0) == p.male
        val dau = if (thuan) sinh else TietKhiBatTu.giaoTiet(tiet)
        val cuoi = if (thuan) TietKhiBatTu.giaoTiet(tiet + 2) else sinh
        val namKhoi = namKhoiVan(ngay, dau, cuoi)
        val giapTy = Almanac.canChiIndex(canThang, chiThang)
        for (i in 1..8) {
            val cc = (giapTy + (if (thuan) i else -i)).mod(60)
            val tuNam = namKhoi + (i - 1) * 10
            val tuoi = tuNam - ngay[2] + 1
            daiVan.add("$tuoi–${tuoi + 9} tuổi: ${CAN_VI[cc % 10]} ${CHI_VI[cc % 12]} ($tuNam)")
        }
    }

    private fun pillar(can: Int, chi: Int, canNgay: Int): Pillar {
        val p = Pillar()
        p.can = CAN_VI[can]
        p.chi = CHI_VI[chi]
        p.hanhCan = Almanac.HANH_CAN[can]
        p.hanhChi = Almanac.HANH_CHI[chi]
        p.napAm = Almanac.napAm(can, chi)
        p.thapThanCan = thapThan(canNgay, can)
        p.truongSinh = TRUONG_SINH[(TRUONG_SINH_LECH[canNgay] + (if (canNgay % 2 == 0) chi else -chi)).mod(12)]
        for (c in TANG_CAN[chi]) {
            p.tangCan.add(CAN_VI[c])
            p.thapThanChi.add(thapThan(canNgay, c))
        }
        return p
    }

    companion object {
        @JvmField val TRU: Array<String> = arrayOf("Năm", "Tháng", "Ngày", "Giờ")

        @JvmField val HANH: Array<String> = arrayOf("Kim", "Thủy", "Mộc", "Hỏa", "Thổ")

        private val CAN_VI = DayInfo.CAN
        private val CHI_VI = DayInfo.CHI

        /** Thập thần: hai mục cho mỗi quan hệ ngũ hành (cùng âm dương, khác âm dương). */
        private val THAP_THAN = arrayOf("Tỷ Kiên", "Kiếp Tài", "Thực Thần", "Thương Quan", "Thiên Tài", "Chính Tài",
            "Thất Sát", "Chính Quan", "Thiên Ấn", "Chính Ấn")

        private val TRUONG_SINH = arrayOf("Trường Sinh", "Mộc Dục", "Quan Đới", "Lâm Quan", "Đế Vượng", "Suy", "Bệnh", "Tử",
            "Mộ", "Tuyệt", "Thai", "Dưỡng")
        private val TRUONG_SINH_LECH = intArrayOf(1, 6, 10, 9, 10, 9, 7, 0, 4, 3)

        /** Can tàng trong 12 chi (Tý..Hợi). */
        private val TANG_CAN = arrayOf(intArrayOf(9), intArrayOf(5, 9, 7), intArrayOf(0, 2, 4), intArrayOf(1),
            intArrayOf(4, 1, 9), intArrayOf(2, 6, 4), intArrayOf(3, 5), intArrayOf(5, 3, 1),
            intArrayOf(6, 8, 4), intArrayOf(7), intArrayOf(4, 7, 3), intArrayOf(8, 0))

        private fun idx(h: String): Int = HANH.indexOf(h)

        private fun thapThan(canNgay: Int, can: Int): String =
            THAP_THAN[(can / 2 - canNgay / 2).mod(5) * 2 + (if (can % 2 == canNgay % 2) 0 else 1)]

        private fun chiCuaGio(gio: Int): Int = (gio + 1) / 2 % 12

        private fun namKhoiVan(sinh: IntArray, dau: Long, cuoi: Long): Int {
            fun canh(t: Long): Int {
                val gio = (t % 86400 / 3600).toInt()
                return if (gio == 23) 11 else chiCuaGio(gio)
            }
            var lechGio = canh(cuoi) - canh(dau)
            var lechNgay = (cuoi / 86400 - dau / 86400).toInt()
            if (lechGio < 0) {
                lechGio += 12
                lechNgay--
            }
            val thangLe = lechGio * 10 / 30
            val tongThang = lechNgay * 4 + thangLe
            // Cộng số năm, tháng rồi số ngày vào ngày sinh; chỉ cần năm của kết quả.
            var ngay = sinh[0]
            var nam = sinh[2] + tongThang / 12
            if (sinh[1] == 2) ngay = minOf(ngay, Holidays.daysInMonth(2, nam))
            val m = sinh[1] - 1 + tongThang % 12
            nam += m / 12
            val thang = m % 12 + 1
            ngay = minOf(ngay, Holidays.daysInMonth(thang, nam))
            return LunarCalendar.jdToDate(LunarCalendar.jdFromDate(ngay, thang, nam) + lechGio * 10 - thangLe * 30)[2]
        }
    }
}
