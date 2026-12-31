package vn.lichviet.core

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic
import kotlin.math.floor

/** Toàn bộ thông tin của một ngày: âm lịch, can chi, ngày giờ tốt xấu, lễ, tiết khí... */
class DayInfo private constructor(d: Int, m: Int, y: Int) {
    class HourInfo internal constructor(name: String, canChi: String, range: String, good: Boolean) {
        @JvmField val name: String // "Tý"
        @JvmField val canChi: String // "Giáp Tý"
        @JvmField val range: String // "23-1"
        @JvmField val good: Boolean
        init {
            this.name = name
            this.canChi = canChi
            this.range = range
            this.good = good
        }
    }

    @JvmField val solarDay: Int
    @JvmField val solarMonth: Int
    @JvmField val solarYear: Int
    @JvmField val weekday: Int
    @JvmField val jd: Int
    @JvmField val lunarDay: Int
    @JvmField val lunarMonth: Int
    @JvmField val lunarYear: Int
    @JvmField val leap: Boolean
    @JvmField val dayCanChi: String
    @JvmField val monthCanChi: String
    @JvmField val yearCanChi: String
    @JvmField val yearAnimal: String
    @JvmField val hoangDao: Boolean
    @JvmField val than12: String
    @JvmField val truc: String
    @JvmField val trucIndex: Int
    @JvmField val dayCan: Int
    @JvmField val dayChi: Int
    @JvmField val tamNuong: Boolean
    @JvmField val nguyetKy: Boolean
    @JvmField val tu: String
    @JvmField val tuHanh: String
    @JvmField val tuTot: Boolean
    @JvmField val tietKhiToday: String? // null nếu hôm nay không phải ngày tiết khí
    @JvmField val tietKhiCurrent: String // tiết khí đang trong kỳ
    @JvmField val score: Int // 1..5
    @JvmField val verdict: String
    @JvmField val nenLam: MutableList<String> = ArrayList()
    @JvmField val kyLam: MutableList<String> = ArrayList()
    @JvmField val luuY: MutableList<String> = ArrayList()
    @JvmField val hours: MutableList<HourInfo> = ArrayList()
    @JvmField val hyThan: String
    @JvmField val taiThan: String
    @JvmField val chiXung: String
    private val almanac: Almanac
    @JvmField val holidays: List<Holidays.Item>

