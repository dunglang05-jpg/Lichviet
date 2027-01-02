package vn.lichviet.core

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic

/** Ngày lễ, ngày kỷ niệm dương lịch và âm lịch của Việt Nam. */
object Holidays {
    class Item(name: String, major: Boolean, lunar: Boolean) {
        @JvmField val name: String
        @JvmField val major: Boolean // lễ lớn / nghỉ lễ chính thức
        @JvmField val lunar: Boolean
        init {
            this.name = name
            this.major = major
            this.lunar = lunar
        }
    }

    // {ngày, tháng, tên, lớn?[, áp dụng từ năm]}
    private val SOLAR: Array<Array<Any>> = arrayOf(
        arrayOf<Any>(1, 1, "Tết Dương lịch", true),
        arrayOf<Any>(3, 2, "Ngày thành lập Đảng", false),
        arrayOf<Any>(14, 2, "Lễ Tình nhân (Valentine)", false),
        arrayOf<Any>(27, 2, "Ngày Thầy thuốc Việt Nam", false),
        arrayOf<Any>(8, 3, "Quốc tế Phụ nữ", false),
        arrayOf<Any>(26, 3, "Ngày thành lập Đoàn", false),
        arrayOf<Any>(30, 4, "Ngày Giải phóng miền Nam", true),
        arrayOf<Any>(1, 5, "Quốc tế Lao động", true),
        arrayOf<Any>(7, 5, "Chiến thắng Điện Biên Phủ", false),
        arrayOf<Any>(19, 5, "Sinh nhật Chủ tịch Hồ Chí Minh", false),
        arrayOf<Any>(1, 6, "Quốc tế Thiếu nhi", false),
        arrayOf<Any>(21, 6, "Ngày Báo chí Việt Nam", false),
        arrayOf<Any>(28, 6, "Ngày Gia đình Việt Nam", false),
        arrayOf<Any>(11, 7, "Ngày Dân số Thế giới", false),
        arrayOf<Any>(27, 7, "Ngày Thương binh Liệt sĩ", false),
        arrayOf<Any>(19, 8, "Cách mạng tháng Tám", false),
        arrayOf<Any>(2, 9, "Quốc khánh", true),
        arrayOf<Any>(10, 9, "Ngày Truyền thống Công an", false),
        arrayOf<Any>(1, 10, "Ngày Quốc tế Người cao tuổi", false),
        arrayOf<Any>(10, 10, "Ngày Giải phóng Thủ đô", false),
        arrayOf<Any>(13, 10, "Ngày Doanh nhân Việt Nam", false),
        arrayOf<Any>(20, 10, "Ngày Phụ nữ Việt Nam", false),
        arrayOf<Any>(31, 10, "Halloween", false),
        arrayOf<Any>(9, 11, "Ngày Pháp luật Việt Nam", false),
        arrayOf<Any>(20, 11, "Ngày Nhà giáo Việt Nam", false),
        // Nghị quyết 28/2026/QH16, hiệu lực 1/7/2026: nghỉ lễ hưởng nguyên lương từ năm 2026
        arrayOf<Any>(24, 11, "Ngày Văn hóa Việt Nam", true, 2026),
        arrayOf<Any>(1, 12, "Ngày Thế giới phòng chống AIDS", false),
        arrayOf<Any>(22, 12, "Ngày thành lập Quân đội nhân dân", false),
        arrayOf<Any>(24, 12, "Đêm Giáng sinh", false),
        arrayOf<Any>(25, 12, "Lễ Giáng sinh", false)
    )

    // {ngày âm, tháng âm, tên, lớn?}
    private val LUNAR: Array<Array<Any>> = arrayOf(
        arrayOf<Any>(1, 1, "Mùng 1 Tết Nguyên đán", true),
        arrayOf<Any>(2, 1, "Mùng 2 Tết", true),
        arrayOf<Any>(3, 1, "Mùng 3 Tết", true),
        arrayOf<Any>(4, 1, "Mùng 4 Tết", false),
        arrayOf<Any>(5, 1, "Mùng 5 Tết", false),
        arrayOf<Any>(15, 1, "Tết Nguyên tiêu (Rằm tháng Giêng)", false),
        arrayOf<Any>(3, 3, "Tết Hàn thực", false),
        arrayOf<Any>(10, 3, "Giỗ Tổ Hùng Vương", true),
        arrayOf<Any>(15, 4, "Lễ Phật Đản", false),
        arrayOf<Any>(5, 5, "Tết Đoan Ngọ", false),
        arrayOf<Any>(15, 7, "Lễ Vu Lan (Rằm tháng Bảy)", false),
        arrayOf<Any>(15, 8, "Tết Trung Thu", false),
        arrayOf<Any>(9, 9, "Tết Trùng Cửu", false),
        arrayOf<Any>(10, 10, "Tết Hạ nguyên", false),
        arrayOf<Any>(15, 10, "Rằm tháng Mười", false),
        arrayOf<Any>(23, 12, "Ông Táo chầu trời", false)
    )

    @JvmStatic internal fun of(di: DayInfo): List<Item> {
        val out: MutableList<Item> = ArrayList()
        for (h in SOLAR) {
            if ((h[0] as Int) == di.solarDay && (h[1] as Int) == di.solarMonth &&
                       (h.size < 5 || di.solarYear >= (h[4] as Int))) {
                out.add(Item((h[2] as String), (h[3] as Boolean), false))
            }
        }
        if (!di.leap) {
            for (h in LUNAR) {
                if ((h[0] as Int) == di.lunarDay && (h[1] as Int) == di.lunarMonth) {
                    out.add(Item((h[2] as String), (h[3] as Boolean), true))
                }
            }
            if (di.lunarDay == 1 && di.lunarMonth != 1) {
                out.add(Item("Mùng 1 âm lịch (ngày Sóc)", false, true))
            }
            if (di.lunarDay == 15 && di.lunarMonth != 1 && di.lunarMonth != 7 && di.lunarMonth != 8 && di.lunarMonth != 10) {
                out.add(Item("Rằm (ngày Vọng)", false, true))
            }
        }
        if (DayInfo.isGiaoThua(di.solarDay, di.solarMonth, di.solarYear)) {
            out.add(Item("Giao thừa (30/29 Tết)", true, true))
        }
        return out
    }

    /** Danh sách các ngày lễ của một năm dương (dương lịch + âm lịch quy đổi), sắp theo ngày. */
    @JvmStatic fun listYear(year: Int): List<Array<Any>> {
        val out: MutableList<Array<Any>> = ArrayList() // {jd, d, m, y, Item}
        for (m in 1..12) {
            val dim: Int = daysInMonth(m, year)
            for (d in 1..dim) {
                val di: DayInfo = DayInfo.of(d, m, year)
                for (it in di.holidays) {
                    out.add(arrayOf<Any>(di.jd, d, m, year, it))
                }
            }
        }
        return out
    }

    @JvmStatic fun daysInMonth(m: Int, y: Int): Int {
        when (m) {
            2 -> return (if ((y % 4 == 0 && y % 100 != 0) || y % 400 == 0) 29 else 28)
            4, 6, 9, 11 -> return 30
            else -> return 31
        }
    }
}
