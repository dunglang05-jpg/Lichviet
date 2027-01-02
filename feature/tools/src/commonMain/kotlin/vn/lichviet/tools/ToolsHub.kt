@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package vn.lichviet.tools

import androidx.compose.runtime.remember
import vn.lichviet.data.*
import vn.lichviet.ui.BackHandler
import vn.lichviet.ui.*

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import vn.lichviet.ui.ShadowCard
import vn.lichviet.ui.SectionTitle

private val NHOM = listOf("Tử vi và vận mệnh", "Hợp tuổi, tên và quẻ", "Phong thủy", "Lịch, gia đình và đời sống")

/** Danh sách tiện ích. [group] là vị trí trong [NHOM]. */
enum class Tool(val title: String, val icon: ImageVector, val color: Long, val group: Int) {
    VAN_HAN("Vận Hạn Năm", Icons.Filled.Insights, 0xFFE53935, 0),
    TINH_DUYEN("Tình Duyên", Icons.Filled.Favorite, 0xFFEC407A, 1),
    LA_SO_TU_VI("Lá Số Tử Vi", Icons.Filled.GridOn, 0xFF7B1FA2, 0),
    BAT_TU("Lá Số Bát Tự", Icons.Filled.GridView, 0xFF8D6E63, 0),
    TONG_QUAN_VAN_MENH("Tổng Quan Vận Mệnh", Icons.Filled.AutoAwesome, 0xFFD81B60, 0),
    NOI_BAT("Nổi Bật Hôm Nay", Icons.Filled.Today, 0xFFFB8C00, 3),
    HOP_NHAU("Xem Tuổi Hợp Nhau", Icons.Filled.People, 0xFFFFA000, 1),
    PHONG_THUY("Tư Vấn Phong Thủy", Icons.Filled.Home, 0xFFC0A000, 2),
    GIEO_QUE("Gieo Quẻ Hỏi Việc", Icons.Filled.Casino, 0xFFAD1457, 1),
    CHON_TEN("Chọn Tên Hay", Icons.Filled.Badge, 0xFF1E88E5, 1),
    THANH_VIEN("Thành Viên Gia Đình", Icons.Filled.FamilyRestroom, 0xFFC62828, 3),
    DOI_NGAY("Đổi Ngày", Icons.Filled.SwapHoriz, 0xFF8D3B2F, 3),
    THAN_SO("Thần Số Học", Icons.Filled.Numbers, 0xFF00897B, 1),
    THONG_TIN("Thông Tin Năm", Icons.Filled.AccountBox, 0xFF5C6BC0, 0),
    GIAI_MA_NGAY_SINH("Giải Mã Ngày Sinh", Icons.Filled.Cake, 0xFF7E57C2, 1),
    CAN_XUONG("Cân Xương Tính Số", Icons.Filled.Scale, 0xFF6D4C41, 0),
    THOI_TIET("Thời Tiết", Icons.Filled.WbCloudy, 0xFF0288D1, 3),
    NHAC_GIO("Nhắc Ngày Giỗ", Icons.Filled.NotificationsActive, 0xFF6A5ACD, 3),
    VAN_KHAN("Văn Khấn", Icons.Filled.MenuBook, 0xFFEF6C00, 3),
    SONG_KHOE("Sống Khỏe", Icons.Filled.SelfImprovement, 0xFF7CB342, 3),
    TU_VI_NGAY("Tử Vi Hằng Ngày", Icons.Filled.WbSunny, 0xFF26A69A, 0),
    GIA_PHA("Gia Phả", Icons.Filled.AccountTree, 0xFFB8860B, 3),
    HOANG_DAO_12("12 Cung Hoàng Đạo", Icons.Filled.Stars, 0xFF3949AB, 1),
    TU_VI_TRON_DOI("Tử Vi Trọn Đời", Icons.Filled.AllInclusive, 0xFF039BE5, 0),
    BOI_TINH_DUYEN("Bói Tình Duyên", Icons.Filled.VolunteerActivism, 0xFFF06292, 1),
    LO_BAN("Thước Lỗ Ban", Icons.Filled.Straighten, 0xFF1565C0, 2),
    LA_BAN("La Bàn", Icons.Filled.Explore, 0xFF5E35B1, 2),
    XEM_SAO("Xem Sao Hạn", Icons.Filled.Star, 0xFF2E7D32, 0),
    FAQ("Câu Hỏi Thường Gặp", Icons.Filled.QuestionAnswer, 0xFFF9A825, 3),
}