    init {
        solarDay = d
        solarMonth = m
        solarYear = y
        jd = LunarCalendar.jdFromDate(d, m, y)
        weekday = (jd + 1) % 7
        val l: IntArray = LunarCalendar.solarToLunar(d, m, y)
        lunarDay = l[0]
        lunarMonth = l[1]
        lunarYear = l[2]
        leap = l[3] == 1

        dayCan = (jd + 9) % 10
        dayChi = (jd + 1) % 12
        dayCanChi = CAN[dayCan] + " " + CHI[dayChi]
        monthCanChi = CAN[(lunarYear * 12 + lunarMonth + 3) % 10] + " " + CHI[(lunarMonth + 1) % 12] + (if (leap) " (nhuận)" else "")
        yearCanChi = CAN[(lunarYear + 6) % 10] + " " + CHI[(lunarYear + 8) % 12]
        yearAnimal = CON_GIAP[(lunarYear + 8) % 12]

        // Chi tháng theo tháng âm lịch (tháng Giêng = Dần), cách tính phổ biến của lịch Việt
        // 12 thần (hoàng/hắc đạo) theo chi tháng âm lịch (tháng Giêng = Dần)
        val monthChi: Int = (lunarMonth + 1) % 12
        // Trực (Kiến Trừ) theo tháng tiết khí: tháng mới bắt đầu từ ngày giao tiết
        val lonEnd: Double = LunarCalendar.sunLongitudeDeg(jd, 23.99)
        val tietMonth: Int = floor(((lonEnd + 45.0) % 360.0) / 30.0).toInt() // 0 = tháng Dần (Lập xuân)
        val tietMonthChi: Int = (tietMonth + 2) % 12

        val trucIdx: Int = ((dayChi - tietMonthChi) % 12 + 12) % 12
        trucIndex = trucIdx
        truc = TRUC[trucIdx]

        val thanIdx: Int = ((dayChi - THANH_LONG_START[monthChi]) % 12 + 12) % 12
        // THANH_LONG_START đã được chọn cho chi tháng (Tý=0..)
        than12 = THAN_12[thanIdx]
        hoangDao = THAN_HOANG_DAO[thanIdx]

        val tuIdx: Int = ((jd - 2451572) % 28 + 28 + 15) % 28 // mốc: 28/1/2000 (JDN 2451572) = Lâu (15)
        tu = TU[tuIdx]
        tuTot = TU_TOT[tuIdx]
        tuHanh = HANH_7[((tuIdx % 7) + 7) % 7]

        // Tiết khí
        val lon0: Double = LunarCalendar.sunLongitudeDeg(jd, 0.0)
        val lon1: Double = LunarCalendar.sunLongitudeDeg(jd + 1, 0.0)
        val s0: Int = floor(lon0 / 15.0).toInt()
        val s1: Int = floor(lon1 / 15.0).toInt()
        tietKhiCurrent = TIET_KHI[s1 % 24]
        tietKhiToday = (if (s0 != s1) TIET_KHI[s1 % 24] else null)

        nenLam.addAll(TRUC_NEN[trucIdx].toList())
        kyLam.addAll(TRUC_KY[trucIdx].toList())

        // Hướng xuất hành
        val hy: Array<String> = arrayOf("Đông Bắc", "Tây Bắc", "Tây Nam", "Chính Nam", "Đông Nam")
        hyThan = hy[dayCan % 5]
        val tai: Array<String> = arrayOf("Đông Nam", "Đông Nam", "Chính Đông", "Chính Đông", "Chính Nam", "Chính Nam", "Tây Nam", "Tây Nam", "Chính Tây", "Chính Tây")
        taiThan = tai[dayCan]
        chiXung = "Xung tuổi " + CHI[(dayChi + 6) % 12]

        // Giờ hoàng đạo
        val pattern: String = HOUR_PATTERN[dayChi % 6]
        for (h in 0 until 12) {
            val can: Int = (dayCan % 5 * 2 + h) % 10
            hours.add(HourInfo(CHI[h], CAN[can] + " " + CHI[h], HOUR_RANGE[h], pattern[h] == '1'))
        }

        // Lưu ý ngày kỵ
        var tn: Int = 0
        if (lunarDay == 3 || lunarDay == 7 || lunarDay == 13 || lunarDay == 18 || lunarDay == 22 || lunarDay == 27) {
            luuY.add("Ngày Tam Nương: kỵ khởi công, cưới hỏi, xuất hành")
            tn = 1
        }
        var nk: Int = 0
        if (lunarDay == 5 || lunarDay == 14 || lunarDay == 23) {
            luuY.add("Ngày Nguyệt Kỵ: nên hạn chế việc lớn")
            nk = 1
        }
        if (lunarDay == 1 || lunarDay == 15) {
            luuY.add((if (lunarDay == 1) "Mùng 1: ngày cúng sóc, ăn chay, lễ chùa" else "Rằm: ngày cúng vọng, ăn chay, lễ chùa"))
        }
        if (tietKhiToday != null) {
            luuY.add("Tiết khí: " + tietKhiToday)
        }

        // Điểm ngày
        val nx: IntArray = LunarCalendar.jdToDate(jd + 1)
        val lastDay: Boolean = LunarCalendar.solarToLunar(nx[0], nx[1], nx[2])[0] == 1
        almanac = Almanac(this, lastDay, (lunarYear * 12 + lunarMonth + 3) % 10, (lunarMonth + 1) % 12,
            (lunarYear + 6) % 10, (lunarYear + 8) % 12)
        val balance: Int = almanac.goodStars.size - almanac.badStars.size
        var dc: Int = 0
        for (kn in almanac.kyNhat) if (kn.name.startsWith("Dương Công")) dc = 1
        if (dc == 1) luuY.add("Dương Công Kỵ Nhật: trăm việc nên tránh")
        var sc: Int = 3 + (if (hoangDao) 1 else -1) + TRUC_SCORE[trucIdx] + (if (tuTot) 1 else -1) - tn - nk - dc +
              (if (balance >= 3) 1 else (if (balance <= -3) -1 else 0))
        tamNuong = tn == 1
        nguyetKy = nk == 1
        if (sc < 1) sc = 1
        if (sc > 5) sc = 5
        score = sc
        if (score >= 5) verdict = "Ngày rất tốt"
        else if (score == 4) verdict = "Ngày tốt"
        else if (score == 3) verdict = "Ngày bình thường"
        else if (score == 2) verdict = "Ngày xấu"
        else verdict = "Ngày rất xấu"

        holidays = Holidays.of(this)
    }

