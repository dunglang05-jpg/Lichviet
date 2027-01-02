package vn.lichviet.core

import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToLong

/** Pha trăng, tuổi trăng, độ sáng và các mốc trăng sắp tới (giờ Việt Nam). */
class MoonPhase private constructor(age: Double) {
    @JvmField val age: Double // ngày, 0..29.53
    @JvmField val fraction: Double // 0..1 theo chu kỳ
    @JvmField val illumination: Int // % phần sáng
    @JvmField val phaseIndex: Int // 0..7
    @JvmField val phaseName: String
    @JvmField val waxing: Boolean

    init {
        this.age = age
        this.fraction = age / SYNODIC
        this.illumination = ((1 - cos(2 * PI * fraction)) / 2 * 100).roundToLong().toInt()
        this.phaseIndex = floor(fraction * 8 + 0.5).toInt() % 8
        this.phaseName = PHASE_NAMES[phaseIndex]
        this.waxing = fraction < 0.5
    }

    /** Một mốc trăng: loại (0 mới, 1 thượng huyền, 2 tròn, 3 hạ huyền) và ngày dương. */
    class Event internal constructor(type: Int, jdn: Int) {
        @JvmField val type: Int
        @JvmField val day: Int
        @JvmField val month: Int
        @JvmField val year: Int
        @JvmField val name: String
        init {
            this.type = type
            val dt: IntArray = LunarCalendar.jdToDate(jdn)
            day = dt[0]; month = dt[1]; year = dt[2]
            name = arrayOf("Trăng mới", "Thượng huyền", "Trăng tròn", "Hạ huyền")[type]
        }
    }

    companion object {
        const val SYNODIC: Double = 29.530588853
        @JvmField val PHASE_NAMES: Array<String> = arrayOf(
            "Trăng mới (sóc)", "Trăng lưỡi liềm đầu tháng", "Trăng thượng huyền", "Trăng khuyết đầu tháng",
            "Trăng tròn (vọng)", "Trăng khuyết cuối tháng", "Trăng hạ huyền", "Trăng lưỡi liềm cuối tháng"
        )

        /** Pha trăng lúc 20h tối (giờ VN) của ngày dương lịch. */
        @JvmStatic fun of(d: Int, m: Int, y: Int): MoonPhase = at(d, m, y, 20.0)

        @JvmStatic fun at(d: Int, m: Int, y: Int, hourLocal: Double): MoonPhase {
            val jdn: Int = LunarCalendar.jdFromDate(d, m, y)
            val jdUt: Double = jdn - 0.5 + (hourLocal - LunarCalendar.TZ) / 24.0
            return MoonPhase(LunarCalendar.moonAge(jdUt))
        }

        /** {@code count} mốc trăng kể từ ngày đã cho (gồm cả hôm nay). Mốc phần tư là ước lượng ±1 ngày. */
        @JvmStatic fun upcoming(d: Int, m: Int, y: Int, count: Int): List<Event> {
            val startJdn: Int = LunarCalendar.jdFromDate(d, m, y)
            val jdUt: Double = startJdn - 0.5 - LunarCalendar.TZ / 24.0
            var k: Int = LunarCalendar.newMoonIndexAtOrBefore(jdUt)
            val out: MutableList<Event> = ArrayList()
            while (out.size < count) {
                val nm: Double = LunarCalendar.newMoon(k)
                val next: Double = LunarCalendar.newMoon(k + 1)
                val len: Double = next - nm
                for (t in 0 until 4) {
                    if (out.size >= count) break
                    val day: Int = LunarCalendar.jdUtToLocalDay(nm + len * t / 4.0)
                    if (day >= startJdn) out.add(Event(t, day))
                }
                k++
            }
            return out
        }
    }
}
