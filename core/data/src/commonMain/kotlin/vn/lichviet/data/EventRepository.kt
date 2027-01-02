package vn.lichviet.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import vn.lichviet.core.Countdown
import vn.lichviet.core.LunarCalendar

/** Lưu sự kiện người dùng (JSON trong SharedPreferences). Có thể thay bằng Room sau này mà không đổi API. */
class EventRepository private constructor(context: AppContext) {
    private val prefs = context.kvStore("events")
    private val _events = MutableStateFlow(load())
    val events: StateFlow<List<UserEvent>> = _events

    private fun load(): List<UserEvent> {
        return decode(prefs.getString(KEY, null) ?: return emptyList())
    }

    private fun save(list: List<UserEvent>) {
        prefs.put(KEY to encode(list))
        _events.value = list
    }

    fun upsert(event: UserEvent) {
        val list = _events.value.filterNot { it.id == event.id } + event
        save(list)
    }

    fun delete(id: Long) = save(_events.value.filterNot { it.id == id })

    fun newId(): Long = nowMillis()

    /** Sự kiện kèm ngày dương (JDN) lần tới, sắp xếp gần nhất trước. */
    fun upcoming(fromD: Int, fromM: Int, fromY: Int): List<Pair<UserEvent, Int>> = upcoming(_events.value, fromD, fromM, fromY)

    companion object {
        private const val KEY = "list"

        @kotlin.concurrent.Volatile private var instance: EventRepository? = null
        fun get(context: AppContext): EventRepository =
            instance ?: locked(this) { instance ?: EventRepository(context).also { instance = it } }

        internal fun encode(list: List<UserEvent>): String = JsonArray(list.map { it.toJson() }).toString()
        internal fun decode(raw: String): List<UserEvent> = runCatching {
            jsonArray(raw).map { UserEvent.fromJson(it as JsonObject) }
        }.getOrDefault(emptyList())

        internal fun upcoming(events: List<UserEvent>, fromD: Int, fromM: Int, fromY: Int): List<Pair<UserEvent, Int>> {
            val fromJd = LunarCalendar.jdFromDate(fromD, fromM, fromY)
            return events.mapNotNull { e ->
                val jd = nextOccurrence(e, fromD, fromM, fromY)
                if (jd >= fromJd) e to jd else null
            }.sortedBy { it.second }
        }

        /** JDN lần tới của sự kiện tính từ ngày cho trước; -1 nếu sự kiện một lần đã qua. */
        fun nextOccurrence(e: UserEvent, fromD: Int, fromM: Int, fromY: Int): Int = when {
            e.isLunar && e.repeatsYearly -> Countdown.nextLunarYearly(e.day, e.month, fromD, fromM, fromY)
            e.isLunar -> Countdown.lunarToJd(e.day, e.month, e.year)
            e.repeatsYearly -> Countdown.nextSolarYearly(e.day, e.month, fromD, fromM, fromY)
            else -> LunarCalendar.jdFromDate(e.day, e.month, e.year)
        }
    }
}
