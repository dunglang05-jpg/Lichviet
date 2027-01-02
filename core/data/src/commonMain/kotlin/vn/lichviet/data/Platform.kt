package vn.lichviet.data

import kotlinx.coroutines.CoroutineDispatcher

/** "Ngữ cảnh" của hệ điều hành: trên Android chính là Context, trên iOS chỉ là một đối tượng giữ chỗ. */
expect abstract class AppContext

/** Ngữ cảnh sống suốt đời ứng dụng (tránh giữ nhầm Activity). */
internal expect fun AppContext.app(): AppContext

/** Kho lưu khóa – giá trị. Android: SharedPreferences (giữ nguyên tên và khóa cũ); iOS: NSUserDefaults. */
interface KvStore {
    fun getString(key: String, def: String?): String?
    fun getInt(key: String, def: Int): Int
    fun getLong(key: String, def: Long): Long
    fun getBoolean(key: String, def: Boolean): Boolean
    /** Ghi nhiều khóa một lần. Giá trị null nghĩa là xóa khóa. */
    fun put(vararg values: Pair<String, Any?>)
}

expect fun AppContext.kvStore(name: String): KvStore

expect fun nowMillis(): Long

/** Số thập phân với [digits] chữ số sau dấu phẩy, theo ngôn ngữ của máy. */
expect fun fixed(v: Double, digits: Int): String
fun fixed(v: Float, digits: Int): String = fixed(v.toDouble(), digits)

/** Số nguyên hai chữ số: 7 -> "07". */
fun pad2(n: Int): String = n.toString().padStart(2, '0')

internal expect fun <T> locked(lock: Any, block: () -> T): T

internal expect val ioDispatcher: CoroutineDispatcher

/** Việc riêng của từng hệ điều hành mà màn hình dùng chung cần gọi. Ứng dụng gán lúc khởi động; null = máy chưa hỗ trợ. */
object AppHooks {
    var refreshWidgets: ((AppContext) -> Unit)? = null
    var scheduleReminder: ((AppContext, Int) -> Unit)? = null
    /** Tên tiện ích (Tool.name) cần mở ngay khi vào ứng dụng; dùng cho kiểm thử tự động. */
    var openTool: String? = null

    /** Mở sẵn lá số toàn màn hình; chỉ dùng khi chụp ảnh kiểm tra. */
    var fullChart: Boolean = false
}