@Composable
fun ToolIcon(t: Tool, size: Int = 56) {
    val c = Color(t.color)
    Box(
        Modifier.size(size.dp).shadow(4.dp, CircleShape).clip(CircleShape)
            .background(Brush.linearGradient(listOf(c.copy(alpha = 0.75f), c))),
        contentAlignment = Alignment.Center,
    ) { Icon(t.icon, null, tint = Color.White, modifier = Modifier.size((size * 0.5f).dp)) }
}

/** Ba tiện ích mở gần đây nhất, lưu trong máy. */
private const val GAN_DAY = "toolsRecent"

private fun ganDay(kv: KvStore): List<Tool> =
    (kv.getString(GAN_DAY, "") ?: "").split(',').mapNotNull { n -> Tool.entries.firstOrNull { it.name == n } }

fun ghiGanDay(ctx: AppContext, t: Tool) {
    val kv = ctx.kvStore("settings")
    kv.put(GAN_DAY to (listOf(t) + ganDay(kv).filter { it != t }).take(3).joinToString(",") { it.name })
}

@Composable
fun ToolGrid(onOpen: (Tool) -> Unit) {
    val ctx = appContext()
    val recent = remember { ganDay(ctx.kvStore("settings")) }
    if (recent.isNotEmpty()) ToolGroup("Mở gần đây", recent, onOpen)
    NHOM.forEachIndexed { g, title -> ToolGroup(title, Tool.entries.filter { it.group == g }, onOpen) }
}

@Composable
private fun ToolGroup(title: String, items: List<Tool>, onOpen: (Tool) -> Unit) {
    ShadowCard(elevation = 6.dp) {
        SectionTitle(title)
        items.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEach { t ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { onOpen(t) }.padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ToolIcon(t)
                        Spacer(Modifier.height(6.dp))
                        Text(t.title, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center, maxLines = 2,
                            fontWeight = FontWeight.Medium)
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Trang con của một tiện ích, có nút quay lại. */
@Composable
fun ToolPage(tool: Tool, todayJd: Int, onOpenDay: (Int) -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier) {
    BackHandler(onBack = onBack)
    if (tool == Tool.THAN_SO) { Box(modifier) { ThanSoV2(onBack) }; return }
    if (tool == Tool.GIEO_QUE) { Box(modifier) { GieoQueV2(onBack) }; return }
    Column(modifier.verticalScroll(rememberScrollState())) {
      ToolScaffold(tool.title, onBack) {
        when (tool) {
            Tool.VAN_HAN -> VanHanScreen()
            Tool.TINH_DUYEN -> TinhDuyenScreen()
            Tool.LA_SO_TU_VI -> TuViLaSoScreen()
            Tool.BAT_TU -> BatTuScreen()
            Tool.TONG_QUAN_VAN_MENH -> TongQuanVanMenhScreen()
            Tool.NOI_BAT -> NoiBatScreen(todayJd, onOpenDay)
            Tool.HOP_NHAU -> HopNhauV2(love = false)
            Tool.BOI_TINH_DUYEN -> HopNhauV2(love = true)
            Tool.PHONG_THUY -> PhongThuyScreen()
            Tool.GIEO_QUE -> GieoQueScreen()
            Tool.CHON_TEN -> ChonTenScreen()
            Tool.THANH_VIEN -> FamilyScreen()
            Tool.DOI_NGAY -> DoiNgayScreen(todayJd, onOpenDay)
            Tool.THAN_SO -> ThanSoScreen()
            Tool.THONG_TIN -> ThongTinNamV2()
            Tool.GIAI_MA_NGAY_SINH -> GiaiMaNgaySinhScreen()
            Tool.CAN_XUONG -> CanXuongScreen()
            Tool.THOI_TIET -> WeatherScreen()
            Tool.NHAC_GIO -> NhacGioScreen()
            Tool.VAN_KHAN -> VanKhanScreen(todayJd)
            Tool.SONG_KHOE -> SongKhoeScreen(todayJd)
            Tool.TU_VI_NGAY -> TuViNgayScreen(todayJd)
            Tool.GIA_PHA -> GiaPhaScreen()
            Tool.HOANG_DAO_12 -> HoangDao12Screen(todayJd)
            Tool.TU_VI_TRON_DOI -> TuViTronDoiScreen()
            Tool.LO_BAN -> LoBanV2()
            Tool.LA_BAN -> LaBanV2()
            Tool.XEM_SAO -> XemSaoScreen()
            Tool.FAQ -> FaqScreen()
        }
      }
    }
}
