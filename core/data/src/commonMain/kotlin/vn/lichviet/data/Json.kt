package vn.lichviet.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

// Đọc/ghi JSON theo cách của org.json (bản Android cũ dùng) để dữ liệu người dùng đã lưu vẫn đọc được.

fun jsonObject(raw: String): JsonObject = Json.parseToJsonElement(raw) as JsonObject
fun jsonArray(raw: String): JsonArray = Json.parseToJsonElement(raw) as JsonArray

internal fun jsonOf(vararg v: Pair<String, Any>): JsonObject = JsonObject(v.associate { (k, x) ->
    k to when (x) {
        is Number -> JsonPrimitive(x)
        is Boolean -> JsonPrimitive(x)
        else -> JsonPrimitive(x.toString())
    }
})

internal fun JsonElement?.prim(): JsonPrimitive? = (this as? JsonPrimitive)?.takeIf { it !is JsonNull }
internal fun JsonElement?.long(): Long? = prim()?.content?.let { it.toLongOrNull() ?: it.toDoubleOrNull()?.toLong() }
internal fun JsonElement?.int(): Int? = prim()?.content?.let { it.toIntOrNull() ?: it.toDoubleOrNull()?.toInt() }
internal fun JsonElement?.double(): Double? = prim()?.content?.toDoubleOrNull()

/** Các hàm need* ném lỗi khi thiếu khóa, giống getXxx của org.json. */
private fun missing(k: Any): Nothing = throw IllegalArgumentException("JSON thiếu hoặc sai \"$k\"")
internal fun JsonObject.needLong(k: String) = this[k].long() ?: missing(k)
internal fun JsonObject.needInt(k: String) = this[k].int() ?: missing(k)
internal fun JsonObject.needDouble(k: String) = this[k].double() ?: missing(k)
fun JsonObject.needString(k: String): String = this[k].prim()?.content ?: missing(k)
internal fun JsonObject.needObject(k: String) = this[k] as? JsonObject ?: missing(k)
internal fun JsonObject.needArray(k: String) = this[k] as? JsonArray ?: missing(k)
internal fun JsonArray.needInt(i: Int) = getOrNull(i).int() ?: missing(i)
internal fun JsonArray.needDouble(i: Int) = getOrNull(i).double() ?: missing(i)
internal fun JsonArray.needString(i: Int) = getOrNull(i).prim()?.content ?: missing(i)

internal fun JsonObject.optString(k: String, def: String = "") = this[k].prim()?.content ?: def
internal fun JsonObject.optInt(k: String, def: Int = 0) = this[k].int() ?: def
internal fun JsonObject.optLong(k: String, def: Long = 0) = this[k].long() ?: def
internal fun JsonObject.optDouble(k: String, def: Double) = this[k].double() ?: def
internal fun JsonObject.optBoolean(k: String, def: Boolean = false) = when (this[k].prim()?.content?.lowercase()) {
    "true" -> true
    "false" -> false
    else -> def
}
internal fun JsonObject.optArray(k: String) = this[k] as? JsonArray