    /** Thông tin lịch vạn niên chi tiết: sao Ngọc Hạp, ngày kỵ, lục diệu, xuất hành, nạp âm, Bành Tổ... */
    fun almanac(): Almanac = almanac

    fun lunarText(): String = "" + lunarDay + "/" + lunarMonth + (if (leap) " nhuận" else "")

    fun lunarFull(): String = "Ngày " + lunarDay + " tháng " + lunarMonth + (if (leap) " nhuận" else "") + " năm " + yearCanChi

    fun goodHoursText(): String {
        val sb: StringBuilder = StringBuilder()
        for (h in hours) {
            if (h.good) {
                if (sb.length > 0) sb.append(", ")
                sb.append(h.name).append(" (").append(h.range).append(")")
            }
        }
        return sb.toString()
    }

    fun starsText(): String {
        val sb: StringBuilder = StringBuilder()
        for (i in 0 until score) sb.append('★')
        for (i in score until 5) sb.append('☆')
        return sb.toString()
    }

    companion object {
        @JvmField val CAN: Array<String> = arrayOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
        @JvmField val CHI: Array<String> = arrayOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
        @JvmField val CON_GIAP: Array<String> = arrayOf("Chuột", "Trâu", "Hổ", "Mèo", "Rồng", "Rắn", "Ngựa", "Dê", "Khỉ", "Gà", "Chó", "Heo")
        @JvmField val THU: Array<String> = arrayOf("Chủ Nhật", "Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy")
        @JvmField val THU_NGAN: Array<String> = arrayOf("CN", "T2", "T3", "T4", "T5", "T6", "T7")

        @JvmField val TRUC: Array<String> = arrayOf("Kiến", "Trừ", "Mãn", "Bình", "Định", "Chấp", "Phá", "Nguy", "Thành", "Thâu", "Khai", "Bế")
        // 1 = tốt, 0 = trung bình, -1 = xấu, -2 = rất xấu
        private val TRUC_SCORE: IntArray = intArrayOf(0, 0, 1, 1, 1, 0, -2, -1, 1, 1, 1, -1)
        private val TRUC_NEN: Array<Array<String>> = arrayOf(
            arrayOf("Xuất hành", "Khai trương", "Cưới hỏi", "Nhậm chức"),
            arrayOf("Dọn dẹp nhà cửa", "Cúng giải hạn", "Chữa bệnh", "Trừ tà"),
            arrayOf("Cầu tài", "Nhập kho", "Khai trương", "Cầu phúc"),
            arrayOf("Cưới hỏi", "Xuất hành", "Sửa nhà", "Thăm viếng"),
            arrayOf("Cưới hỏi", "Ký kết hợp đồng", "Mua bán", "Nhập học"),
            arrayOf("Xây dựng nhỏ", "Sửa chữa", "Cầu tự", "Trồng cây"),
            arrayOf("Phá dỡ", "Dọn dẹp nhà cũ", "Trị bệnh"),
            arrayOf("Cúng lễ", "Cầu phúc", "Tu tâm dưỡng tính"),
            arrayOf("Khai trương", "Cưới hỏi", "Nhập học", "Ký kết", "Xuất hành"),
            arrayOf("Thu hoạch", "Thu nợ", "Nhập kho", "Mua sắm"),
            arrayOf("Khai trương", "Động thổ", "Cưới hỏi", "Xuất hành", "Nhận việc"),
            arrayOf("Đắp đê", "Lấp hố", "Giữ gìn, nghỉ ngơi")
        )
        @JvmStatic fun trucNen(i: Int): List<String> = TRUC_NEN[i].toList()
        @JvmStatic fun trucKy(i: Int): List<String> = TRUC_KY[i].toList()
        /** 1 tốt, 0 trung bình, -1 xấu, -2 rất xấu. */
        @JvmStatic fun trucScore(i: Int): Int = TRUC_SCORE[i]

        private val TRUC_KY: Array<Array<String>> = arrayOf(
            arrayOf("Động thổ", "Đào giếng", "Chôn cất"),
            arrayOf("Cưới hỏi", "Xuất hành xa", "Nhậm chức"),
            arrayOf("Chôn cất", "Kiện tụng"),
            arrayOf("Chôn cất", "Dời giường"),
            arrayOf("Kiện tụng", "Đi xa", "Chữa bệnh"),
            arrayOf("Xuất hành", "Dọn nhà", "Mở cửa hàng"),
            arrayOf("Cưới hỏi", "Khai trương", "Ký kết", "Động thổ"),
            arrayOf("Leo cao", "Đi thuyền", "Xuất hành xa", "Khai trương"),
            arrayOf("Kiện tụng", "Tranh chấp"),
            arrayOf("Khởi công", "Xuất hành", "An táng"),
            arrayOf("Chôn cất", "Kiện tụng"),
            arrayOf("Khai trương", "Xuất hành", "Cưới hỏi", "Khám bệnh")
        )

        @JvmField val THAN_12: Array<String> = arrayOf("Thanh Long", "Minh Đường", "Thiên Hình", "Chu Tước", "Kim Quỹ", "Thiên Đức",
            "Bạch Hổ", "Ngọc Đường", "Thiên Lao", "Huyền Vũ", "Tư Mệnh", "Câu Trần")
        private val THAN_HOANG_DAO: BooleanArray = booleanArrayOf(true, true, false, false, true, true, false, true, false, false, true, false)
        // chi của ngày Thanh Long theo chi tháng (Dần=2 ... ) chỉ số: chiThang 0..11
        private val THANH_LONG_START: IntArray = intArrayOf(8, 10, 0, 2, 4, 6, 8, 10, 0, 2, 4, 6)

        @JvmField val TU: Array<String> = arrayOf("Giác", "Cang", "Đê", "Phòng", "Tâm", "Vĩ", "Cơ", "Đẩu", "Ngưu", "Nữ", "Hư", "Nguy", "Thất", "Bích",
            "Khuê", "Lâu", "Vị", "Mão", "Tất", "Chủy", "Sâm", "Tỉnh", "Quỷ", "Liễu", "Tinh", "Trương", "Dực", "Chẩn")
        private val TU_TOT: BooleanArray = booleanArrayOf(true, false, false, true, false, true, true, true, false, false, false, false, true, true,
            false, true, true, false, true, false, true, true, false, false, false, true, false, true)
        private val HANH_7: Array<String> = arrayOf("Mộc", "Kim", "Thổ", "Nhật", "Nguyệt", "Hỏa", "Thủy")

        @JvmField val TIET_KHI: Array<String> = arrayOf("Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ", "Tiểu mãn", "Mang chủng", "Hạ chí", "Tiểu thử",
            "Đại thử", "Lập thu", "Xử thử", "Bạch lộ", "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông", "Tiểu tuyết", "Đại tuyết", "Đông chí",
            "Tiểu hàn", "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập")

        private val HOUR_PATTERN: Array<String> = arrayOf(
            "110100101100", // Tý, Ngọ
            "001101001011", // Sửu, Mùi
            "110011010010", // Dần, Thân
            "101100110100", // Mão, Dậu
            "001011001101", // Thìn, Tuất
            "010010110011" // Tỵ, Hợi
        )
        private val HOUR_RANGE: Array<String> = arrayOf("23-1", "1-3", "3-5", "5-7", "7-9", "9-11", "11-13", "13-15", "15-17", "17-19", "19-21", "21-23")

        @JvmStatic fun of(d: Int, m: Int, y: Int): DayInfo = DayInfo(d, m, y)

        /** Có phải ngày cuối năm âm (30 hoặc 29 Tết, Giao thừa)? */
        @JvmStatic fun isGiaoThua(d: Int, m: Int, y: Int): Boolean {
            val l: IntArray = LunarCalendar.solarToLunar(d, m, y)
            if (l[1] != 12 || l[3] == 1) return false
            val jd: Int = LunarCalendar.jdFromDate(d, m, y) + 1
            val nd: IntArray = LunarCalendar.jdToDate(jd)
            val ln: IntArray = LunarCalendar.solarToLunar(nd[0], nd[1], nd[2])
            return ln[0] == 1 && ln[1] == 1
        }
    }
}
