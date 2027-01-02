package vn.lichviet.reminder

import vn.lichviet.core.DayInfo
import vn.lichviet.core.LunarCalendar
import vn.lichviet.data.AppSettings
import vn.lichviet.data.UserEvent

/**
 * Lập sẵn thông báo cho nhiều ngày tới. Dùng cho iOS: máy không cho ứng dụng tự chạy mỗi sáng
 * và chỉ giữ tối đa 64 thông báo chờ, nên phải đặt trước rồi đặt lại mỗi lần mở ứng dụng.
 */
object ReminderPlan {
    /** [jd]: ngày (giờ Việt Nam) sẽ hiện thông báo, vào giờ người dùng chọn. */
    data class Item(val id: String, val jd: Int, val title: String, val text: String)

    private const val MAX_DAYS = 366

    /** [fromJd]: ngày đầu tiên còn kịp nhắc. Hết chỗ thì mục cuối là lời nhắc mở lại ứng dụng. */
    fun build(fromJd: Int, settings: AppSettings, events: List<UserEvent>, limit: Int): List<Item> {
        val out = mutableListOf<Item>()
        for (jd in fromJd until fromJd + MAX_DAYS) {
            val d = LunarCalendar.jdToDate(jd)
            val notes = ReminderContent.build(DayInfo.of(d[0], d[1], d[2]), settings, events)
            if (out.size + notes.size > limit - 1) {
                out += Item("$jd-mo-lai", jd, "Mở Lịch Việt để nhận nhắc nhở tiếp",
                    "iPhone chỉ cho đặt trước một số thông báo. Mở ứng dụng một lần để đặt tiếp các ngày sau.")
                break
            }
            notes.forEachIndexed { i, n -> out += Item("$jd-$i", jd, n.title, n.text) }
        }
        return out
    }
}
