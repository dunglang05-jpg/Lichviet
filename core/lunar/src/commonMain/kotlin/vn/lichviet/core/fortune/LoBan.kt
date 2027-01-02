package vn.lichviet.core.fortune

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/** Thước Lỗ Ban: 52,2 cm (thông thủy), 42,9 cm (âm phần), 38,8 cm (dương trạch). */
object LoBan {
    @JvmField val TYPE: Array<String> = arrayOf("Thước Lỗ Ban 52,2 cm (thông thủy)", "Thước Lỗ Ban 42,9 cm (dương trạch)", "Thước Lỗ Ban 38,8 cm (âm phần)")
    @JvmField val LEN: DoubleArray = doubleArrayOf(52.2, 42.9, 38.8)
    @JvmField val CUNG: Array<Array<String>> = arrayOf(
        arrayOf("Quý Nhân", "Hiểm Họa", "Thiên Tai", "Thiên Tài", "Nhân Lộc", "Cô Độc", "Thiên Tặc", "Tể Tướng"),
        arrayOf("Tài", "Bệnh", "Ly", "Nghĩa", "Quan", "Kiếp", "Hại", "Bản"),
        arrayOf("Đinh", "Hại", "Vượng", "Khổ", "Nghĩa", "Quan", "Tử", "Hưng", "Thất", "Tài")
    )
    /** Cung nhỏ trong từng cung lớn, chia đều (vansunhuy.net, alux.com.vn, phongthuyphunggia.com). */
    @JvmField val SUB: Array<Array<Array<String>>> = arrayOf(
        arrayOf(
            arrayOf("Quyền lộc", "Trung tín", "Tác quan", "Phát đạt", "Thông minh"),
            arrayOf("Án thành", "Hỗn nhân", "Thất hiếu", "Tai họa", "Trường bệnh"),
            arrayOf("Hoàn tử", "Quan tài", "Thân tàn", "Thất tài", "Hệ quả"),
            arrayOf("Thi thơ", "Văn học", "Thanh quý", "Tác lộc", "Thiên lộc"),
            arrayOf("Trí tôn", "Phú quý", "Tiến bửu", "Thập thiện", "Văn chương"),
            arrayOf("Bạc nghịch", "Vô vọng", "Ly tán", "Tửu thục", "Dâm dục"),
            arrayOf("Phong bệnh", "Chiêu ôn", "Ôn tài", "Ngục tù", "Quan tài"),
            arrayOf("Đại tài", "Thi thơ", "Hoạch tài", "Hiếu tử", "Quý nhân")
        ),
        arrayOf(
            arrayOf("Tài đức", "Bảo khố", "Lục hợp", "Nghênh phúc"),
            arrayOf("Thoái tài", "Công sự", "Lao chấp", "Cô quả"),
            arrayOf("Trường khổ", "Kiếp tài", "Quan quỷ", "Thất thoát"),
            arrayOf("Thêm đinh", "Lợi ích", "Quý tử", "Đại cát"),
            arrayOf("Thuận khoa", "Hoạch tài", "Tấn ích", "Phú quý"),
            arrayOf("Tử biệt", "Thoái khẩu", "Ly hương", "Thất tài"),
            arrayOf("Họa chí", "Tử tuyệt", "Lâm bệnh", "Khẩu thiệt"),
            arrayOf("Tài chí", "Đăng khoa", "Tiến bảo", "Hưng vượng")
        ),
        arrayOf(
            arrayOf("Phúc tinh", "Đỗ đạt", "Tài vượng", "Đăng khoa"),
            arrayOf("Khẩu thiệt", "Lâm bệnh", "Tử tuyệt", "Tai chí"),
            arrayOf("Thiên đức", "Hỷ sự", "Tiến bảo", "Thêm phúc"),
            arrayOf("Thất thoát", "Quan quỷ", "Kiếp tài", "Vô tự"),
            arrayOf("Đại cát", "Tài vượng", "Ích lợi", "Thiên khố"),
            arrayOf("Phú quý", "Tiến bảo", "Tài lộc", "Thuận khoa"),
            arrayOf("Ly hương", "Tử biệt", "Thoái đinh", "Thất tài"),
            arrayOf("Đăng khoa", "Quý tử", "Thêm đinh", "Hưng vượng"),
            arrayOf("Cô quả", "Lao chấp", "Công sự", "Thoái tài"),
            arrayOf("Nghênh phúc", "Lục hợp", "Tiến bảo", "Tài đức")
        )
    )
    /** Ý nghĩa tóm tắt của cung lớn (vansunhuy.net). */
    @JvmField val Y: Array<Array<String>> = arrayOf(
        arrayOf("Mọi việc hanh thông, có quý nhân giúp, tài lộc và con cái thuận lợi.", "Hao tài, công việc trắc trở, cuộc sống khó khăn.",
         "Tai ương, bệnh tật, mất mát, vợ chồng bất hòa.", "Gia cảnh khấm khá, may mắn về tài lộc, con cái hiếu thảo.",
         "Gia chủ phát triển, con cái học giỏi, gia đình yên ổn, phú quý.", "Hao tài tốn của, chia ly, con cái ngỗ nghịch.",
         "Bệnh tật bất ngờ, tai họa, vướng lao lý.", "Hanh thông mọi mặt, công danh và tài lộc đủ đầy."),
        arrayOf("Nhiều tài lộc, tiền bạc dồi dào, làm gì cũng thuận ý.", "Hao tiền, dễ dính thị phi, cuộc sống khó khăn.",
         "Thị phi, hao tài, công việc đình trệ.", "Nhiều may mắn, gia đình êm ấm.", "Công danh hanh thông, tiền tài phát đạt.",
         "Dễ gặp tai nạn, mất mát, phải tha hương.", "Nhiều bất trắc, bệnh tật, gia đình bất hòa.", "Cầu được tiền, thi cử đỗ đạt, có quý nhân giúp."),
        arrayOf("Nhiều may mắn, tiền bạc đến, con cái ngoan, thi cử đỗ đạt.", "Cẩn thận lời nói, dễ ốm đau.", "Thịnh vượng, tài lộc dồi dào, có việc vui.",
         "Hao tiền tốn của, tranh chấp không thành.", "Đại cát, tiền bạc đến, được quý nhân phù trợ.", "Cầu gì được nấy, nhanh giàu có.",
         "Chia lìa, xa quê, mất tiền.", "Hưng thịnh, làm ăn phát đạt, con cái giỏi giang.", "Mất mát, cô đơn, làm ăn thất bát.",
         "Nhiều phúc lộc, tiền bạc đến, được người kính trọng.")
    )

