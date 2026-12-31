package vn.lichviet.core

import kotlin.jvm.JvmStatic

/** Tìm ngày thuận tiện cho một việc trong khoảng thời gian. */
object GoodDayFinder {
    /**
     * Ngày có đạt cho việc này không: Trực hợp; không phạm Tam Nương, Nguyệt Kỵ, Dương Công, Thụ Tử
     * (và Sát Chủ với việc lớn); không có sao xấu kỵ riêng việc đó; điểm ngày >= 3.
     */
    @JvmStatic fun suits(d: DayInfo, a: Activity): Boolean {
        if (!a.trucFits(d.trucIndex)) return false
        if (d.tamNuong || d.nguyetKy) return false
        if (d.score < 3) return false
        val al: Almanac = d.almanac()
        for (k in al.kyNhat) {
            if (k.name.startsWith("Dương Công") || (k.name == "Thụ Tử")) return false
            if (a.avoidSatChu && k.name.startsWith("Sát Chủ")) return false
        }
        for (s in al.badStars) if (a.badStarHits(s)) return false
        return true
    }

    /** Lý do một ngày không hợp với việc (để hiển thị), hoặc null nếu hợp. */
    @JvmStatic fun whyNot(d: DayInfo, a: Activity): String? {
        if (!a.trucFits(d.trucIndex)) return "Trực " + d.truc + " không hợp " + a.label.lowercase()
        if (d.tamNuong) return "Phạm ngày Tam Nương"
        if (d.nguyetKy) return "Phạm ngày Nguyệt Kỵ"
        for (k in d.almanac().kyNhat) {
            if (k.name.startsWith("Dương Công") || (k.name == "Thụ Tử")) return "Phạm ngày " + k.name
            if (a.avoidSatChu && k.name.startsWith("Sát Chủ")) return "Phạm ngày " + k.name
        }
        for (s in d.almanac().badStars) if (a.badStarHits(s)) return "Gặp sao " + s.name + ": " + s.desc
        if (d.score < 3) return "Điểm ngày thấp (" + d.score + "/5)"
        return null
    }

    /** Tìm tối đa {@code limit} ngày phù hợp trong {@code days} ngày kể từ ngày bắt đầu, xếp theo thời gian. */
    @JvmStatic fun find(a: Activity, d: Int, m: Int, y: Int, days: Int, limit: Int): List<DayInfo> {
        val out: MutableList<DayInfo> = ArrayList()
        val jd: Int = LunarCalendar.jdFromDate(d, m, y)
        for (i in 0 until days) {
            if (out.size >= limit) break
            val dt: IntArray = LunarCalendar.jdToDate(jd + i)
            val di: DayInfo = DayInfo.of(dt[0], dt[1], dt[2])
            if (suits(di, a)) out.add(di)
        }
        return out
    }

    /** Các việc hợp với ngày này. */
    @JvmStatic fun activitiesFor(d: DayInfo): List<Activity> {
        val out: MutableList<Activity> = ArrayList()
        for (a in Activity.values()) if (suits(d, a)) out.add(a)
        return out
    }
}
