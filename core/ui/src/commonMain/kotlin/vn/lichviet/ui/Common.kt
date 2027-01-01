package vn.lichviet.ui

import vn.lichviet.data.fixed
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vn.lichviet.ui.theme.LocalLich
import vn.lichviet.ui.theme.Motif
import vn.lichviet.ui.theme.MotifBand
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.FilterChip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import vn.lichviet.core.DayInfo
import vn.lichviet.core.LunarCalendar

/** Tiện ích dùng chung cho các màn hình. */
fun dayOf(jd: Int): DayInfo = LunarCalendar.jdToDate(jd).let { DayInfo.of(it[0], it[1], it[2]) }

fun solarText(d: DayInfo) = "${DayInfo.THU[d.weekday]}, ${d.solarDay}/${d.solarMonth}/${d.solarYear}"

val CardShape = RoundedCornerShape(16.dp)

/** Khung thẻ nổi: viền chỉ mảnh màu đối ứng, hoạ tiết của giao diện mờ ở góc phải. */
@Composable
fun ShadowCard(
    modifier: Modifier = Modifier,
    elevation: Dp = 4.dp,
    container: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spec = LocalLich.current
    ElevatedCard(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .22f), CardShape),
        shape = CardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = container),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = minOf(elevation, 2.dp)),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

/** Khung có tiêu đề kèm hoạ tiết của giao diện. */
@Composable
fun Section(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    ShadowCard(modifier) {
        SectionTitle(title)
        content()
    }
}

@Composable
fun SectionTitle(title: String, color: Color = MaterialTheme.colorScheme.primary, modifier: Modifier = Modifier) {
    val spec = LocalLich.current
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.padding(bottom = 2.dp)) {
        Box(Modifier.width(4.dp).height(18.dp).clip(RoundedCornerShape(2.dp)).background(spec?.accent ?: color))
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

/**
 * Đầu trang: nền màu nhấn chính chuyển sang màu đối ứng, tên giao diện, nút hành động (cài đặt / quay lại),
 * mép dưới là dải hoa văn của giao diện.
 */
@Composable
fun AppHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null,
) {
    val spec = LocalLich.current ?: return
    val fg = spec.onAccent
    Column(
        Modifier.fillMaxWidth().background(spec.accent),
    ) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(start = 4.dp, end = 4.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Quay lại", tint = fg) }
            else Spacer(Modifier.width(12.dp))
            Text(title, color = fg, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(vertical = 12.dp))
            if (onSettings != null) IconButton(onClick = onSettings) { Icon(Icons.Filled.Settings, "Cài đặt", tint = fg) }
            else Spacer(Modifier.width(12.dp))
        }
    }
}

private fun Color.compositeOverSafe(c: Color): Color = androidx.compose.ui.graphics.lerp(this, c, .35f)

@Composable
fun KeyValue(key: String, value: String) {
    // Giá trị dài thì đặt nhãn lên trên, chữ canh trái cho dễ đọc
    if (key.length + value.length > 40 || '\n' in value) {
        Column(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
            Text(key, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
        return
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        Text(key, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End, modifier = Modifier.weight(1f),
        )
    }
}

/** Nút chọn dùng chung: mục đang chọn có dấu ✓, không chỉ khác màu. */
@Composable
fun ChonChip(selected: Boolean, onClick: () -> Unit, label: @Composable () -> Unit) {
    FilterChip(
        selected, onClick, label,
        leadingIcon = if (selected) ({ Icon(Icons.Filled.Check, null, Modifier.size(18.dp)) }) else null,
    )
}

/** Nút ‹ › sang trước, sang sau: vùng bấm 48dp và có tên cho trình đọc màn hình. */
@Composable
fun NutMuiTen(sau: Boolean, moTa: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
        Icon(if (sau) Icons.AutoMirrored.Filled.KeyboardArrowRight else Icons.AutoMirrored.Filled.KeyboardArrowLeft, moTa,
            Modifier.size(30.dp), tint = MaterialTheme.colorScheme.primary)
    }
}

/** Dấu ngày lễ: hình thoi, để khác dấu tròn của ngày tốt cả về hình lẫn màu. */
@Composable
fun DauNgayLe(color: Color, size: Dp = 7.dp) =
    Box(Modifier.size(size).graphicsLayer { rotationZ = 45f }.background(color))

/** Nhãn nhỏ bo tròn; chữ dài thì xuống dòng, không cắt. */
@Composable
fun Pill(text: String, bg: Color, fg: Color, bold: Boolean = false) {
    Text(
        text, color = fg,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

/** Tên giao diện nay hiển thị ở đầu trang (AppHeader); giữ hàm để các màn cũ không phải sửa. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun ThemeBadge(modifier: Modifier = Modifier) = Unit

/** Màu "tốt" của giao diện. */
@Composable
fun goodColor(): Color = LocalLich.current?.good ?: Color(0xFF2E7D4F)

@Composable
fun HolidayRow(name: String, sub: String, trailing: String? = null, major: Boolean = false, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        val photo = holidayPhoto(name)
        if (photo != null) androidx.compose.foundation.Image(photo, null, contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.size(width = 84.dp, height = 60.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)))
        else HolidayIcon(name, 44.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(name, fontWeight = if (major) FontWeight.Bold else FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            Pill(trailing, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, bold = true)
        }
    }
}

@Suppress("unused") private val keepSize = Modifier.size(0.dp)

/** Tình trạng trăng gọn của một ngày: hình trăng nhỏ + tên pha + độ sáng. */
@Composable
fun MoonStatus(d: DayInfo, modifier: Modifier = Modifier) {
    val mp = androidx.compose.runtime.remember(d.jd) { vn.lichviet.core.MoonPhase.of(d.solarDay, d.solarMonth, d.solarYear) }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        MoonDisc(mp.fraction, Modifier.size(22.dp), dark = MaterialTheme.colorScheme.outlineVariant, ring = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Text(
            "${mp.phaseName} · sáng ${mp.illumination}% · tuổi trăng ${fixed(mp.age, 1)} ngày",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
