package vn.lichviet.core

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.roundToLong
import kotlin.math.sin

/**
 * Tiết khí chính xác tới phút: thời điểm giao tiết (Mặt Trời qua kinh độ bội số 15°),
 * ngày thứ mấy trong tiết, tháng tiết khí (can chi), mô tả ngắn.
 */
class TietKhi(d: Int, m: Int, y: Int) {
    @JvmField val index: Int // 0..23 (0 = Xuân phân)
    @JvmField val name: String
    @JvmField val desc: String
    @JvmField val nextName: String
    @JvmField val startJdLocal: Double // thời điểm giao tiết hiện tại (JD theo giờ VN)
    @JvmField val nextJdLocal: Double // thời điểm giao tiết kế tiếp
    @JvmField val dayInTerm: Int // ngày thứ mấy trong tiết (1 = ngày giao tiết)
    @JvmField val termDays: Int // số ngày từ ngày giao tiết hiện tại tới ngày giao tiết kế
    @JvmField val monthCanChi: String // tháng tiết khí, vd "Kỷ Hợi"
    @JvmField val monthNumber: Int // tháng tiết khí theo số (1 = tháng Dần)

    init {
        val jd: Int = LunarCalendar.jdFromDate(d, m, y)
        val endOfDayUt: Double = jd + 0.5 - LunarCalendar.TZ / 24.0 - 1e-6 // 24:00 giờ VN
        val lon: Double = lonDeg(endOfDayUt)
        val k: Int = floor(lon / 15.0).toInt() % 24
        index = k
        name = NAME[k]
        desc = DESC[k]
        nextName = NAME[(k + 1) % 24]
        val startUt: Double = crossing(k * 15.0, endOfDayUt - wrap(lon - k * 15.0) / 0.98564736)
        val nextUt: Double = crossing(((k + 1) % 24) * 15.0, startUt + 15.2)
        startJdLocal = startUt + LunarCalendar.TZ / 24.0
        nextJdLocal = nextUt + LunarCalendar.TZ / 24.0
        val startDay: Int = LunarCalendar.jdUtToLocalDay(startUt)
        val nextDay: Int = LunarCalendar.jdUtToLocalDay(nextUt)
        dayInTerm = jd - startDay + 1
        termDays = nextDay - startDay

        // Tháng tiết khí: 0 = Dần (Lập xuân 315°) ... mỗi tháng gồm 2 tiết
        val monthIdx: Int = floor(((lon + 45.0) % 360.0) / 30.0).toInt()
        monthNumber = monthIdx + 1
        val tietYear: Int = (if (m <= 2 && monthIdx >= 10) y - 1 else y)
        val yearCan: Int = (tietYear + 6) % 10
        val can: Int = ((yearCan % 5) * 2 + 2 + monthIdx) % 10
        monthCanChi = DayInfo.CAN[can] + " " + DayInfo.CHI[(monthIdx + 2) % 12]
    }

    companion object {
        /** 24 tiết khí bắt đầu từ Xuân phân (0°). */
        @JvmField val NAME: Array<String> = DayInfo.TIET_KHI
        private val DESC: Array<String> = arrayOf(
            "Giữa xuân, ngày đêm dài bằng nhau; khí trời ấm, cây cối đâm chồi.",
            "Trời trong sáng, mùa tảo mộ, thăm viếng mộ phần tổ tiên.",
            "Mưa rào cuối xuân, thuận lợi gieo trồng ngũ cốc.",
            "Bắt đầu mùa hạ, nắng tăng, cây cối sinh trưởng mạnh.",
            "Lúa mùa hạ bắt đầu vào hạt, trời nóng dần.",
            "Lúa trổ bông có râu, thời điểm thu hoạch và gieo cấy vụ mới.",
            "Giữa hạ, ngày dài nhất năm; nên giữ sức, tránh nắng gắt.",
            "Nóng nhẹ, mưa nhiều; chú ý giữ gìn sức khỏe.",
            "Nóng nhất trong năm; nên nghỉ ngơi điều độ, uống đủ nước.",
            "Bắt đầu mùa thu, khí trời dịu dần.",
            "Hết nóng, trời trở nên mát mẻ.",
            "Sương trắng xuất hiện buổi sớm, khí thu rõ rệt.",
            "Giữa thu, ngày đêm dài bằng nhau; thời tiết dễ chịu.",
            "Sương lạnh, trời se se; nên giữ ấm cơ thể.",
            "Sương giáng xuống, cuối thu, cây cối bắt đầu rụng lá.",
            "Bắt đầu mùa đông, dương khí ẩn tàng; hợp dưỡng sức, tích lũy.",
            "Tuyết nhẹ ở phương Bắc, khí trời lạnh dần.",
            "Tuyết lớn, lạnh sâu; nên giữ ấm, hạn chế ra ngoài khi rét đậm.",
            "Giữa đông, đêm dài nhất năm; âm cực dương sinh.",
            "Rét nhẹ đầu tháng Chạp, chuẩn bị đón năm mới.",
            "Rét đậm nhất năm, cuối mùa đông.",
            "Bắt đầu mùa xuân, khởi đầu năm tiết khí mới.",
            "Mưa ẩm, băng tuyết tan, cây cối hồi sinh.",
            "Sấm động, sâu bọ thức dậy sau mùa đông."
        )

        /** Kinh độ biểu kiến của Mặt Trời (độ), có hiệu chỉnh quang sai, chương động và ΔT ≈ 69 giây. */
        private fun lonDeg(jdUt: Double): Double {
            val jdTt: Double = jdUt + 69.0 / 86400.0
            val t: Double = (jdTt - 2451545.0) / 36525.0
            val omega: Double = (125.04 - 1934.136 * t) * (PI / 180)
            val lon: Double = LunarCalendar.sunLongitude(jdTt) * 180.0 / PI - 0.00569 - 0.00478 * sin(omega)
            return ((lon % 360.0) + 360.0) % 360.0
        }

        private fun wrap(d: Double): Double {
            var d = d
            d = d % 360.0
            if (d > 180) d -= 360
            if (d < -180) d += 360
            return d
        }

        /** JD (UT) khi kinh độ Mặt Trời đạt target (độ), gần thời điểm guess. */
        @JvmStatic internal fun crossing(target: Double, guess: Double): Double {
            var t: Double = guess
            for (i in 0 until 8) t -= wrap(lonDeg(t) - target) / 0.98564736
            return t
        }

        /** "16:52 7/11" */
        @JvmStatic fun formatLocal(jdLocal: Double): String {
            var day: Int = floor(jdLocal + 0.5).toInt()
            val frac: Double = jdLocal + 0.5 - day
            var minutes: Int = (frac * 1440).roundToLong().toInt()
            if (minutes == 1440) { minutes = 0; day++ }
            val dt: IntArray = LunarCalendar.jdToDate(day)
            return (minutes / 60).toString().padStart(2, '0') + ":" + (minutes % 60).toString().padStart(2, '0') + " " + dt[0] + "/" + dt[1]
        }
    }
}
