package vn.lichviet.core.fortune

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic
import kotlin.math.max
import kotlin.math.min

/**
 * Cân xương tính số (cân lượng chỉ): cộng trọng lượng của năm (can chi), tháng, ngày, giờ sinh âm lịch.
 * Đơn vị là chỉ; 10 chỉ = 1 lượng. Bảng theo tracuutuvi.com, đối chiếu hocvienlyso.org, thayungkhiem.vn.
 */
object CanXuong {
    /** Giờ Tý..Hợi (chỉ). */
    @JvmField internal val GIO: IntArray = intArrayOf(16, 6, 7, 10, 9, 16, 10, 8, 8, 9, 6, 6)
    /** Tháng 1..12 (chỉ). */
    @JvmField internal val THANG: IntArray = intArrayOf(6, 7, 18, 9, 5, 16, 9, 15, 18, 18, 9, 5)
    /** Ngày 1..30 (chỉ). */
    @JvmField internal val NGAY: IntArray = intArrayOf(5, 10, 8, 15, 16, 15, 8, 16, 8, 16, 9, 17, 8, 17, 10, 8, 9, 18, 5, 15, 10, 9, 8, 9, 15, 18, 7, 8, 16, 6)
    /**
     * Năm theo chi (Tý..Hợi), mỗi chi 5 can theo thứ tự xuất hiện: chi dương dùng Giáp, Bính, Mậu, Canh, Nhâm;
     * chi âm dùng Ất, Đinh, Kỷ, Tân, Quý.
     */
    @JvmField internal val NAM: Array<IntArray> = arrayOf(
        intArrayOf(12, 16, 15, 7, 5), // Tý
        intArrayOf(9, 8, 8, 7, 5), // Sửu
        intArrayOf(12, 6, 8, 9, 9), // Dần
        intArrayOf(8, 7, 19, 12, 12), // Mão
        intArrayOf(8, 8, 12, 12, 10), // Thìn
        intArrayOf(7, 6, 5, 6, 7), // Tỵ
        intArrayOf(15, 13, 19, 9, 8), // Ngọ
        intArrayOf(6, 5, 6, 8, 7), // Mùi
        intArrayOf(5, 5, 14, 8, 7), // Thân
        intArrayOf(15, 14, 5, 16, 8), // Dậu
        intArrayOf(5, 6, 14, 9, 10), // Tuất
        intArrayOf(9, 16, 9, 17, 7) // Hợi
    )

    /** can 0 = Giáp … 9 = Quý; chi 0 = Tý … 11 = Hợi. */
    @JvmStatic fun nam(can: Int, chi: Int): Int = NAM[chi][can / 2]
    @JvmStatic fun thang(m: Int): Int = THANG[max(1, min(12, m)) - 1]
    @JvmStatic fun ngay(d: Int): Int = NGAY[max(1, min(30, d)) - 1]
    @JvmStatic fun gio(chi: Int): Int = GIO[chi]

    @JvmStatic fun total(can: Int, chi: Int, month: Int, day: Int, hourChi: Int): Int = nam(can, chi) + thang(month) + ngay(day) + gio(hourChi)

    /** "4 lượng 6 chỉ". */
    @JvmStatic fun text(chi10: Int): String {
        val l: Int = chi10 / 10; val c: Int = chi10 % 10
        return "" + l + " lượng" + (if (c > 0) " " + c + " chỉ" else "")
    }

