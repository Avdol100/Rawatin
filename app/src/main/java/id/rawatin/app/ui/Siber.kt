package id.rawatin.app.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Aksen cyberpunk / futuristik, dipakai bersama oleh semua layar.
 * Semua digambar langsung (tanpa file gambar) dan bentuknya dihitung sekali per ukuran
 * (drawWithCache), jadi tidak menambah ukuran APK dan tidak dihitung ulang tiap frame.
 */

/** Jalur panel: sudut kanan-atas & kiri-bawah terpotong miring, dua sudut lain membulat. */
private fun Path.panel(w: Float, h: Float, potong: Float, bulat: Float) {
    val p = potong.coerceAtMost(minOf(w, h) / 2f)
    val r = bulat.coerceAtMost(minOf(w, h) / 2f)
    moveTo(r, 0f)
    lineTo(w - p, 0f); lineTo(w, p)
    lineTo(w, h - r)
    arcTo(Rect(w - 2 * r, h - 2 * r, w, h), 0f, 90f, false)
    lineTo(p, h); lineTo(0f, h - p)
    lineTo(0f, r)
    arcTo(Rect(0f, 0f, 2 * r, 2 * r), 180f, 90f, false)
    close()
}

/** Bentuk panel futuristik. Satu fungsi untuk kartu, tombol, dan navigasi. */
class BentukSiber(val potong: Dp, val bulat: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(Path().apply { with(density) { panel(size.width, size.height, potong.toPx(), bulat.toPx()) } })
}

/** Garis tepi tipis mengikuti bentuk panel + aksen neon di dua sudut terpotong. */
fun Modifier.tepiSiber(garis: Color, neon: Color, potong: Dp, bulat: Dp) = drawWithCache {
    val p = potong.toPx().coerceAtMost(size.minDimension / 2f)
    val luar = Path().apply { panel(size.width, size.height, potong.toPx(), bulat.toPx()) }
    val t = 1.dp.toPx()
    val tn = 2.dp.toPx()
    val ekor = p * 1.2f
    onDrawWithContent {
        drawContent()
        drawPath(luar, garis, style = Stroke(t))
        // kanan atas: garis neon sepanjang potongan + ekor pendek
        drawLine(neon, Offset(size.width - p - ekor, tn / 2), Offset(size.width - p, tn / 2), tn, StrokeCap.Square)
        drawLine(neon, Offset(size.width - p, tn / 2), Offset(size.width - tn / 2, p), tn, StrokeCap.Square)
        // kiri bawah: potongan saja
        drawLine(neon.copy(alpha = neon.alpha * 0.6f), Offset(tn / 2, size.height - p), Offset(p, size.height - tn / 2), tn, StrokeCap.Square)
    }
}

/** Kisi halus (grid) + pendar neon dari atas, untuk latar layar atau kartu sorotan. */
fun Modifier.kisiSiber(garis: Color, jarak: Dp = 28.dp, pendar: Color = Color.Transparent) = drawWithCache {
    val l = jarak.toPx()
    val t = 1.dp.toPx()
    val w = size.width; val h = size.height
    val kuas = if (pendar.alpha > 0f) Brush.radialGradient(listOf(pendar, Color.Transparent), Offset(w * 0.85f, 0f), w * 0.9f) else null
    onDrawBehind {
        var x = l
        while (x < w) { drawLine(garis, Offset(x, 0f), Offset(x, h), t); x += l }
        var y = l
        while (y < h) { drawLine(garis, Offset(0f, y), Offset(w, y), t); y += l }
        if (kuas != null) drawRect(kuas, size = Size(w, h))
    }
}

/** Garis miring "hazard" di pojok kanan bawah kartu sorotan. */
fun Modifier.garisBahaya(warna: Color, lebar: Dp = 86.dp, tinggi: Dp = 12.dp) = drawWithCache {
    val lw = lebar.toPx(); val th = tinggi.toPx()
    val langkah = th * 1.1f
    val x0 = size.width - lw - 14.dp.toPx()
    val y0 = size.height - th - 12.dp.toPx()
    val potongan = buildList {
        var x = 0f
        while (x + langkah * 0.55f + th * 0.6f <= lw) {
            add(Path().apply {
                moveTo(x0 + x + th * 0.6f, y0); lineTo(x0 + x + th * 0.6f + langkah * 0.55f, y0)
                lineTo(x0 + x + langkah * 0.55f, y0 + th); lineTo(x0 + x, y0 + th); close()
            })
            x += langkah
        }
    }
    onDrawBehind { potongan.forEachIndexed { i, p -> drawPath(p, warna.copy(alpha = warna.alpha * (0.35f + 0.65f * i / potongan.size.coerceAtLeast(1)))) } }
}

/** Cincin HUD: busur putus-putus + tanda derajat, untuk sorotan ikon. */
fun Modifier.cincinHud(warna: Color, warna2: Color) = drawWithCache {
    val r = size.minDimension / 2f
    val t = 2.dp.toPx()
    val dalam = Size(r * 1.5f, r * 1.5f); val od = Offset(center0().x - r * 0.75f, center0().y - r * 0.75f)
    val luar = Size(r * 1.9f, r * 1.9f); val ol = Offset(center0().x - r * 0.95f, center0().y - r * 0.95f)
    onDrawBehind {
        drawArc(warna, -70f, 110f, false, od, dalam, style = Stroke(t, cap = StrokeCap.Butt))
        drawArc(warna, 110f, 110f, false, od, dalam, style = Stroke(t, cap = StrokeCap.Butt))
        drawArc(warna2, 200f, 50f, false, ol, luar, style = Stroke(t * 0.7f))
        drawArc(warna2, 20f, 50f, false, ol, luar, style = Stroke(t * 0.7f))
        for (i in 0 until 12) {
            val a = Math.toRadians(i * 30.0)
            val c = center0()
            val a1 = Offset(c.x + (r * 0.83f) * kotlin.math.cos(a).toFloat(), c.y + (r * 0.83f) * kotlin.math.sin(a).toFloat())
            val a2 = Offset(c.x + (r * 0.88f) * kotlin.math.cos(a).toFloat(), c.y + (r * 0.88f) * kotlin.math.sin(a).toFloat())
            drawLine(warna.copy(alpha = warna.alpha * 0.6f), a1, a2, t * 0.6f)
        }
    }
}

private fun androidx.compose.ui.draw.CacheDrawScope.center0() = Offset(size.width / 2f, size.height / 2f)
private fun androidx.compose.ui.graphics.drawscope.DrawScope.center0() = Offset(size.width / 2f, size.height / 2f)

/** Garis penanda judul: batang neon + garis tipis memanjang + tiga kotak kecil di ujung. */
fun Modifier.garisJudul(neon: Color, garis: Color) = drawWithCache {
    val t = 1.dp.toPx(); val k = 3.dp.toPx(); val sela = 3.dp.toPx()
    onDrawBehind {
        val y = size.height / 2f
        val ujung = size.width - 3 * k - 2 * sela
        drawLine(garis, Offset(0f, y), Offset(ujung - sela * 2, y), t)
        for (i in 0 until 3) drawRect(neon.copy(alpha = neon.alpha * (1f - i * 0.3f)), Offset(ujung + i * (k + sela), y - k / 2), Size(k, k))
    }
}
