package vn.lichviet.core.fortune

import kotlin.jvm.JvmField

/** Khuyến nghị vận động của WHO và Bộ Y tế (nguồn: Sources.SUC_KHOE). */
object SongKhoe {
    @JvmField val KHUYEN_NGHI: Array<Array<String>> = arrayOf(
        arrayOf("Người trưởng thành", "150–300 phút mỗi tuần vận động cường độ vừa, hoặc 75–150 phút cường độ mạnh (đi bộ nhanh, đạp xe, bơi, chạy...)."),
        arrayOf("Trẻ 5–17 tuổi", "Trung bình ít nhất 60 phút mỗi ngày."),
        arrayOf("Người từ 60 tuổi", "Như người trưởng thành, thêm bài tập thăng bằng ít nhất 3 ngày mỗi tuần để giảm nguy cơ té ngã."),
        arrayOf("Mọi lứa tuổi", "Hạn chế thời gian ngồi yên, thay bằng bất kỳ hoạt động thể chất nào."),
        arrayOf("Phụ nữ mang thai, người bệnh mạn tính", "Vẫn có thể tập nếu chọn hình thức phù hợp và theo hướng dẫn của cán bộ y tế.")
    )
}