    /** Ý nghĩa tóm lược theo tổng (2 lượng 1 chỉ … 7 lượng 2 chỉ), diễn đạt lại từ tracuutuvi.com. */
    @JvmStatic fun meaning(t: Int): String {
        when (t) {
            21 -> return "Mức thấp nhất: đời nhiều vất vả, cô đơn, hay gặp phiền muộn, lo âu."
            22 -> return "Làm lụng không ngơi mà vẫn thiếu thốn; hôn nhân dễ căng thẳng."
            23 -> return "Gặp trở ngại suốt đời, ít được gia đình nâng đỡ."
            24 -> return "Phải xa quê mới dễ sống, ít chỗ dựa từ gia đình."
            25 -> return "Phải tự lực; đường lập nghiệp nhiều khó khăn."
            26 -> return "Nhiều trắc trở, làm ăn hay thất bại; nam giới thường phải đi xa lập nghiệp."
            27 -> return "Ít của cải, thường lo chuyện tiền bạc, ít người giúp đỡ."
            28 -> return "Khó ổn định chỗ ở, làm ăn vất vả."
            29 -> return "Tuổi trẻ vất vả, trung niên yên ổn, về già đủ đầy."
            30 -> return "Siêng năng, tiết kiệm; dù vất vả nhưng tuổi già an nhàn."
            31 -> return "Kiếm tiền không dễ; trung niên ổn định, có tích lũy."
            32 -> return "Tuổi trẻ kém may; trung niên làm ăn phát đạt, sự nghiệp đi lên."
            33 -> return "Thời trẻ vất vả, về sau tài chính ổn định."
            34 -> return "Tính nóng vội, hay xa nhà; tu tâm, làm việc thiện được cho là giúp ích."
            35 -> return "Không được hưởng gia sản, nhưng chí lớn; cần rèn luyện bản thân."
            36 -> return "Đời sống thoải mái, cơ hội đến dễ dàng."
            37 -> return "Chăm chỉ, ngay thẳng, có tài; tự lập nên sự nghiệp."
            38 -> return "Thanh nhã; sớm thành đạt, có địa vị và danh tiếng."
            39 -> return "Nhiều khó khăn; trung niên tiến bộ dần và ổn định."
            40 -> return "Có phúc; thời trẻ vất vả, về sau sung túc."
            41 -> return "Thông minh sắc sảo, đời đầy đủ; trung niên gặp phúc."
            42 -> return "Ít được gia đình hỗ trợ; tự gây dựng, đỉnh cao ở trung niên."
            43 -> return "Phong thái nho nhã, điềm tĩnh; cuộc sống êm ả."
            44 -> return "Thời trẻ khó khăn về tiền bạc, về sau sung túc bên gia đình."
            45 -> return "Thuận lợi về sự nghiệp, là chỗ dựa cho người khác; đường hôn nhân hoặc con cái có trắc trở."
            46 -> return "Hạnh phúc, đủ đầy; được cho là phát khi đổi chỗ ở hoặc đổi tên."
            47 -> return "Thời trẻ lận đận, về sau thoải mái, phát đạt."
            48 -> return "Nhiều trắc trở, kết quả thường không như mong muốn; phải tự lập."
            49 -> return "Phúc lớn; được kính trọng, đời sống sung túc."
            50 -> return "Có quý nhân và may mắn; coi trọng tiền bạc; trung niên thoải mái."
            51 -> return "Thịnh vượng; người thân giỏi giang, hỗ trợ; làm ăn thành công."
            52 -> return "Thông minh, nhiều tài; dễ gặp may mà không tốn nhiều công sức."
            53 -> return "Cả đời phú quý, vinh hiển."
            54 -> return "Thông minh, giỏi giao tiếp; cuộc sống êm đềm, dễ thành công."
            55 -> return "Thời trẻ nhiều lo toan, về già thịnh vượng."
            56 -> return "Giàu có và hạnh phúc."
            57 -> return "Có năng lực, được nhiều người nể phục."
            58 -> return "Có chí lớn và danh tiếng; gia đình thành đạt nhờ con cái."
            59 -> return "Có thể theo đường công danh; tính thẳng, nóng; tự lập."
            60 -> return "Bền bỉ; thành công thuận lợi, giàu có."
            61 -> return "Cuộc sống hạnh phúc, sự nghiệp tốt."
            62 -> return "Phúc lộc dồi dào về mọi mặt."
            63 -> return "Biết nắm bắt thời cơ; có địa vị cao."
            64 -> return "Giàu có, hạnh phúc trọn đời."
            65 -> return "Phúc lớn, nhiều quý nhân; theo đường công danh; gia đình vẻ vang."
            66 -> return "Phúc vượt trội, địa vị cao, gia đình êm ấm."
            67 -> return "Giàu sang, hạnh phúc suốt đời."
            68 -> return "Kiếm được nhiều nhưng khó giữ tiền, của dễ hao."
            69 -> return "Được thừa hưởng của cải; không giữ gìn thì dễ mất nhanh."
            70 -> return "Thành công không phải vất vả; phú quý, vinh hiển."
            71 -> return "May mắn hiếm có; giàu sang, vinh hiển."
            72 -> return "Nhiều may mắn, sức khỏe tốt, sự nghiệp phát triển."
            else -> return (if (t < 21) "Thấp hơn mức thấp nhất trong bảng (2 lượng 1 chỉ)." else "Cao hơn mức cao nhất trong bảng (7 lượng 2 chỉ).")
        }
    }
}
