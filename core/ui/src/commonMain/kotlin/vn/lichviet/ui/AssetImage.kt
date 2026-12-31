package vn.lichviet.ui

import vn.lichviet.data.pad2
import vn.lichviet.data.AppContext
import vn.lichviet.ui.appContext
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Ảnh trong assets (con giáp, ảnh sự kiện), có cache nhỏ. */
object AssetImages {
    private const val MAX = 24
    private val cache = LinkedHashMap<String, ImageBitmap>()
    private val missing = HashSet<String>()
    fun get(ctx: AppContext, path: String): ImageBitmap? {
        cache.remove(path)?.let { cache[path] = it; return it } // đưa ảnh vừa dùng về cuối hàng
        if (path in missing) return null
        val b = loadImage(ctx, path)
        if (b == null) missing.add(path) else {
            cache[path] = b
            if (cache.size > MAX) cache.remove(cache.keys.first())
        }
        return b
    }
}

val GIAP_TEN = listOf("Chuột", "Trâu", "Hổ", "Mèo", "Rồng", "Rắn", "Ngựa", "Dê", "Khỉ", "Gà", "Chó", "Lợn")

/** Ảnh con giáp theo chi (0 = Tý ... 11 = Hợi). */
@Composable
fun GiapImage(chi: Int, size: Dp, modifier: Modifier = Modifier) {
    val ctx = appContext()
    val c = chi.mod(12)
    val bmp = remember(c) { AssetImages.get(ctx, "giap/${pad2(c)}.jpg") } ?: return
    Image(bmp, "Con ${GIAP_TEN[c]}", contentScale = ContentScale.Crop,
        modifier = modifier.size(size).clip(RoundedCornerShape(size * 0.18f)))
}

/** Ảnh minh họa của ngày lễ (nếu có), theo nhóm của HolidayArt. */
@Composable
fun holidayPhoto(name: String): ImageBitmap? {
    val ctx = appContext()
    val key = HolidayArt.of(name).name.lowercase()
    return remember(key) { AssetImages.get(ctx, "sukien/$key.jpg") }
}
