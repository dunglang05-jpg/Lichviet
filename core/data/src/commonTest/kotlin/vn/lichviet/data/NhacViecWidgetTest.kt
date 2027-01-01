package vn.lichviet.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import vn.lichviet.core.LunarCalendar
import vn.lichviet.reminder.ReminderPlan
import vn.lichviet.widget.WidgetData

class NhacViecWidgetTest {
    private val jd = LunarCalendar.jdFromDate(1, 2, 2027)
    private val im = AppSettings(morningNotify = false, remindSocVong = false, remindHolidays = false)

    @Test fun nhacMoiSangKhongVuotGioiHan() {
        val p = ReminderPlan.build(jd, AppSettings(), emptyList(), 60)
        assertEquals(60, p.size)
        assertEquals(60, p.map { it.id }.toSet().size)
        assertEquals("Thứ Hai 1/2 · Âm lịch 25/12", p[0].title)
        assertTrue(p.last().title.startsWith("Mở Lịch Việt"))
        assertEquals(p.map { it.jd }.sorted(), p.map { it.jd })
        // Mùng 1 Tết Đinh Mùi là 6/2/2027: nhắc vào ngày 5/2
        val truocTet = p.filter { it.jd == LunarCalendar.jdFromDate(5, 2, 2027) }.map { it.title }
        assertTrue("Ngày mai mùng 1 âm lịch" in truocTet, truocTet.toString())
        assertTrue(truocTet.any { it == "Ngày mai: Mùng 1 Tết Nguyên đán" }, truocTet.toString())
    }

    @Test fun chiNhacSuKien() {
        assertEquals(emptyList(), ReminderPlan.build(jd, im, emptyList(), 60))
        val p = ReminderPlan.build(jd, im, listOf(UserEvent(1, "Giỗ ông", 10, 1, remindDaysBefore = 3)), 60)
        val gio = LunarCalendar.jdFromDate(15, 2, 2027)
        assertEquals(listOf(gio - 3 to "Còn 3 ngày: Giỗ ông", gio to "Hôm nay: Giỗ ông"), p.take(2).map { it.jd to it.title })
    }

    @Test fun gioVietNam() {
        assertEquals(1735603200000L, Today.millisAt(Today.EPOCH_JD + 20088, 7)) // 31/12/2024 00:00 UTC = 7 giờ sáng VN
        assertEquals(Today.EPOCH_JD + 20088, Today.jdAt(1735603200000L))
        assertEquals(jd, Today.jdAt(Today.millisAt(jd, 0)))
        assertEquals(jd - 1, Today.jdAt(Today.millisAt(jd, 0) - 1))
    }

    @Test fun noiDungWidget() {
        val d = WidgetData.day(jd, 0, listOf(UserEvent(1, "Giỗ ông", 10, 1, note = "x")), null)
        assertEquals("THỨ HAI", d.weekday); assertEquals("1", d.solarDay); assertEquals("25/12 âm lịch", d.lunarLine)
        assertEquals("Còn 14 ngày: Giỗ ông", d.event); assertNull(d.weather)
        val w = WidgetData.week(jd + 2, true, null)
        assertEquals("Tuần 1/2 – 7/2/2027", w.title); assertEquals(3, w.cells[2].style); assertEquals("1/1", w.cells[5].lunar)
        val m = WidgetData.month(jd, false)
        assertEquals(42, m.cells.size); assertEquals("CN", m.heads[0]); assertEquals("31", m.cells[0].solar); assertEquals(2, m.cells[0].style)
        assertEquals(3, m.cells[1].style)
    }
}
