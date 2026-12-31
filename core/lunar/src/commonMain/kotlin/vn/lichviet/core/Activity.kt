package vn.lichviet.core

import kotlin.jvm.JvmField

/**
 * Các việc thường xem ngày. Mỗi việc gồm: các Trực hợp, từ khóa để tránh sao xấu kỵ việc đó
 * (theo mô tả sao Ngọc Hạp), và có tránh ngày Sát Chủ hay không. Thêm việc mới chỉ cần thêm một dòng.
 */
enum class Activity(
    @JvmField val label: String,
    private val avoid: Array<String>,
    internal val avoidSatChu: Boolean,
    private vararg val goodTruc: Int,
) {
    CUOI_HOI("Cưới hỏi", arrayOf("giá thú", "cưới"), true, 0, 3, 4, 8, 10),
    KHAI_TRUONG("Khai trương", arrayOf("khai trương", "mở hàng", "kinh doanh"), true, 0, 2, 8, 10),
    XUAT_HANH("Xuất hành, đi xa", arrayOf("xuất hành"), false, 0, 3, 8, 10),
    DONG_THO("Động thổ, xây dựng", arrayOf("động thổ", "xây", "làm nhà"), true, 5, 8, 10),
    NHAP_TRACH("Dọn nhà, nhập trạch", arrayOf("nhập trạch"), true, 4, 8, 10),
    MUA_XE("Mua xe", arrayOf("cầu tài", "xuất hành"), false, 2, 4, 8, 9),
    MUA_NHA("Mua nhà, đất", arrayOf("nhập trạch", "kinh doanh"), true, 4, 8, 9),
    MUA_TAI_SAN("Mua tài sản giá trị", arrayOf("cầu tài", "kinh doanh"), false, 2, 4, 9),
    KY_KET("Ký kết hợp đồng", arrayOf("kinh doanh", "kiện"), true, 4, 8),
    CAU_TAI("Mua bán, cầu tài", arrayOf("cầu tài", "kinh doanh"), true, 2, 4, 9),
    NHAP_HOC("Nhập học, thi cử", arrayOf(), false, 4, 8),
    NHAN_VIEC("Nhận việc, nhậm chức", arrayOf(), true, 0, 10),
    CUNG_LE("Cúng lễ, cầu phúc", arrayOf("tế tự", "cúng"), false, 1, 2, 7),
    CHUA_BENH("Chữa bệnh", arrayOf(), false, 1, 6);

    fun trucFits(trucIndex: Int): Boolean = trucIndex in goodTruc

    /** Sao xấu có kỵ riêng việc này không. */
    fun badStarHits(s: Almanac.Star): Boolean {
        if (s.good) return false
        val d = s.desc.lowercase()
        return avoid.any { d.contains(it) }
    }
}