    /** Chỉ số cung nhỏ trong cung lớn. */
    @JvmStatic fun sub(type: Int, cm: Double): Int {
        val len: Double = LEN[type]; val n: Int = CUNG[type].size
        val w: Double = len / n; val r: Double = cm % len
        val big: Int = cung(type, cm); val k: Int = SUB[type][big].size
        val i: Int = floor((r - big * w) / (w / k)).toInt()
        return min(k - 1, max(0, i))
    }

    /** Khoảng [từ, đến] cm của cung lớn chứa [cm]. */
    @JvmStatic fun range(type: Int, cm: Double): DoubleArray {
        val len: Double = LEN[type]; val w: Double = len / CUNG[type].size
        val base: Double = floor(cm / len) * len + cung(type, cm) * w
        return doubleArrayOf(base, base + w)
    }

    @JvmField val TOT: Array<BooleanArray> = arrayOf(
        booleanArrayOf(true, false, false, true, true, false, false, true),
        booleanArrayOf(true, false, false, true, true, false, false, true),
        booleanArrayOf(true, false, true, false, true, true, false, true, false, true)
    )

    /** Chỉ số cung của kích thước [cm] trên thước [type]. */
    @JvmStatic fun cung(type: Int, cm: Double): Int {
        val len: Double = LEN[type]
        val n: Int = CUNG[type].size
        val r: Double = cm % len
        val i: Int = floor(r / (len / n)).toInt()
        return min(n - 1, max(0, i))
    }

    @JvmStatic fun tot(type: Int, cm: Double): Boolean = TOT[type][cung(type, cm)]

    /** Kích thước tốt gần nhất (bước 0,5 cm) quanh [cm]. */
    @JvmStatic fun nearestGood(type: Int, cm: Double): Double {
        var d: Double = 0.0
        while (d < 30) {
            if (cm - d > 0 && tot(type, cm - d)) return cm - d
            if (tot(type, cm + d)) return cm + d
            d += 0.5
        }
        return cm
    }
}
