package vn.lichviet.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import platform.Foundation.NSDate
import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.NSNumberFormatterRoundHalfUp
import platform.Foundation.NSRecursiveLock
import platform.Foundation.NSUserDefaults
import platform.Foundation.currentLocale
import platform.Foundation.timeIntervalSince1970

actual abstract class AppContext

/** iOS không cần ngữ cảnh; chỉ có một đối tượng dùng chung. */
object IosContext : AppContext()

internal actual fun AppContext.app(): AppContext = this

/** Kho hiện dùng. Widget chạy ở tiến trình riêng nên đổi sang kho của nhóm ứng dụng (nếu chứng chỉ cho phép). */
internal var iosDefaults: NSUserDefaults = NSUserDefaults.standardUserDefaults

internal class DefaultsStore(private val name: String, private val d: NSUserDefaults = iosDefaults) : KvStore {
    private fun num(key: String) = d.objectForKey("$name.$key") as? NSNumber
    override fun getString(key: String, def: String?) = d.stringForKey("$name.$key") ?: def
    override fun getInt(key: String, def: Int) = num(key)?.intValue ?: def
    override fun getLong(key: String, def: Long) = num(key)?.longLongValue ?: def
    override fun getBoolean(key: String, def: Boolean) = num(key)?.boolValue ?: def
    override fun put(vararg values: Pair<String, Any?>) {
        for ((k, v) in values) {
            val key = "$name.$k"
            when (v) {
                null -> d.removeObjectForKey(key)
                is String -> d.setObject(v, key)
                is Int -> d.setObject(NSNumber(int = v), key)
                is Long -> d.setObject(NSNumber(longLong = v), key)
                is Boolean -> d.setBool(v, key)
                else -> error("Kiểu không hỗ trợ: $k")
            }
        }
    }
}

actual fun AppContext.kvStore(name: String): KvStore = DefaultsStore(name)

actual fun nowMillis(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()

actual fun fixed(v: Double, digits: Int): String {
    val f = NSNumberFormatter()
    f.locale = NSLocale.currentLocale
    f.numberStyle = NSNumberFormatterDecimalStyle
    f.usesGroupingSeparator = false
    f.minimumFractionDigits = digits.toULong()
    f.maximumFractionDigits = digits.toULong()
    f.roundingMode = NSNumberFormatterRoundHalfUp
    return f.stringFromNumber(NSNumber(double = v)) ?: v.toString()
}

private val globalLock = NSRecursiveLock()
internal actual fun <T> locked(lock: Any, block: () -> T): T {
    globalLock.lock()
    try { return block() } finally { globalLock.unlock() }
}

internal actual val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
