@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package vn.lichviet.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import vn.lichviet.app.ui.DayScreen
import vn.lichviet.app.ui.EventsScreen
import vn.lichviet.app.ui.MonthScreen
import vn.lichviet.app.ui.MoonScreen
import vn.lichviet.core.LunarCalendar
import vn.lichviet.data.AppHooks
import vn.lichviet.data.SettingsRepository
import vn.lichviet.data.Today
import vn.lichviet.settings.SettingsScreen
import vn.lichviet.tools.ToolsScreen
import vn.lichviet.ui.*
import vn.lichviet.ui.dayOf
import vn.lichviet.ui.theme.LichTheme
import vn.lichviet.ui.theme.Themes
import vn.lichviet.ui.theme.drawHeritage
import vn.lichviet.ui.theme.drawPattern

private enum class Tab(val label: String, val title: String, val icon: ImageVector) {
    DAY("Ngày", "Lịch ngày", Icons.Filled.Home),
    MONTH("Tháng", "Lịch tháng", Icons.Filled.DateRange),
    MOON("Trăng", "Tuần trăng", Icons.Filled.DarkMode),
    EVENTS("Sự kiện", "Sự kiện & ngày lễ", Icons.Filled.Notifications),
    TOOLS("Tiện ích", "Tiện ích", Icons.Filled.Build),
}

/** Gốc giao diện dùng chung Android và iOS. [onBarsChange] (đầu trang tối, nền tối) để đổi màu chữ thanh trạng thái và thanh điều hướng. */
@Composable
fun AppRoot(onBarsChange: (headerDark: Boolean, dark: Boolean) -> Unit) {
    val ctx = appContext()
    var tab by rememberSaveable { mutableIntStateOf(if (AppHooks.openTool != null) Tab.TOOLS.ordinal else 0) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val todayJd = remember { Today.ymd().let { LunarCalendar.jdFromDate(it[0], it[1], it[2]) } }
    var selectedJd by rememberSaveable { mutableIntStateOf(todayJd) }

    // Giao diện: đổi theo cài đặt, theo ngày và (Thời Thần) theo giờ – kiểm tra lại mỗi phút
    val settings by SettingsRepository.get(ctx).settings.collectAsState()
    val hour by produceState(Today.hour()) {
        while (true) {
            delay(60_000)
            value = Today.hour()
        }
    }
    val today = remember(todayJd) { dayOf(todayJd) }
    val spec = remember(settings.themeId, settings.autoSeason, todayJd, hour) {
        Themes.resolve(settings.themeId, settings.autoSeason, today, hour)
    }
    LaunchedEffect(spec.accent, spec.dark) { onBarsChange(spec.accent.luminance() < .4f, spec.dark) }

    LichTheme(spec) {
    vn.lichviet.settings.AutoUpdateCheck()
    Box(
        Modifier.fillMaxSize().background(spec.bg).drawBehind { drawHeritage(spec.ink, if (spec.dark) .07f else .05f) },
    ) {
    if (showSettings) {
        SettingsScreen(onBack = { showSettings = false })
    } else Scaffold(
        containerColor = Color.Transparent,
        contentColor = spec.ink,
        topBar = {
            if (Tab.entries[tab] != Tab.TOOLS) AppHeader(Tab.entries[tab].title, "${spec.name} · ${spec.variant}", onSettings = { showSettings = true })
        },
        bottomBar = {
            Column {
                NavigationBar(containerColor = spec.card) {
                    Tab.entries.forEachIndexed { i, t ->
                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { tab = i },
                            icon = { Icon(t.icon, contentDescription = t.label) },
                            label = { Text(t.label, maxLines = 1, softWrap = false) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = spec.onAccent2, indicatorColor = spec.accent2,
                                selectedTextColor = spec.accent, unselectedIconColor = spec.dim, unselectedTextColor = spec.dim,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        val m = Modifier.padding(padding)
        when (Tab.entries[tab]) {
            Tab.DAY -> DayScreen(selectedJd, todayJd, onChange = { selectedJd = it }, modifier = m)
            Tab.MONTH -> MonthScreen(selectedJd, todayJd, onPick = { selectedJd = it; tab = 0 }, modifier = m)
            Tab.MOON -> MoonScreen(selectedJd, modifier = m)
            Tab.EVENTS -> EventsScreen(todayJd, onOpenDay = { selectedJd = it; tab = 0 }, modifier = m)
            Tab.TOOLS -> ToolsScreen(todayJd, onOpenDay = { selectedJd = it; tab = 0 }, onSettings = { showSettings = true },
                modifier = Modifier.padding(bottom = padding.calculateBottomPadding()))
        }
    }
    }
    }
}
