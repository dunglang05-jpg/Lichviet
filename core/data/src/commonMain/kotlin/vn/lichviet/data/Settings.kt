package vn.lichviet.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Cài đặt ứng dụng. [themeId] 0..9 dành cho 10 giao diện sẽ làm sau. */
data class AppSettings(
    val themeId: Int = 0,
    val autoSeason: Boolean = true,
    /** Năm sinh âm lịch của người dùng (0 = chưa nhập), dùng cho chỉ số hợp tuổi. */
    val birthYear: Int = 0,
    val userName: String = "",
    val mondayFirst: Boolean = true,
    val morningNotify: Boolean = true,
    val notifyHour: Int = 7,
    val remindSocVong: Boolean = true,
    val remindHolidays: Boolean = true,
    /** Bộ tranh lịch tháng: 0 = đồng quê màu nước, 1 = Đông Hồ. */
    val artSet: Int = 0,
    /** Hồ sơ đầy đủ cho các tiện ích tử vi: giới tính và ngày sinh dương lịch (0 = chưa nhập). */
    val male: Boolean = true,
    val birthD: Int = 0,
    val birthM: Int = 0,
    val birthY: Int = 0,
    val address: String = "",
    /** Giờ sinh 0..23, -1 nếu không rõ (cho lá số Bát tự). */
    val birthHour: Int = -1,
)

class SettingsRepository private constructor(context: AppContext) {
    private val prefs = context.kvStore("settings")
    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<AppSettings> = _settings

    private fun read() = AppSettings(
        themeId = prefs.getInt("themeId", 0),
        autoSeason = prefs.getBoolean("autoSeason", true),
        birthYear = prefs.getInt("birthYear", 0),
        userName = prefs.getString("userName", "") ?: "",
        mondayFirst = prefs.getBoolean("mondayFirst", true),
        morningNotify = prefs.getBoolean("morningNotify", true),
        notifyHour = prefs.getInt("notifyHour", 7),
        remindSocVong = prefs.getBoolean("remindSocVong", true),
        remindHolidays = prefs.getBoolean("remindHolidays", true),
        artSet = prefs.getInt("artSet", 0),
        male = prefs.getBoolean("male", true),
        birthD = prefs.getInt("birthD", 0),
        birthM = prefs.getInt("birthM", 0),
        birthY = prefs.getInt("birthY", 0),
        address = prefs.getString("address", "") ?: "",
        birthHour = prefs.getInt("birthHour", -1),
    )

    fun update(transform: (AppSettings) -> AppSettings) {
        val s = transform(_settings.value)
        prefs.put(
            "themeId" to s.themeId.coerceIn(0, 9),
            "autoSeason" to s.autoSeason,
            "birthYear" to s.birthYear,
            "userName" to s.userName,
            "mondayFirst" to s.mondayFirst,
            "morningNotify" to s.morningNotify,
            "notifyHour" to s.notifyHour.coerceIn(0, 23),
            "remindSocVong" to s.remindSocVong,
            "remindHolidays" to s.remindHolidays,
            "artSet" to s.artSet,
            "male" to s.male,
            "birthD" to s.birthD,
            "birthM" to s.birthM,
            "birthY" to s.birthY,
            "address" to s.address,
            "birthHour" to s.birthHour,
        )
        _settings.value = s
    }

    companion object {
        @kotlin.concurrent.Volatile private var instance: SettingsRepository? = null
        fun get(context: AppContext): SettingsRepository =
            instance ?: locked(this) { instance ?: SettingsRepository(context).also { instance = it } }
    }
}
