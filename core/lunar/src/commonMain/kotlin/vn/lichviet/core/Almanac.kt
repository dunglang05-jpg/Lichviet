package vn.lichviet.core

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic

/**
 * Thông tin xem ngày chi tiết (lịch vạn niên): sao tốt/xấu theo Ngọc Hạp Thông Thư, ngày kỵ,
 * Khổng Minh lục diệu, giờ xuất hành Lý Thuần Phong, ngũ hành nạp âm, tuổi xung, Bành Tổ bách kỵ,
 * hướng Hạc thần. Lấy qua {@link DayInfo#almanac()}.
 */
class Almanac internal constructor(d: DayInfo, lastDayOfMonth: Boolean, monthCan: Int, monthChi: Int, yearCan: Int, yearChi: Int) {
    class Star internal constructor(name: String, desc: String, good: Boolean) {
        @JvmField val name: String
        @JvmField val desc: String
        @JvmField val good: Boolean
        init {
            this.name = name
            this.desc = desc
            this.good = good
        }
    }

    class KyNhat internal constructor(name: String, desc: String) {
        @JvmField val name: String
        @JvmField val desc: String
        init {
            this.name = name
            this.desc = desc
        }
    }

    class XuatHanhHour internal constructor(chi: String, range: String, idx: Int) {
        @JvmField val chi: String
        @JvmField val range: String
        @JvmField val name: String
        @JvmField val desc: String
        @JvmField val good: Boolean
        init {
            this.chi = chi
            this.range = range
            this.name = XUAT_HANH[idx]
            this.desc = XUAT_HANH_DESC[idx]
            this.good = XUAT_HANH_TOT[idx]
        }
    }

    // ---- Kết quả ----
    @JvmField val goodStars: List<Star>
    @JvmField val badStars: List<Star>
    @JvmField val kyNhat: List<KyNhat>
    @JvmField val khongMinh: String
    @JvmField val khongMinhDesc: String
    @JvmField val khongMinhTot: Boolean
    @JvmField val xuatHanh: List<XuatHanhHour>
    @JvmField val napAmNgay: String
    @JvmField val napAmThang: String
    @JvmField val napAmNam: String
    @JvmField val hanhNgay: String // hành nạp âm của ngày
    @JvmField val quanHeCanChi: String // vd "Chi sinh Can (Thủy sinh Mộc) – Nghĩa nhật, cát"
    @JvmField val quanHeTot: Boolean
    @JvmField val tuoiXung: String
    @JvmField val tuoiNgoaiLe: String
    @JvmField val hopXung: String
    @JvmField val tamSat: String
    @JvmField val banhToCan: String
    @JvmField val banhToChi: String
    @JvmField val hyThan: String
    @JvmField val taiThan: String
    @JvmField val hacThan: String

