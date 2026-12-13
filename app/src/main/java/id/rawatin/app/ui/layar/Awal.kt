package id.rawatin.app.ui.layar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import id.rawatin.app.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.rawatin.app.RawatinApp
import id.rawatin.app.ui.Chip
import id.rawatin.app.ui.Isian
import id.rawatin.app.ui.KartuBrutal
import id.rawatin.app.ui.Stiker
import id.rawatin.app.ui.TombolBrutal
import id.rawatin.app.ui.TombolGaris
import id.rawatin.app.ui.theme.LocalGaya
import id.rawatin.app.ui.theme.Warna
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class Slide(val ikon: androidx.compose.ui.graphics.vector.ImageVector, val judul: String, val isi: String, val warna: Color, val stiker: String)

private val slides = listOf(
    Slide(Icons.Rounded.Inventory2, "Semua barangmu,\nsatu tempat.", "Motor, laptop, AC, sampai atap rumah. Catat sekali, beres selamanya.", Warna.Lime, "no ribet"),
    Slide(Icons.Rounded.NotificationsActive, "Diingetin sebelum\nkelewat.", "Ganti oli, pajak motor, garansi mau habis. Rawatin yang ingetin, kamu tinggal gas.", Warna.Oranye, "anti lupa"),
    Slide(Icons.Rounded.Insights, "Tau duit perawatan\nlari ke mana.", "Riwayat servis lengkap + total biaya. Pas mau jual, buktinya ada.", Warna.Biru, "100% gratis"),
)

/** Panduan awal 3 layar (langkah 7: panduan awal). */
@Composable
fun LayarPanduan(onSelesai: () -> Unit) {
    var i by remember { mutableIntStateOf(0) }
    val g = LocalGaya.current
    Column(Modifier.fillMaxSize().background(g.latar).safeDrawingPadding().padding(20.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("rawatin.", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = g.teks, modifier = Modifier.weight(1f))
            Text("Lewati", style = MaterialTheme.typography.labelLarge, color = g.teksLembut, modifier = Modifier.clip(CircleShape).clickable(onClick = onSelesai).padding(8.dp))
        }
        Spacer(Modifier.weight(0.4f))
        AnimatedContent(i, label = "slide") { n ->
            val s = slides[n]
            Column {
                KartuBrutal(modifier = Modifier.fillMaxWidth().height(250.dp)) {
                    Box(Modifier.fillMaxSize()) {
                        Box(Modifier.align(Alignment.Center)) { id.rawatin.app.ui.KotakIkon(s.ikon, s.warna, 128.dp) }
                        Stiker(s.stiker, s.warna, Modifier.align(Alignment.TopEnd))
                    }
                }
                Spacer(Modifier.height(28.dp))
                Text(s.judul, style = MaterialTheme.typography.displaySmall, color = g.teks)
                Spacer(Modifier.height(10.dp))
                Text(s.isi, style = MaterialTheme.typography.bodyLarge, color = g.teksLembut)
            }
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            slides.indices.forEach { n ->
                Box(
                    Modifier.height(10.dp).width(if (n == i) 34.dp else 10.dp).clip(CircleShape)
                        .background(if (n == i) g.aksen(Warna.Lime) else g.garis)
                )
            }
        }
        TombolBrutal(if (i < slides.lastIndex) "Lanjut" else "Gas mulai", warna = if (i == slides.lastIndex) Warna.Lime else Warna.Kuning) {
            if (i < slides.lastIndex) i++ else onSelesai()
        }
    }
}

private val ruanganUsul = listOf("Ruang tamu", "Kamar tidur", "Dapur", "Kamar mandi", "Garasi", "Teras", "Gudang", "Ruang kerja")

/** Buat rumah tangga: satu HP satu rumah tangga. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LayarRumahBaru(app: RawatinApp, onSelesai: () -> Unit) {
    val g = LocalGaya.current
    val scope = rememberCoroutineScope()
    var nama by remember { mutableStateOf("") }
    var pemilik by remember { mutableStateOf("") }
    val dipilih = remember { mutableStateListOf("Ruang tamu", "Kamar tidur", "Dapur", "Garasi") }
    var lain by remember { mutableStateOf("") }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var pesan by remember { mutableStateOf<String?>(null) }
    // Pindah HP: langsung pulihkan dari file cadangan, tanpa bikin rumah baru.
    val pilihCadangan = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) scope.launch {
            pesan = "Mulihin data…"
            runCatching { id.rawatin.app.data.Cadangan.pulihkan(ctx, app.db, uri) }
                .onSuccess { app.repo.segarkanTugas(); onSelesai() }
                .onFailure { pesan = "Gagal memulihkan: ${it.message}" }
        }
    }

    Column(
        Modifier.fillMaxSize().background(g.latar).safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Text("Kenalan dulu yuk", style = MaterialTheme.typography.displaySmall, color = g.teks)
        Text("Ini cuma butuh 20 detik.", style = MaterialTheme.typography.bodyLarge, color = g.teksLembut)
        Spacer(Modifier.height(12.dp))
        Isian("Nama panggilanmu", pemilik, { pemilik = it }, petunjuk = "misal: Raka")
        Isian("Nama rumah", nama, { nama = it }, petunjuk = "misal: Rumah Bekasi")
        Spacer(Modifier.height(14.dp))
        Text("Ada ruangan apa aja?", style = MaterialTheme.typography.titleMedium, color = g.teks)
        Text("Biar gampang nyari barang nanti. Bisa diubah kapan aja.", style = MaterialTheme.typography.bodyMedium, color = g.teksLembut)
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            (ruanganUsul + dipilih.filter { it !in ruanganUsul }).forEach { r ->
                Chip(r, r in dipilih, Warna.Lime) { if (r in dipilih) dipilih.remove(r) else dipilih.add(r) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Isian("Tambah ruangan lain", lain, { lain = it }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            TombolBrutal("+", Modifier.width(64.dp), warna = Warna.Lime, aktif = lain.isNotBlank()) {
                dipilih.add(lain.trim()); lain = ""
            }
        }
        Spacer(Modifier.height(14.dp))
        TombolBrutal("Bikin rumahku", aktif = pemilik.isNotBlank()) {
            scope.launch {
                app.repo.buatRumahTangga(nama, pemilik, dipilih.toList())
                onSelesai()
            }
        }
        Spacer(Modifier.height(10.dp))
        TombolGaris("Pindah HP? Pulihkan dari cadangan", Modifier.fillMaxWidth(), ikon = Icons.Rounded.Restore) {
            pilihCadangan.launch(arrayOf("application/zip", "application/octet-stream"))
        }
        pesan?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = g.teks, modifier = Modifier.padding(top = 10.dp)) }
    }
}
