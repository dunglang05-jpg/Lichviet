package vn.lichviet.data

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNull
import kotlinx.serialization.json.JsonObject

class DuLieuTest {
    // Chuỗi đúng như bản Android 0.15.1 (org.json) đã lưu trong máy người dùng.
    private val suKienCu = """[{"id":1735600000000,"title":"Giỗ \"Ông\" 1\/2","day":15,"month":7,"year":0,"isLunar":true,"remind":3,"note":""}]"""
    private val thanhVienCu = """[{"id":5,"name":"Nguyễn Văn A","relation":"Ông","male":false,"bd":1,"bm":2,"by":1930,"dead":true,"dd":10,"dm":3,"dy":2001,"parent":7,"spouse":9,"note":"x"}]"""

    @Test fun docSuKienCu() {
        val e = UserEvent.fromJson(jsonArray(suKienCu)[0] as JsonObject)
        assertEquals(UserEvent(1735600000000, "Giỗ \"Ông\" 1/2", 15, 7, 0, true, 3, ""), e)
        assertEquals(e, UserEvent.fromJson(jsonObject(e.toJson().toString())))
    }

    @Test fun suKienThieuKhoa() {
        assertEquals(UserEvent(1, "a", 2, 3), UserEvent.fromJson(jsonObject("""{"id":1,"title":"a","day":2,"month":3}""")))
        assertFails { UserEvent.fromJson(jsonObject("""{"id":1,"day":2,"month":3}""")) }
    }

    @Test fun docThanhVienCu() {
        val m = Member.fromJson(jsonArray(thanhVienCu)[0] as JsonObject)
        assertEquals(Member(5, "Nguyễn Văn A", "Ông", false, 1, 2, 1930, true, 10, 3, 2001, 7, 9, "x"), m)
        assertEquals(m, Member.fromJson(jsonObject(m.toJson().toString())))
    }

    @Test fun ngayTheoGioVietNam() {
        assertContentEquals(intArrayOf(1, 1, 1970), Today.ymdAt(0))
        // 30/12/2026 16:59:59 UTC = 23:59:59 giờ Việt Nam; một giây sau là 31/12.
        assertContentEquals(intArrayOf(30, 12, 2026), Today.ymdAt(1798649999000))
        assertContentEquals(intArrayOf(31, 12, 2026), Today.ymdAt(1798650000000))
    }

    @Test fun ghepDiaChi() {
        assertEquals("H%C3%A0+N%E1%BB%99i%2C+Vi%E1%BB%87t", urlEncode("Hà Nội, Việt"))
        assertEquals("21.0285", fixedUs(21.02849, 4))
        assertEquals("-0.500", fixedUs(-0.5, 3))
    }

    @Test fun docThoiTiet() {
        val o = """{"latitude":21.0,"longitude":105.75,"current":{"temperature_2m":18.4,"apparent_temperature":17,"relative_humidity_2m":80,
            "wind_speed_10m":9.5,"wind_gusts_10m":20.1,"wind_direction_10m":45,"uv_index":2.5,"weather_code":3,"is_day":0},
            "hourly":{"time":["2026-12-31T00:00","2026-12-31T01:00"],"temperature_2m":[18.0,17],"weather_code":[3,61],"precipitation_probability":[null,40]},
            "daily":{"time":["2026-12-31"],"weather_code":[61],"temperature_2m_max":[20.5],"temperature_2m_min":[14],
            "sunrise":["2026-12-31T06:33"],"sunset":["2026-12-31T17:25"]}}"""
        val air = """{"current":{"us_aqi":155,"pm2_5":60.1},"hourly":{"time":["2026-12-31T00:00","2026-12-31T01:00"],"us_aqi":[150,null]}}"""
        val w = WeatherRepository.parse(jsonObject(o), "Hà Nội", 9, air)
        assertEquals(false, w.isDay)
        assertEquals(listOf(Weather.Hour("00:00", 18.0, 3, 0), Weather.Hour("01:00", 17.0, 61, 40)), w.hours)
        assertEquals("06:33", w.day(2026, 12, 31)!!.sunrise)
        assertEquals(listOf("00:00" to 150), w.air!!.hours)
        assertNull(WeatherRepository.parse(jsonObject(o), "", 9, null).air)
        assertEquals("Đông Bắc", Weather.direction(w.windDir))
    }
}
