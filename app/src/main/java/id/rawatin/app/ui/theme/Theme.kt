package id.rawatin.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/**
 * Gaya "gelap neon": latar hampir hitam, kartu abu gelap tanpa garis,
 * satu aksen hijau neon, ikon garis berwarna di kotak transparan.
 */
object Warna {
    val Lime = Color(0xFFC6FF3D)
    // Satu aksen utama (Lime) + warna status. Tanpa pink/ungu.
    val Biru = Color(0xFF7DD3FC)      // info
    val Samudra = Color(0xFF60A5FA)   // kategori
    val Kuning = Color(0xFFFFD60A)    // segera
    val Oranye = Color(0xFFFF9F43)    // peringatan
    val Merah = Color(0xFFFF5A4E)     // telat / bahaya
    val Mint = Color(0xFF5EEAD4)      // aman
    val Pasir = Color(0xFFD9B98C)     // kategori
    val Tinta = Color(0xFF0F0F14)
    val Malam = Color(0xFF0F0F14)
    val MalamKartu = Color(0xFF1C1C25)
    val MalamKartu2 = Color(0xFF262633)

    val kartu = listOf(Lime, Biru, Kuning, Mint, Oranye, Samudra, Pasir)
}

data class Gaya(
    val latar: Color,
    val kartu: Color,
    val kartu2: Color,
    val garis: Color,
    val teks: Color,
    val teksLembut: Color,
    val gelap: Boolean,
) {
    /** Warna aksen untuk ikon/teks: neon di mode gelap, digelapkan di mode terang supaya terbaca. */
    fun aksen(c: Color): Color = if (gelap) c else lerp(c, Color.Black, 0.45f)
}

private val gayaGelap = Gaya(Warna.Malam, Warna.MalamKartu, Warna.MalamKartu2, Color(0xFF2E2E3B), Color(0xFFF4F2FF), Color(0xFF8C8A99), true)
private val gayaTerang = Gaya(Color(0xFFF3F3F7), Color.White, Color(0xFFECECF2), Color(0xFFDDDCE5), Warna.Tinta, Color(0xFF6B6A78), false)

val LocalGaya = staticCompositionLocalOf { gayaGelap }

private val huruf = FontFamily.SansSerif

private val tipografi = Typography(
    displaySmall = TextStyle(fontFamily = huruf, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 36.sp, letterSpacing = (-0.8).sp),
    headlineMedium = TextStyle(fontFamily = huruf, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, lineHeight = 30.sp, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontFamily = huruf, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 26.sp),
    titleLarge = TextStyle(fontFamily = huruf, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 24.sp, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontFamily = huruf, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = huruf, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = huruf, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = huruf, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontFamily = huruf, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 0.2.sp),
)

@Composable
fun RawatinTheme(mode: String = "gelap", content: @Composable () -> Unit) {
    val gelap = when (mode) {
        "gelap" -> true
        "terang" -> false
        else -> isSystemInDarkTheme()
    }
    val gaya = if (gelap) gayaGelap else gayaTerang

    val skema = if (gelap) darkColorScheme(
        primary = Warna.Lime, onPrimary = Warna.Tinta, secondary = Warna.Biru, onSecondary = Warna.Tinta,
        background = gaya.latar, onBackground = gaya.teks, surface = gaya.kartu, onSurface = gaya.teks,
        surfaceVariant = gaya.kartu2, onSurfaceVariant = gaya.teksLembut, outline = gaya.garis, error = Warna.Merah,
        surfaceContainerHigh = gaya.kartu, surfaceContainerLow = gaya.kartu, surfaceContainer = gaya.kartu,
        surfaceContainerHighest = gaya.kartu2,
    ) else lightColorScheme(
        primary = Warna.Tinta, onPrimary = Warna.Lime, secondary = Warna.Biru, onSecondary = Warna.Tinta,
        background = gaya.latar, onBackground = gaya.teks, surface = gaya.kartu, onSurface = gaya.teks,
        surfaceVariant = gaya.kartu2, onSurfaceVariant = gaya.teksLembut, outline = gaya.garis, error = Color(0xFFD62F4F),
    )
    // Ikon jam & baterai ikut tema aplikasi (bukan tema HP).
    val view = LocalView.current
    if (!view.isInEditMode) SideEffect {
        val w = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(w, view).apply {
            isAppearanceLightStatusBars = !gelap
            isAppearanceLightNavigationBars = !gelap
        }
    }
    CompositionLocalProvider(LocalGaya provides gaya) {
        MaterialTheme(colorScheme = skema, typography = tipografi, content = content)
    }
}
