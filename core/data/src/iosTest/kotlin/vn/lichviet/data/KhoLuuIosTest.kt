package vn.lichviet.data

import kotlin.test.Test
import kotlin.test.assertEquals

class KhoLuuIosTest {
    @Test fun ghiRoiDoc() {
        val k = IosContext.kvStore("thu")
        k.put("s" to "Tết", "i" to 7, "l" to 1735600000000L, "b" to false)
        assertEquals("Tết", k.getString("s", null))
        assertEquals(7, k.getInt("i", 0))
        assertEquals(1735600000000L, k.getLong("l", 0))
        assertEquals(false, k.getBoolean("b", true))
        k.put("s" to null)
        assertEquals("trống", k.getString("s", "trống"))
        assertEquals(true, k.getBoolean("chuaCo", true))
    }

    @Test fun caiDatGiuLai() {
        SettingsRepository.get(IosContext).update { it.copy(userName = "Dũng", notifyHour = 5) }
        assertEquals("Dũng", IosContext.kvStore("settings").getString("userName", ""))
        assertEquals(5, IosContext.kvStore("settings").getInt("notifyHour", 7))
    }

    @Test fun soThapPhan() = assertEquals("12", fixed(12.4, 0))
}