    init {
        val cc: Int = canChiIndex(d.dayCan, d.dayChi)
        val lm: Int = d.lunarMonth; val ld: Int = d.lunarDay

        val g: MutableList<Star> = ArrayList(); val b: MutableList<Star> = ArrayList()
        for (i in 0 until AlmanacData.STAR_NAME.size) {
            if (((AlmanacData.STAR_MASK[i][lm - 1] ushr cc) and 1L) != 0L) {
                val s: Star = Star(AlmanacData.STAR_NAME[i], AlmanacData.STAR_DESC[i], AlmanacData.STAR_GOOD[i])
                (if (s.good) g else b).add(s)
            }
        }
        goodStars = g
        badStars = b

        val k: MutableList<KyNhat> = ArrayList()
        if (ld == 3 || ld == 7 || ld == 13 || ld == 18 || ld == 22 || ld == 27) {
            k.add(KyNhat("Tam Nương", "Kỵ khai trương, xuất hành, cưới hỏi, động thổ, sửa nhà."))
        }
        if (ld == 5 || ld == 14 || ld == 23) {
            k.add(KyNhat("Nguyệt Kỵ", "“Mùng năm, mười bốn, hai ba”: nên tránh đi xa, buôn bán, việc lớn."))
        }
        for (p in DUONG_CONG) {
            if (p[0] == lm && p[1] == ld) k.add(KyNhat("Dương Công Kỵ Nhật", "Trăm việc nên tránh, nhất là khởi công, cưới hỏi."))
        }
        if (SAT_CHU_DUONG[lm - 1] == d.dayChi) {
            k.add(KyNhat("Sát Chủ Dương", "Kỵ xây dựng, cưới hỏi, mua bán nhà, nhận việc, đầu tư."))
        }
        if (SAT_CHU_AM[lm - 1] == d.dayChi) {
            k.add(KyNhat("Sát Chủ Âm", "Kỵ việc mai táng, tu sửa mồ mả."))
        }
        if (THU_TU[lm - 1] == d.dayChi) {
            k.add(KyNhat("Thụ Tử", "Ngày rất kỵ theo dân gian; nên hạn chế việc quan trọng."))
        }
        if (lastDayOfMonth) k.add(KyNhat("Nguyệt Tận", "Ngày cuối tháng âm: nên hạn chế khởi sự việc mới."))
        kyNhat = k

        val km: Int = (lm + ld + 5) % 6
        khongMinh = KHONG_MINH[km]
        khongMinhDesc = KHONG_MINH_DESC[km]
        khongMinhTot = KHONG_MINH_TOT[km]

        val xh: MutableList<XuatHanhHour> = ArrayList()
        val ranges: Array<String> = arrayOf("23-1", "1-3", "3-5", "5-7", "7-9", "9-11", "11-13", "13-15", "15-17", "17-19", "19-21", "21-23")
        for (h in 0 until 12) xh.add(XuatHanhHour(DayInfo.CHI[h], ranges[h], (lm + ld + h + 5) % 6))
        xuatHanh = xh

        napAmNgay = AlmanacData.NAP_AM[cc]
        napAmThang = AlmanacData.NAP_AM[canChiIndex(monthCan, monthChi)]
        napAmNam = AlmanacData.NAP_AM[canChiIndex(yearCan, yearChi)]
        hanhNgay = napAmNgay.substring(napAmNgay.lastIndexOf(' ') + 1)

        val hc: String = HANH_CAN[d.dayCan]; val hz: String = HANH_CHI[d.dayChi]
        val a: Int = idx(hc); val z: Int = idx(hz)
        if (a == z) { quanHeCanChi = "Can Chi đồng hành (" + hc + ") – Chuyên nhật, cát"; quanHeTot = true } else if ((a + 1) % 5 == z) { quanHeCanChi = "Can sinh Chi (" + hc + " sinh " + hz + ") – Bảo nhật, cát"; quanHeTot = true } else if ((z + 1) % 5 == a) { quanHeCanChi = "Chi sinh Can (" + hz + " sinh " + hc + ") – Nghĩa nhật, cát"; quanHeTot = true } else if ((a + 2) % 5 == z) { quanHeCanChi = "Can khắc Chi (" + hc + " khắc " + hz + ") – Chế nhật, cát trung bình"; quanHeTot = true } else { quanHeCanChi = "Chi khắc Can (" + hz + " khắc " + hc + ") – Phạt nhật, hung"; quanHeTot = false }

        tuoiXung = AlmanacData.TUOI_KY[cc]
        tuoiNgoaiLe = AlmanacData.TUOI_NGOAI_LE[cc]
        hopXung = AlmanacData.HOP_XUNG[d.dayChi]
        tamSat = AlmanacData.TAM_SAT[d.dayChi]
        banhToCan = AlmanacData.BANH_TO_CAN[d.dayCan]
        banhToChi = AlmanacData.BANH_TO_CHI[d.dayChi]

        hyThan = HY_THAN[d.dayCan % 5]
        taiThan = TAI_THAN[d.dayCan]
        hacThan = hacThan(cc)
    }

    /** Tóm tắt hướng xuất hành. */
    fun huongText(): String {
        val hac: String = (if ("Trên trời" == hacThan) "Hạc thần ở trên trời, không cần tránh hướng nào" else "Tránh hướng " + hacThan + " (gặp Hạc thần)")
        return "Hỷ thần: " + hyThan + " · Tài thần: " + taiThan + "\n" + hac
    }

