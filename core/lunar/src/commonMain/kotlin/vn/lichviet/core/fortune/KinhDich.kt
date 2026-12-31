package vn.lichviet.core.fortune

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic
import kotlin.random.Random

/** Gieo quẻ Kinh Dịch bằng 3 đồng xu, 6 lần (hào dưới lên trên). */
object KinhDich {
    /** Bát quái theo thứ tự: Càn, Chấn, Khảm, Cấn, Khôn, Tốn, Ly, Đoài. */
    @JvmField val QUAI: Array<String> = arrayOf("Càn", "Chấn", "Khảm", "Cấn", "Khôn", "Tốn", "Ly", "Đoài")
    @JvmField val TUONG: Array<String> = arrayOf("Thiên", "Lôi", "Thủy", "Sơn", "Địa", "Phong", "Hỏa", "Trạch")
    /** 3 hào (dưới -> trên), 1 = dương. */
    private val LINES: Array<IntArray> = arrayOf(intArrayOf(1, 1, 1), intArrayOf(1, 0, 0), intArrayOf(0, 1, 0), intArrayOf(0, 0, 1), intArrayOf(0, 0, 0), intArrayOf(0, 1, 1), intArrayOf(1, 0, 1), intArrayOf(1, 1, 0))
    /** Số quẻ Văn Vương: [quái trên][quái dưới]. */
    private val KW: Array<IntArray> = arrayOf(
        intArrayOf(1, 25, 6, 33, 12, 44, 13, 10),
        intArrayOf(34, 51, 40, 62, 16, 32, 55, 54),
        intArrayOf(5, 3, 29, 39, 8, 48, 63, 60),
        intArrayOf(26, 27, 4, 52, 23, 18, 22, 41),
        intArrayOf(11, 24, 7, 15, 2, 46, 36, 19),
        intArrayOf(9, 42, 59, 53, 20, 57, 37, 61),
        intArrayOf(14, 21, 64, 56, 35, 50, 30, 38),
        intArrayOf(43, 17, 47, 31, 45, 28, 49, 58)
    )
    @JvmField val TEN: Array<String> = arrayOf("", "Càn", "Khôn", "Truân", "Mông", "Nhu", "Tụng", "Sư", "Tỷ", "Tiểu Súc", "Lý",
        "Thái", "Bĩ", "Đồng Nhân", "Đại Hữu", "Khiêm", "Dự", "Tùy", "Cổ", "Lâm", "Quan",
        "Phệ Hạp", "Bí", "Bác", "Phục", "Vô Vọng", "Đại Súc", "Di", "Đại Quá", "Khảm", "Ly",
        "Hàm", "Hằng", "Độn", "Đại Tráng", "Tấn", "Minh Di", "Gia Nhân", "Khuê", "Kiển", "Giải",
        "Tổn", "Ích", "Quải", "Cấu", "Tụy", "Thăng", "Khốn", "Tỉnh", "Cách", "Đỉnh",
        "Chấn", "Cấn", "Tiệm", "Quy Muội", "Phong", "Lữ", "Tốn", "Đoài", "Hoán", "Tiết",
        "Trung Phu", "Tiểu Quá", "Ký Tế", "Vị Tế")
    class Cast {
        @JvmField val lines: IntArray = IntArray(6) // 6,7,8,9 (dưới -> trên)
        @JvmField var main: Int = 0
        @JvmField var changed: Int = 0 // số quẻ; changed = 0 nếu không có hào động
        @JvmField var mainName: String = ""
        @JvmField var changedName: String? = null
    }

    @JvmStatic internal fun trigram(l: IntArray): Int {
        for (i in 0 until 8) if (LINES[i][0] == l[0] && LINES[i][1] == l[1] && LINES[i][2] == l[2]) return i
        return 0
    }

    @JvmStatic fun number(yang: IntArray): Int {
        // 6 hào 0/1 dưới -> trên
        val lower: Int = trigram(intArrayOf(yang[0], yang[1], yang[2]))
        val upper: Int = trigram(intArrayOf(yang[3], yang[4], yang[5]))
        return KW[upper][lower]
    }

    @JvmStatic fun fullName(yang: IntArray): String {
        val lower: Int = trigram(intArrayOf(yang[0], yang[1], yang[2]))
        val upper: Int = trigram(intArrayOf(yang[3], yang[4], yang[5]))
        val n: Int = KW[upper][lower]
        if (upper == lower) return "Thuần " + QUAI[upper] + " (" + TEN[n] + ")"
        return TUONG[upper] + " " + TUONG[lower] + " " + TEN[n]
    }

    @JvmStatic fun cast(rnd: Random): Cast {
        val c: Cast = Cast()
        val a: IntArray = IntArray(6); val b: IntArray = IntArray(6)
        var moving: Boolean = false
        for (i in 0 until 6) {
            var sum: Int = 0
            for (k in 0 until 3) sum += (if (rnd.nextBoolean()) 3 else 2) // mặt ngửa 3, sấp 2
            c.lines[i] = sum
            a[i] = (if (sum == 7 || sum == 9) 1 else 0)
            b[i] = (if (sum == 6) 1 else (if (sum == 9) 0 else a[i]))
            if (sum == 6 || sum == 9) moving = true
        }
        c.main = number(a)
        c.mainName = fullName(a)
        if (moving) { c.changed = number(b); c.changedName = fullName(b) }
        return c
    }
}
