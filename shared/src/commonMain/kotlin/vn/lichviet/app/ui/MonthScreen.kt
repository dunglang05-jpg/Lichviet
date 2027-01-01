@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package vn.lichviet.app.ui

import androidx.compose.foundation.layout.*
import vn.lichviet.ui.appContext
import vn.lichviet.ui.*

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.lichviet.core.DayInfo
import vn.lichviet.core.Holidays
import vn.lichviet.core.MonthGrid
import vn.lichviet.core.MoonPhase
import vn.lichviet.data.SettingsRepository

/** Lịch tháng có âm lịch, dấu tròn ngày tốt (xanh) và hình thoi ngày lễ (đỏ). */
@Composable
fun MonthScreen(selectedJd: Int, todayJd: Int, onPick: (Int) -> Unit, modifier: Modifier = Modifier) {
    val sel = remember(selectedJd) { dayOf(selectedJd) }
    var month by rememberSaveable(selectedJd) { mutableIntStateOf(sel.solarMonth) }
    var year by rememberSaveable(selectedJd) { mutableIntStateOf(sel.solarYear) }
    val ctx = appContext()
    val settings by SettingsRepository.get(ctx).settings.collectAsState()
    val grid = remember(month, year, settings.mondayFirst) { MonthGrid(month, year, settings.mondayFirst) }
    val heads = if (settings.mondayFirst) listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN") else listOf("CN", "T2", "T3", "T4", "T5", "T6", "T7")

    fun shift(delta: Int) {
        var m = month + delta
        var y = year
        if (m < 1) { m = 12; y-- }
        if (m > 12) { m = 1; y++ }
        month = m; year = y
    }

    val monthHolidays = remember(month, year) { Holidays.listYear(year).filter { (it[2] as Int) == month } }
    Column(modifier.verticalScroll(rememberScrollState()).padding(vertical = 12.dp)) {
        // Tờ lịch tháng: tranh dân gian + tiêu đề tháng, như lịch treo tường
        ShadowCard(elevation = 8.dp) {
            MonthPainting(month, settings.artSet) {
                // tên tháng đè lên tranh như tờ lịch treo tường
                Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                    Text("Tháng $month", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text("$year · ${grid.lunarRange()}", color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { shift(-1) }) { Text("$MUI_TRAI Trước") }
                Text("Tranh: " + MonthArt.caption(ctx, MonthArt.set(settings.artSet), month), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.weight(1f))
                TextButton(onClick = { shift(1) }) { Text("Sau $MUI_PHAI") }
            }
        }
        ShadowCard(elevation = 6.dp) {
        Row(Modifier.fillMaxWidth()) {
            heads.forEach { Text(it, Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
        }
        for (r in 0 until 6) {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                for (c in 0 until 7) {
                    val i = r * 7 + c
                    val d = grid.cells[i]
                    val inMonth = grid.inMonth[i]
                    val isToday = d.jd == todayJd
                    val isSel = d.jd == selectedJd
                    val bg = when {
                        isToday -> MaterialTheme.colorScheme.primary
                        isSel -> MaterialTheme.colorScheme.primaryContainer
                        else -> Color.Transparent
                    }
                    val fg = when {
                        isToday -> MaterialTheme.colorScheme.onPrimary
                        !inMonth -> MaterialTheme.colorScheme.onSurfaceVariant
                        d.weekday == 0 || d.holidays.any { it.major } -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    val border = when {
                        !inMonth && !isToday && !isSel -> Color.Transparent
                        isToday || isSel -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = .35f)
                    }
                    Column(
                        Modifier.weight(1f).fillMaxHeight().heightIn(min = 72.dp).padding(2.dp).clip(RoundedCornerShape(12.dp)).background(bg)
                            .border(if (isSel && !isToday) 2.dp else 1.dp, border, RoundedCornerShape(12.dp))
                            .clickable { onPick(d.jd) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text("${d.solarDay}", color = fg, fontWeight = if (inMonth) FontWeight.ExtraBold else FontWeight.Normal, fontSize = 21.sp, lineHeight = 24.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(if (d.lunarDay == 1) "${d.lunarDay}/${d.lunarMonth}" else "${d.lunarDay}", color = fg, fontSize = 12.sp, lineHeight = 15.sp)
                            if (inMonth) when {
                                d.holidays.isNotEmpty() -> DauNgayLe(if (isToday) fg else MaterialTheme.colorScheme.error)
                                d.score >= 4 -> Box(Modifier.size(6.dp).clip(CircleShape).background(if (isToday) fg else goodColor()))
                            }
                        }
                        val mp = remember(d.jd) { MoonPhase.of(d.solarDay, d.solarMonth, d.solarYear) }
                        MoonDisc(mp.fraction, Modifier.padding(top = 2.dp).size(10.dp), dark = fg.copy(alpha = 0.22f), ring = fg)
                    }
                }
            }
        }
        ChuThich()
        }
        SectionTitle("Ngày lễ trong tháng $month", modifier = Modifier.padding(start = 20.dp, top = 10.dp, bottom = 2.dp))
        if (monthHolidays.isEmpty()) Text("Không có ngày lễ.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 20.dp))
        monthHolidays.forEach { row ->
            val jd = row[0] as Int
            val item = row[4] as Holidays.Item
            val d = dayOf(jd)
            val left = jd - todayJd
            ShadowCard(Modifier.clickable { onPick(jd) }, elevation = 2.dp) {
                HolidayRow(
                    item.name, "${DayInfo.THU_NGAN[d.weekday]} ${d.solarDay}/${d.solarMonth} · ${d.lunarText()} âm",
                    if (left == 0) "Hôm nay" else if (left > 0) "còn $left ngày" else null, item.major,
                )
            }
        }
    }
}

/** Chú thích ký hiệu trên tờ tháng. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChuThich() {
    val cs = MaterialTheme.colorScheme
    val o = RoundedCornerShape(4.dp)
    @Composable
    fun muc(chu: String, dau: @Composable () -> Unit) = Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        dau()
        Text(chu, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
    }
    FlowRow(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        muc("hôm nay") { Box(Modifier.size(14.dp).clip(o).background(cs.primary)) }
        muc("đang chọn") { Box(Modifier.size(14.dp).clip(o).background(cs.primaryContainer).border(2.dp, cs.primary, o)) }
        muc("ngày lễ") { DauNgayLe(cs.error) }
        muc("ngày tốt") { Box(Modifier.size(7.dp).clip(CircleShape).background(goodColor())) }
    }
    Text("Chạm một ngày để xem chi tiết", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
}
