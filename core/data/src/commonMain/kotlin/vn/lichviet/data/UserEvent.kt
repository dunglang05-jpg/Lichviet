package vn.lichviet.data

import kotlinx.serialization.json.JsonObject

/**
 * Sự kiện của người dùng: sinh nhật, ngày giỗ, kỷ niệm...
 * [isLunar] = true thì [day]/[month] là ngày âm lịch, lặp lại hằng năm theo âm lịch.
 * [year] = 0 nghĩa là lặp hằng năm; khác 0 là sự kiện một lần.
 */
data class UserEvent(
    val id: Long,
    val title: String,
    val day: Int,
    val month: Int,
    val year: Int = 0,
    val isLunar: Boolean = true,
    val remindDaysBefore: Int = 1,
    val note: String = "",
) {
    val repeatsYearly: Boolean get() = year == 0

    fun toJson(): JsonObject = jsonOf(
        "id" to id, "title" to title, "day" to day, "month" to month,
        "year" to year, "isLunar" to isLunar, "remind" to remindDaysBefore, "note" to note,
    )

    companion object {
        fun fromJson(o: JsonObject) = UserEvent(
            id = o.needLong("id"),
            title = o.needString("title"),
            day = o.needInt("day"),
            month = o.needInt("month"),
            year = o.optInt("year", 0),
            isLunar = o.optBoolean("isLunar", true),
            remindDaysBefore = o.optInt("remind", 1),
            note = o.optString("note", ""),
        )
    }
}