    companion object {
        @JvmField val HANH_CAN: Array<String> = arrayOf("Mộc", "Mộc", "Hỏa", "Hỏa", "Thổ", "Thổ", "Kim", "Kim", "Thủy", "Thủy")
        @JvmField val HANH_CHI: Array<String> = arrayOf("Thủy", "Thổ", "Mộc", "Mộc", "Thổ", "Hỏa", "Hỏa", "Thổ", "Kim", "Kim", "Thổ", "Thủy")
        private val HANH: Array<String> = arrayOf("Mộc", "Hỏa", "Thổ", "Kim", "Thủy") // vòng tương sinh

        @JvmField val KHONG_MINH: Array<String> = arrayOf("Đại An", "Lưu Liên", "Tốc Hỷ", "Xích Khẩu", "Tiểu Cát", "Không Vong")
        private val KHONG_MINH_TOT: BooleanArray = booleanArrayOf(true, false, true, false, true, false)
        private val KHONG_MINH_DESC: Array<String> = arrayOf(
            "Ngày bình yên, mọi việc thuận lợi, cầu tài, xuất hành đều tốt.",
            "Việc dễ trì hoãn, dây dưa; nên kiên nhẫn, tránh việc gấp.",
            "Có tin vui, may mắn đến nhanh; tốt cho gặp gỡ, cầu tài.",
            "Dễ cãi vã, thị phi, hiểu lầm; nên giữ lời ăn tiếng nói.",
            "Ngày tốt nhỏ, có quý nhân giúp; việc nhà, buôn bán thuận lợi.",
            "Mưu sự khó thành, dễ hao tài; nên tránh việc lớn."
        )

        @JvmField val XUAT_HANH: Array<String> = arrayOf("Đại An", "Lưu Niên", "Tốc Hỷ", "Xích Khẩu", "Tiểu Cát", "Tuyệt Lộ")
        private val XUAT_HANH_TOT: BooleanArray = booleanArrayOf(true, false, true, false, true, false)
        private val XUAT_HANH_DESC: Array<String> = arrayOf(
            "Đi đường bình yên, cầu tài theo hướng Tây Nam có lợi.",
            "Việc khó thành, tin tức chậm; nên hoãn kiện tụng, việc gấp.",
            "Tin vui sắp tới, gặp gỡ có lợi; cầu tài nên đi hướng Nam.",
            "Dễ xảy ra tranh cãi; nên tránh hội họp, thận trọng lời nói.",
            "Giờ rất tốt, ra đi gặp may, buôn bán có lời, việc nhà êm ấm.",
            "Cầu tài không lợi, đi xa dễ gặp trắc trở; nên cẩn trọng."
        )

        private val TAI_THAN: Array<String> = arrayOf("Đông Nam", "Đông Nam", "Chính Đông", "Chính Đông", "Chính Nam",
            "Chính Nam", "Tây Nam", "Tây Nam", "Chính Tây", "Chính Tây")
        private val HY_THAN: Array<String> = arrayOf("Đông Bắc", "Tây Bắc", "Tây Nam", "Chính Nam", "Đông Nam")

        // Dương Công kỵ nhật: {tháng âm, ngày âm}
        private val DUONG_CONG: Array<IntArray> = arrayOf(intArrayOf(1, 13), intArrayOf(2, 11), intArrayOf(3, 9), intArrayOf(4, 7), intArrayOf(5, 5), intArrayOf(6, 3), intArrayOf(7, 1), intArrayOf(7, 29),
            intArrayOf(8, 27), intArrayOf(9, 25), intArrayOf(10, 23), intArrayOf(11, 21), intArrayOf(12, 22))

        // Chi ngày phạm theo tháng âm 1..12 (-1 = không có)
        private val SAT_CHU_DUONG: IntArray = intArrayOf(0, 1, 1, 10, 4, 4, 1, 4, 1, 4, 7, 4)
        private val SAT_CHU_AM: IntArray = intArrayOf(5, 0, 7, 3, 8, 10, 1, 11, 6, 9, 2, -1)
        private val THU_TU: IntArray = intArrayOf(10, 4, 11, 5, 0, 6, 1, 7, 2, 8, 3, 9)

        /** Nạp âm của cặp can chi (vd Canh Ngọ -> Lộ Bàng Thổ). */
        @JvmStatic fun napAm(can: Int, chi: Int): String = AlmanacData.NAP_AM[canChiIndex(can, chi)]

        /** Hành (Kim/Mộc/Thủy/Hỏa/Thổ) của nạp âm. */
        @JvmStatic fun hanhNapAm(can: Int, chi: Int): String {
            val n: String = napAm(can, chi)
            return n.substring(n.lastIndexOf(' ') + 1)
        }

        @JvmStatic internal fun canChiIndex(can: Int, chi: Int): Int {
            for (i in 0 until 60) if (i % 10 == can && i % 12 == chi) return i
            throw IllegalArgumentException()
        }

        private fun idx(hanh: String): Int {
            for (i in 0 until 5) if (HANH[i] == hanh) return i
            return -1
        }

        /** Hạc thần đi 8 hướng (5–6 ngày mỗi hướng) và 16 ngày ở trên trời trong chu kỳ 60 ngày. */
        @JvmStatic fun hacThan(cc: Int): String {
            if (cc >= 2 && cc <= 6) return "Chính Nam"
            if (cc >= 7 && cc <= 12) return "Tây Nam"
            if (cc >= 13 && cc <= 17) return "Chính Tây"
            if (cc >= 18 && cc <= 23) return "Tây Bắc"
            if (cc >= 24 && cc <= 28) return "Chính Bắc"
            if (cc >= 29 && cc <= 44) return "Trên trời"
            if (cc >= 45 && cc <= 50) return "Đông Bắc"
            if (cc >= 51 && cc <= 55) return "Chính Đông"
            return "Đông Nam" // 56..59, 0, 1
        }
    }
}
