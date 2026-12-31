package vn.lichviet.data

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar
import java.util.TimeZone
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

actual typealias AppContext = Context

internal actual fun AppContext.app(): AppContext = applicationContext

private class PrefsStore(private val p: SharedPreferences) : KvStore {
    override fun getString(key: String, def: String?) = p.getString(key, def)
    override fun getInt(key: String, def: Int) = p.getInt(key, def)
    override fun getLong(key: String, def: Long) = p.getLong(key, def)
    override fun getBoolean(key: String, def: Boolean) = p.getBoolean(key, def)
    override fun put(vararg values: Pair<String, Any?>) {
        val e = p.edit()
        for ((k, v) in values) when (v) {
            null -> e.remove(k)
            is String -> e.putString(k, v)
            is Int -> e.putInt(k, v)
            is Long -> e.putLong(k, v)
            is Boolean -> e.putBoolean(k, v)
            else -> error("Kiểu không hỗ trợ: $k")
        }
        e.apply()
    }
}

actual fun AppContext.kvStore(name: String): KvStore =
    PrefsStore(applicationContext.getSharedPreferences(name, Context.MODE_PRIVATE))

actual fun nowMillis(): Long = System.currentTimeMillis()

actual fun fixed(v: Double, digits: Int): String = "%.${digits}f".format(v)

internal actual fun <T> locked(lock: Any, block: () -> T): T = synchronized(lock, block)

internal actual val ioDispatcher: CoroutineDispatcher = Dispatchers.IO

/** Lịch theo giờ Việt Nam, cho phần nhắc việc của Android. */
fun Today.calendar(): Calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))
