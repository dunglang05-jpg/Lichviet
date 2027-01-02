package vn.lichviet.core.fortune

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic
import kotlin.math.floor
import kotlin.math.roundToInt

/** Cung phi Bát trạch theo năm sinh âm lịch và giới tính; hướng tốt/xấu. */
object BatTrach {
    @JvmField val CUNG: Array<String> = arrayOf("", "Khảm", "Khôn", "Chấn", "Tốn", "", "Càn", "Đoài", "Cấn", "Ly")
    @JvmField val HANH_CUNG: Array<String> = arrayOf("", "Thủy", "Thổ", "Mộc", "Mộc", "", "Kim", "Kim", "Thổ", "Hỏa")
    /** Phương vị của từng cung (chỉ số 1..9). */
    @JvmField val PHUONG: Array<String> = arrayOf("", "Bắc", "Tây Nam", "Đông", "Đông Nam", "", "Tây Bắc", "Tây", "Đông Bắc", "Nam")
    @JvmField val HUONG_TEN: Array<String> = arrayOf("Sinh Khí", "Thiên Y", "Diên Niên", "Phục Vị", "Tuyệt Mệnh", "Ngũ Quỷ", "Lục Sát", "Họa Hại")
    /** Mức cát/hung theo wiki.batdongsan.com.vn. */
    @JvmField val HUONG_Y: Array<String> = arrayOf(
        "Thượng cát", "Trung cát", "Thượng cát", "Tiểu cát",
        "Đại hung", "Đại hung", "Thứ hung", "Tiểu hung"
    )
    /** Hướng theo thứ tự HUONG_TEN cho từng cung (chỉ số 1..9). */
    private val HUONG: Array<Array<String>> = arrayOf(
        arrayOf(),
        arrayOf("Đông Nam", "Đông", "Nam", "Bắc", "Tây Nam", "Đông Bắc", "Tây Bắc", "Tây"), // Khảm
        arrayOf("Đông Bắc", "Tây", "Tây Bắc", "Tây Nam", "Bắc", "Đông Nam", "Nam", "Đông"), // Khôn
        arrayOf("Nam", "Bắc", "Đông Nam", "Đông", "Tây", "Tây Bắc", "Đông Bắc", "Tây Nam"), // Chấn
        arrayOf("Bắc", "Nam", "Đông", "Đông Nam", "Đông Bắc", "Tây Nam", "Tây", "Tây Bắc"), // Tốn
        arrayOf(),
        arrayOf("Tây", "Đông Bắc", "Tây Nam", "Tây Bắc", "Nam", "Đông", "Bắc", "Đông Nam"), // Càn
        arrayOf("Tây Bắc", "Tây Nam", "Đông Bắc", "Tây", "Đông", "Nam", "Đông Nam", "Bắc"), // Đoài
        arrayOf("Tây Nam", "Tây Bắc", "Tây", "Đông Bắc", "Đông Nam", "Bắc", "Đông", "Nam"), // Cấn
        arrayOf("Đông", "Đông Nam", "Bắc", "Nam", "Tây Bắc", "Tây", "Tây Nam", "Đông Bắc") // Ly
    )

    /** Số cung phi 1..9 (không bao giờ là 5). */
    @JvmStatic fun cung(lunarYear: Int, male: Boolean): Int {
        var s: Int = lunarYear
        while (s > 9) s = Numerology.digitSum(s)
        var k: Int
        if (male) {
            k = (11 - s).mod(9)
            if (k == 0) k = 9
            if (k == 5) k = 2
        } else {
            k = (s + 4).mod(9)
            if (k == 0) k = 9
            if (k == 5) k = 8
        }
        return k
    }

    @JvmStatic fun dongTuMenh(cung: Int): Boolean = cung == 1 || cung == 3 || cung == 4 || cung == 9

    @JvmStatic fun huong(cung: Int): Array<String> = HUONG[cung]

    /** Độ (0 = Bắc, theo chiều kim đồng hồ) của tên hướng. */
    @JvmStatic fun degrees(h: String): Int {
        when (h) {
            "Bắc" -> return 0
            "Đông Bắc" -> return 45
            "Đông" -> return 90
            "Đông Nam" -> return 135
            "Nam" -> return 180
            "Tây Nam" -> return 225
            "Tây" -> return 270
            else -> return 315
        }
    }

    /** Tên hướng của một góc la bàn. */
    @JvmStatic fun dirName(deg: Float): String {
        val n: Array<String> = arrayOf("Bắc", "Đông Bắc", "Đông", "Đông Nam", "Nam", "Tây Nam", "Tây", "Tây Bắc")
        return n[(deg / 45f).roundToInt().mod(8)]
    }

    @JvmField val SON_24: Array<String> = arrayOf("Tý", "Quý", "Sửu", "Cấn", "Dần", "Giáp", "Mão", "Ất", "Thìn", "Tốn", "Tỵ", "Bính",
        "Ngọ", "Đinh", "Mùi", "Khôn", "Thân", "Canh", "Dậu", "Tân", "Tuất", "Càn", "Hợi", "Nhâm")

    /** Sơn (1 trong 24) của một góc; mỗi sơn rộng 15°, Tý ở giữa 352.5°–7.5°. */
    @JvmStatic fun son(deg: Float): String = SON_24[(floor((deg + 7.5f) / 15f).toInt()).mod(24)]
}
