package vn.lichviet.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import vn.lichviet.ui.beVietnamFont

/** Be Vietnam Pro – font chữ do người Việt thiết kế, hiển thị dấu tiếng Việt rõ ràng. */
val BeVietnam = beVietnamFont()

private val base = Typography()

/** Cỡ chữ lớn hơn mặc định của Material một bậc: chữ chính 15–17, chữ phụ 13, không chữ nào dưới 12. Vẫn theo cỡ chữ của hệ thống. */
val LichTypography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = BeVietnam), displayMedium = base.displayMedium.copy(fontFamily = BeVietnam),
    displaySmall = base.displaySmall.copy(fontFamily = BeVietnam), headlineLarge = base.headlineLarge.copy(fontFamily = BeVietnam),
    headlineMedium = base.headlineMedium.copy(fontFamily = BeVietnam), headlineSmall = base.headlineSmall.copy(fontFamily = BeVietnam),
    titleLarge = base.titleLarge.copy(fontFamily = BeVietnam, fontWeight = FontWeight.Bold, fontSize = 21.sp), titleMedium = base.titleMedium.copy(fontFamily = BeVietnam, fontSize = 17.sp),
    titleSmall = base.titleSmall.copy(fontFamily = BeVietnam), bodyLarge = base.bodyLarge.copy(fontFamily = BeVietnam, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = base.bodyMedium.copy(fontFamily = BeVietnam, fontSize = 15.sp, lineHeight = 22.sp), bodySmall = base.bodySmall.copy(fontFamily = BeVietnam, fontSize = 13.sp, lineHeight = 19.sp),
    labelLarge = base.labelLarge.copy(fontFamily = BeVietnam), labelMedium = base.labelMedium.copy(fontFamily = BeVietnam, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.2.sp),
    labelSmall = base.labelSmall.copy(fontFamily = BeVietnam, fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.2.sp),
)

/** Giao diện đang dùng, để màn hình lấy màu tốt/xấu, tên nhóm... */
val LocalLich = staticCompositionLocalOf<ThemeSpec?> { null }

@Composable
fun LichTheme(spec: ThemeSpec, content: @Composable () -> Unit) {
    val container = spec.accent.copy(alpha = 0.18f).compositeOver(spec.card)
    val container2 = spec.accent2.copy(alpha = 0.18f).compositeOver(spec.card)
    val scheme = if (spec.dark) {
        darkColorScheme(
            primary = spec.accent, onPrimary = spec.onAccent,
            primaryContainer = container, onPrimaryContainer = spec.ink,
            secondary = spec.accent2, onSecondary = spec.onAccent2,
            secondaryContainer = container2, onSecondaryContainer = spec.ink,
            tertiary = spec.good,
            background = spec.bg, onBackground = spec.ink,
            surface = spec.bg, onSurface = spec.ink,
            surfaceVariant = spec.card, onSurfaceVariant = spec.dim,
            surfaceContainerLowest = spec.card, surfaceContainerLow = spec.card, surfaceContainer = spec.card,
            surfaceContainerHigh = spec.card, surfaceContainerHighest = spec.card,
            outline = spec.dim, outlineVariant = spec.dim.copy(alpha = 0.4f),
            error = spec.bad,
        )
    } else {
        lightColorScheme(
            primary = spec.accent, onPrimary = spec.onAccent,
            primaryContainer = container, onPrimaryContainer = spec.ink,
            secondary = spec.accent2, onSecondary = spec.onAccent2,
            secondaryContainer = container2, onSecondaryContainer = spec.ink,
            tertiary = spec.good,
            background = spec.bg, onBackground = spec.ink,
            surface = spec.bg, onSurface = spec.ink,
            surfaceVariant = spec.card, onSurfaceVariant = spec.dim,
            surfaceContainerLowest = spec.card, surfaceContainerLow = spec.card, surfaceContainer = spec.card,
            surfaceContainerHigh = spec.card, surfaceContainerHighest = spec.card,
            outline = spec.dim, outlineVariant = spec.dim.copy(alpha = 0.4f),
            error = spec.bad,
        )
    }
    CompositionLocalProvider(LocalLich provides spec) {
        MaterialTheme(colorScheme = scheme, typography = LichTypography) {
            androidx.compose.material3.ProvideTextStyle(LichTypography.bodyMedium, content)
        }
    }
}
