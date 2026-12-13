package id.rawatin.app.ui

import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.fillMaxSize
import id.rawatin.app.domain.bacaExtra
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import id.rawatin.app.RawatinApp
import id.rawatin.app.data.Asset
import id.rawatin.app.data.DamageReport
import id.rawatin.app.data.Document
import id.rawatin.app.data.MaintenanceLog
import id.rawatin.app.data.Schedule
import id.rawatin.app.data.StatusAset
import id.rawatin.app.data.StatusRusak
import id.rawatin.app.data.Task
import id.rawatin.app.domain.Fmt
import id.rawatin.app.domain.JenisDokumen
import id.rawatin.app.domain.Kategoris
import id.rawatin.app.ui.theme.LocalGaya
import id.rawatin.app.ui.theme.Warna
import kotlinx.coroutines.launch
import java.io.File

/** Wadah lembar bawah dengan gaya Rawatin. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Lembar(judul: String, onTutup: () -> Unit, content: @Composable () -> Unit) {
    val g = LocalGaya.current
    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = g.latar,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().imePadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp).padding(bottom = 24.dp)
        ) {
            Text(judul, style = MaterialTheme.typography.headlineSmall, color = g.teks)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

/** Galat kecil di bawah form. */
@Composable
fun PesanGalat(pesan: String?) {
    if (pesan != null) Text("$pesan", color = Warna.Merah, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 6.dp))
}

@Composable
fun PilihFoto(path: String?, onPath: (String?) -> Unit, label: String = "Foto") {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val g = LocalGaya.current
    var fileKamera by remember { mutableStateOf<File?>(null) }
    val galeri = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) scope.launch { Foto.simpan(ctx, uri)?.let(onPath) }
    }
    val kamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val f = fileKamera
        if (ok && f != null) scope.launch {
            Foto.simpan(ctx, Uri.fromFile(f))?.let(onPath); f.delete()
        }
    }
    val img = ingatGambar(path, 400)
    Column(Modifier.padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = g.teks)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (img != null) {
                Image(img, null, Modifier.size(72.dp).clip(BentukKecil), contentScale = ContentScale.Crop)
                Spacer(Modifier.padding(4.dp))
            }
            BarisTombol {
                TombolGaris("Kamera", Modifier.weight(1f), ikon = Icons.Rounded.PhotoCamera) {
                    val f = Foto.fileKamera(ctx); fileKamera = f
                    kamera.launch(FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f))
                }
                TombolGaris("Galeri", Modifier.weight(1f), ikon = Icons.Rounded.Image) {
                    galeri.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            }
        }
        if (path != null) Text("Hapus foto", color = Warna.Merah, style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(top = 4.dp).clip(BentukKecil).clickable { onPath(null) }.padding(2.dp))
    }
}

// ---------------------------------------------------------------------------
// Tugas: beres / tunda / lewati
// ---------------------------------------------------------------------------

@Composable
fun LembarTugas(app: RawatinApp, task: Task, onTutup: () -> Unit) {
    var mode by remember { mutableStateOf("pilih") }
    var aset by remember { mutableStateOf<Asset?>(null) }
    LaunchedEffect(task.assetId) { aset = app.db.assets().get(task.assetId) }
    val g = LocalGaya.current
    Lembar(task.title, onTutup) {
        Text("${aset?.name ?: ""} • ${Fmt.relatif(task.dueDay)} (${Fmt.tanggal(task.dueDay)})", color = g.teksLembut, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(14.dp))
        when (mode) {
            "pilih" -> {
                TombolBrutal("Udah beres!", ikon = Icons.Rounded.CheckCircle) { mode = "beres" }
                Spacer(Modifier.height(10.dp))
                TombolBrutal("Tunda dulu", warna = Warna.Kuning, ikon = Icons.Rounded.Schedule) { mode = "tunda" }
                Spacer(Modifier.height(10.dp))
                TombolBrutal("Lewati kali ini", warna = Warna.Oranye, ikon = Icons.Rounded.SkipNext) { mode = "lewati" }
            }
            "beres" -> aset?.let { FormCatat(app, it, task, judulAwal = task.title, onSelesai = onTutup) }
            "tunda" -> FormTunda(app, task, onTutup)
            "lewati" -> FormLewati(app, task, onTutup)
        }
    }
}

@Composable
private fun FormTunda(app: RawatinApp, task: Task, onTutup: () -> Unit) {
    val scope = rememberCoroutineScope()
    var hari by remember { mutableStateOf<Long?>(maxOf(task.dueDay, Fmt.hariIni()) + 7) }
    var galat by remember { mutableStateOf<String?>(null) }
    Text("Mau diundur ke kapan?", style = MaterialTheme.typography.titleMedium, color = LocalGaya.current.teks)
    FlowRow3 {
        listOf(3L to "+3 hari", 7L to "+1 minggu", 14L to "+2 minggu", 30L to "+1 bulan").forEach { (n, t) ->
            Chip(t, hari == Fmt.hariIni() + n, Warna.Kuning) { hari = Fmt.hariIni() + n }
        }
    }
    IsianTanggal("Tanggal baru", hari, { hari = it }, bolehKosong = false)
    PesanGalat(galat)
    TombolBrutal("Tunda", warna = Warna.Kuning) {
        val h = hari ?: return@TombolBrutal
        scope.launch {
            runCatching { app.repo.tundaTugas(task, h) }.onSuccess { onTutup() }.onFailure { galat = it.message }
        }
    }
}

@Composable
private fun FormLewati(app: RawatinApp, task: Task, onTutup: () -> Unit) {
    val scope = rememberCoroutineScope()
    var alasan by remember { mutableStateOf("") }
    var galat by remember { mutableStateOf<String?>(null) }
    Text("Kenapa dilewati? (wajib, biar riwayatnya jujur)", style = MaterialTheme.typography.titleMedium, color = LocalGaya.current.teks)
    FlowRow3 {
        listOf("Masih bagus", "Barang jarang dipakai", "Udah dikerjain di tempat lain", "Nggak relevan lagi").forEach {
            Chip(it, alasan == it, Warna.Oranye) { alasan = it }
        }
    }
    Isian("Alasan", alasan, { alasan = it })
    PesanGalat(galat)
    TombolBrutal("Lewati", warna = Warna.Oranye, aktif = alasan.isNotBlank()) {
        scope.launch { runCatching { app.repo.lewatiTugas(task, alasan) }.onSuccess { onTutup() }.onFailure { galat = it.message } }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow3(content: @Composable () -> Unit) {
    FlowRow(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
}

// ---------------------------------------------------------------------------
// Catat perawatan (dari tugas atau manual)
// ---------------------------------------------------------------------------

@Composable
fun FormCatat(app: RawatinApp, aset: Asset, task: Task?, judulAwal: String = "", lama: MaintenanceLog? = null, onSelesai: () -> Unit) {
    val scope = rememberCoroutineScope()
    val kat = Kategoris.cari(aset.categoryKey)
    var hari by remember { mutableStateOf<Long?>(lama?.day ?: Fmt.hariIni()) }
    var kerja by remember { mutableStateOf(lama?.work ?: judulAwal) }
    var biaya by remember { mutableStateOf(lama?.cost?.takeIf { it > 0 }?.toString() ?: "") }
    var bengkel by remember { mutableStateOf(lama?.vendor ?: "") }
    var km by remember { mutableStateOf(lama?.meter?.toString() ?: "") }
    var suku by remember { mutableStateOf(lama?.parts ?: "") }
    var catatan by remember { mutableStateOf(lama?.notes ?: "") }
    var foto by remember { mutableStateOf(lama?.photoPath) }
    var galat by remember { mutableStateOf<String?>(null) }

    IsianTanggal("Tanggal dikerjakan", hari, { hari = it }, bolehKosong = false)
    Isian("Apa yang dikerjain?", kerja, { kerja = it }, petunjuk = "Ganti oli, cuci AC, …")
    Isian("Biaya (Rp)", biaya, { biaya = it.filter(Char::isDigit) }, angka = true, petunjuk = "0 kalau gratis")
    Isian("Bengkel / teknisi", bengkel, { bengkel = it }, petunjuk = "opsional")
    if (kat.pakaiKm) Isian("Kilometer saat itu", km, { km = it.filter(Char::isDigit) }, angka = true)
    Isian("Suku cadang", suku, { suku = it }, petunjuk = "opsional, misal: oli 0,8 L, filter")
    Isian("Catatan", catatan, { catatan = it }, baris = 2)
    PilihFoto(foto, { foto = it }, "Foto struk / hasil")
    PesanGalat(galat)
    Spacer(Modifier.height(6.dp))
    TombolBrutal(if (lama != null) "Simpan koreksi" else "Simpan catatan", aktif = kerja.isNotBlank()) {
        val h = hari ?: return@TombolBrutal
        val log = (lama ?: MaintenanceLog(householdId = aset.householdId, assetId = aset.id, day = h, work = kerja)).copy(
            day = h, work = kerja.trim(), cost = biaya.toLongOrNull() ?: 0, vendor = bengkel.trim(),
            meter = km.toLongOrNull(), parts = suku.trim(), notes = catatan.trim(), photoPath = foto,
        )
        scope.launch {
            runCatching {
                when {
                    lama != null -> app.repo.koreksiCatatan(lama, log)
                    task != null -> app.repo.selesaikanTugas(task, log)
                    else -> app.repo.catatPerawatan(log)
                }
            }.onSuccess { onSelesai() }.onFailure { galat = it.message }
        }
    }
}

@Composable
fun LembarCatat(app: RawatinApp, aset: Asset, lama: MaintenanceLog? = null, onTutup: () -> Unit) {
    Lembar(if (lama != null) "Koreksi catatan" else "Catat perawatan", onTutup) {
        FormCatat(app, aset, null, lama = lama, onSelesai = onTutup)
    }
}

// ---------------------------------------------------------------------------
// Kilometer
// ---------------------------------------------------------------------------

@Composable
fun LembarKm(app: RawatinApp, aset: Asset, terakhir: Long?, onTutup: () -> Unit) {
    val scope = rememberCoroutineScope()
    var km by remember { mutableStateOf("") }
    var ganti by remember { mutableStateOf(false) }
    var galat by remember { mutableStateOf<String?>(null) }
    val g = LocalGaya.current
    Lembar("Update kilometer", onTutup) {
        Text("Terakhir: ${Fmt.angka(terakhir)} km", color = g.teksLembut)
        Isian("Angka di odometer sekarang", km, { km = it.filter(Char::isDigit) }, angka = true)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(ganti, { ganti = it })
            Text("Odometer baru diganti / direset", color = g.teks)
        }
        PesanGalat(galat)
        TombolBrutal("Simpan", aktif = km.isNotBlank()) {
            scope.launch {
                runCatching { app.repo.catatMeter(aset.id, km.toLong(), ganti) }.onSuccess { onTutup() }.onFailure { galat = it.message }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Kerusakan
// ---------------------------------------------------------------------------

/**
 * Pemilih barang untuk lembar isian. Dibuat supaya tetap jelas saat barangnya banyak:
 * - sudah dipilih: tampil SATU kartu ringkas + tombol "Ganti" (daftar disembunyikan, form jadi pendek);
 * - belum dipilih: kotak cari (kalau barang > 6), saringan kategori (kalau kategori > 1), lalu daftar
 *   baris berisi ikon, nama, dan nomor polisi/merek, dalam kotak yang bisa digulir sendiri.
 */
@Composable
fun PilihBarang(judul: String, semua: List<Asset>, terpilih: Asset?, batasTinggi: Boolean = true, onPilih: (Asset?) -> Unit) {
    val g = LocalGaya.current
    Text(judul, style = MaterialTheme.typography.titleMedium, color = g.teks)
    Spacer(Modifier.height(8.dp))
    if (terpilih != null) {
        BarisBarang(terpilih, dipilih = true, aksi = "Ganti") { onPilih(null) }
        Spacer(Modifier.height(6.dp))
        return
    }
    var cari by remember { mutableStateOf("") }
    var kat by remember { mutableStateOf<String?>(null) }
    val kategoriAda = remember(semua) { semua.map { it.categoryKey }.distinct() }
    val tampil = remember(semua, cari, kat) { saringBarang(semua, cari, kat) }
    if (semua.size > 6) Isian("Cari barang…", cari, { cari = it })
    if (kategoriAda.size > 1) Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Chip("Semua", kat == null, Warna.Lime, jumlah = semua.size) { kat = null }
        kategoriAda.forEach { k ->
            Chip(Kategoris.cari(k).nama, kat == k, Warna.Lime, ikon = ikonKategori(k), jumlah = semua.count { it.categoryKey == k }) { kat = if (kat == k) null else k }
        }
    }
    if (tampil.isEmpty()) Text(if (semua.isEmpty()) "Belum ada barang terdaftar." else "Nggak ketemu. Coba kata kunci lain.", color = g.teksLembut, modifier = Modifier.padding(vertical = 12.dp))
    // Tinggi dibatasi (sekitar 4 baris) supaya isian di bawahnya tetap kelihatan; daftarnya digulir sendiri.
    if (batasTinggi) Column(Modifier.heightIn(max = 264.dp).verticalScroll(rememberScrollState())) {
        tampil.forEach { a -> BarisBarang(a, dipilih = false, aksi = null) { onPilih(a) } }
    } else tampil.forEach { a -> BarisBarang(a, dipilih = false, aksi = null) { onPilih(a) } }
    if (batasTinggi && tampil.size > 4) Text("${tampil.size} barang • geser untuk lihat semua", style = MaterialTheme.typography.labelMedium, color = g.teksLembut, modifier = Modifier.padding(top = 4.dp))
    Spacer(Modifier.height(6.dp))
}

/** Saring barang menurut kategori dan kata kunci (nama, merek, nomor polisi), urut abjad. */
fun saringBarang(semua: List<Asset>, cari: String, kat: String?): List<Asset> {
    val q = cari.trim().lowercase()
    return semua.filter { a ->
        (kat == null || a.categoryKey == kat) &&
            (q.isEmpty() || a.name.lowercase().contains(q) || a.brand.lowercase().contains(q) || keteranganBarang(a).lowercase().contains(q))
    }.sortedBy { it.name.lowercase() }
}

/** Keterangan pembeda barang: nomor polisi kalau ada, kalau tidak merek/model, lalu kategori. */
private fun keteranganBarang(a: Asset): String =
    listOf(bacaExtra(a.extraJson)[Kategoris.KUNCI_NOPOL] ?: listOf(a.brand, a.model).filter { it.isNotBlank() }.joinToString(" "), Kategoris.cari(a.categoryKey).nama)
        .filter { it.isNotBlank() }.joinToString(" • ")

@Composable
private fun BarisBarang(a: Asset, dipilih: Boolean, aksi: String?, onClick: () -> Unit) {
    val g = LocalGaya.current
    KartuBrutal(Modifier.padding(vertical = 4.dp), warna = if (dipilih) g.kartu2 else null, padding = PaddingValues(horizontal = 12.dp, vertical = 10.dp), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            KotakIkon(ikonKategori(a.categoryKey), warnaKategoriIkon(a.categoryKey), Ukuran.ikonSedang)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(a.name, style = MaterialTheme.typography.titleMedium, color = g.teks, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(keteranganBarang(a), style = MaterialTheme.typography.labelMedium, color = g.teksLembut, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (aksi != null) Lencana(aksi, Warna.Lime, Icons.Rounded.SwapHoriz)
            else Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = g.teksLembut, modifier = Modifier.size(22.dp))
        }
    }
}

/**
 * Halaman lapor kerusakan (halaman penuh, bukan lembar dari bawah): ruangnya lega untuk memilih
 * barang, mengetik gejala, dan tombol "Laporkan" selalu terlihat di bawah.
 */
@Composable
fun LayarLaporRusak(app: RawatinApp, nav: Navigator, asetId: String?) {
    val scope = rememberCoroutineScope()
    val g = LocalGaya.current
    val semuaAset by app.db.assets().watchActive().collectAsState(initial = emptyList())
    var aset by remember { mutableStateOf<Asset?>(null) }
    LaunchedEffect(asetId) { if (asetId != null) aset = app.db.assets().get(asetId) }
    var gejala by remember { mutableStateOf("") }
    var urgensi by remember { mutableStateOf("Sedang") }
    var foto by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().imePadding()) {
        id.rawatin.app.ui.layar.Atas(nav, "Lapor kerusakan")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            if (asetId == null) PilihBarang("Barang yang mana?", semuaAset, aset, batasTinggi = false) { aset = it }
            else aset?.let { BarisBarang(it, dipilih = true, aksi = null) {} }
            // Isian berikutnya baru muncul setelah barangnya jelas, supaya satu langkah satu fokus.
            if (aset != null) {
                Spacer(Modifier.height(8.dp))
                Isian("Gejalanya gimana?", gejala, { gejala = it }, baris = 3, petunjuk = "AC netes air, rem bunyi, …")
                Spacer(Modifier.height(8.dp))
                Text("Seberapa urgent?", style = MaterialTheme.typography.titleMedium, color = g.teks)
                FlowRow3 {
                    listOf("Rendah" to Warna.Mint, "Sedang" to Warna.Kuning, "Tinggi" to Warna.Oranye, "Darurat" to Warna.Merah).forEach { (u, w) ->
                        Chip(u, urgensi == u, w) { urgensi = u }
                    }
                }
                PilihFoto(foto, { foto = it }, "Foto kerusakan")
            }
            Spacer(Modifier.height(16.dp))
        }
        // Tombol utama menempel di bawah, selalu terjangkau jempol.
        Column(Modifier.padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 12.dp).navigationBarsPadding()) {
            TombolBrutal("Laporkan", warna = Warna.Oranye, aktif = aset != null && gejala.isNotBlank()) {
                val a = aset ?: return@TombolBrutal
                scope.launch {
                    app.repo.laporRusak(DamageReport(householdId = a.householdId, assetId = a.id, symptom = gejala.trim(), urgency = urgensi, reportedDay = Fmt.hariIni(), photoPath = foto))
                    nav.kembali()
                }
            }
        }
    }
}

@Composable
fun LembarRusakDetail(app: RawatinApp, d: DamageReport, aset: Asset?, onTutup: () -> Unit) {
    val scope = rememberCoroutineScope()
    val g = LocalGaya.current
    var mode by remember { mutableStateOf("lihat") }
    var penyebab by remember { mutableStateOf(d.cause) }
    var tindakan by remember { mutableStateOf(d.action) }
    var biaya by remember { mutableStateOf(d.cost?.toString() ?: "") }
    var perkiraan by remember { mutableStateOf(d.estimate?.toString() ?: "") }
    var bengkel by remember { mutableStateOf("") }
    var garansi by remember { mutableStateOf<Long?>(null) }
    var hasil by remember { mutableStateOf(StatusRusak.SELESAI) }
    var persen by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(d.assetId) { persen = app.repo.persenBiayaDariHarga(d.assetId) }

    Lembar(d.symptom, onTutup) {
        Text("${aset?.name ?: ""} • dilaporkan ${Fmt.tanggal(d.reportedDay)} • ${d.urgency}", color = g.teksLembut)
        Spacer(Modifier.height(8.dp))
        Lencana(labelRusak(d.status), warnaRusak(d.status))
        val img = ingatGambar(d.photoPath, 800)
        if (img != null) {
            Spacer(Modifier.height(10.dp))
            Image(img, null, Modifier.fillMaxWidth().height(180.dp).clip(Bentuk), contentScale = ContentScale.Crop)
        }
        Spacer(Modifier.height(12.dp))
        if (d.status in StatusRusak.tertutup) {
            BarisInfo("Penyebab", d.cause.ifBlank { "-" })
            BarisInfo("Tindakan", d.action.ifBlank { "-" })
            BarisInfo("Biaya", Fmt.rupiah(d.cost))
            BarisInfo("Ditutup", Fmt.tanggal(d.closedDay))
            return@Lembar
        }
        when (mode) {
            "lihat" -> {
                if (d.status == StatusRusak.DILAPORKAN) {
                    TombolBrutal("Udah dicek, kasih penilaian", warna = Warna.Biru, ikon = Icons.Rounded.SearchOff) { mode = "nilai" }
                    Spacer(Modifier.height(10.dp))
                }
                if (d.status != StatusRusak.DIKERJAKAN) {
                    TombolBrutal("Lagi diperbaiki", warna = Warna.Kuning, ikon = Icons.Rounded.Construction) {
                        scope.launch { app.repo.ubahRusak(d, StatusRusak.DIKERJAKAN); onTutup() }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                TombolBrutal("Tutup laporan", ikon = Icons.Rounded.Flag) { mode = "tutup" }
            }
            "nilai" -> {
                Isian("Penyebab", penyebab, { penyebab = it })
                Isian("Perkiraan biaya (Rp)", perkiraan, { perkiraan = it.filter(Char::isDigit) }, angka = true)
                if (persen != null) {
                    val p = persen!!
                    KartuBrutal(warna = if (p >= 50) Warna.Oranye else Warna.Mint, bayangan = 3.dp) {
                        Text(
                            "Total biaya rawat barang ini udah $p% dari harga belinya." +
                                if (p >= 50) " Mungkin waktunya pertimbangin ganti baru" else " Masih aman buat diperbaiki",
                            color = Warna.Tinta,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
                TombolBrutal("Simpan penilaian", warna = Warna.Biru) {
                    scope.launch {
                        app.repo.ubahRusak(d.copy(cause = penyebab, estimate = perkiraan.toLongOrNull()), StatusRusak.DINILAI); onTutup()
                    }
                }
            }
            "tutup" -> {
                Text("Hasil akhirnya?", style = MaterialTheme.typography.titleMedium, color = g.teks)
                FlowRow3 {
                    Chip("Udah beres", hasil == StatusRusak.SELESAI, Warna.Lime, ikon = Icons.Rounded.CheckCircle) { hasil = StatusRusak.SELESAI }
                    Chip("Klaim garansi", hasil == StatusRusak.DIKLAIM, Warna.Biru, ikon = Icons.Rounded.ReceiptLong) { hasil = StatusRusak.DIKLAIM }
                    Chip("Nggak diperbaiki", hasil == StatusRusak.TIDAK_DIPERBAIKI, Warna.Merah, ikon = Icons.Rounded.Block) { hasil = StatusRusak.TIDAK_DIPERBAIKI }
                }
                Isian("Penyebab", penyebab, { penyebab = it })
                Isian("Tindakan", tindakan, { tindakan = it })
                if (hasil != StatusRusak.TIDAK_DIPERBAIKI) {
                    Isian("Biaya (Rp)", biaya, { biaya = it.filter(Char::isDigit) }, angka = true)
                    Isian("Bengkel / teknisi", bengkel, { bengkel = it })
                    IsianTanggal("Garansi perbaikan sampai", garansi, { garansi = it })
                }
                TombolBrutal("Tutup laporan") {
                    scope.launch {
                        app.repo.tutupRusak(d, hasil, penyebab, tindakan, biaya.toLongOrNull(), bengkel, garansi); onTutup()
                    }
                }
            }
        }
    }
}

fun labelRusak(s: String) = when (s) {
    StatusRusak.DILAPORKAN -> "Dilaporkan"
    StatusRusak.DINILAI -> "Udah dicek"
    StatusRusak.DIKERJAKAN -> "Lagi diperbaiki"
    StatusRusak.SELESAI -> "Beres"
    StatusRusak.DIKLAIM -> "Diklaim garansi"
    else -> "Nggak diperbaiki"
}

fun warnaRusak(s: String) = when (s) {
    StatusRusak.DILAPORKAN -> Warna.Oranye
    StatusRusak.DINILAI -> Warna.Biru
    StatusRusak.DIKERJAKAN -> Warna.Kuning
    StatusRusak.SELESAI, StatusRusak.DIKLAIM -> Warna.Lime
    else -> Warna.Oranye
}

// ---------------------------------------------------------------------------
// Dokumen
// ---------------------------------------------------------------------------

@Composable
fun LembarDokumen(app: RawatinApp, aset: Asset, lama: Document? = null, perpanjang: Boolean = false, onTutup: () -> Unit) {
    val scope = rememberCoroutineScope()
    val kat = Kategoris.cari(aset.categoryKey)
    val g = LocalGaya.current
    var jenis by remember { mutableStateOf(lama?.type ?: kat.dokumen.first()) }
    var nomor by remember { mutableStateOf(if (perpanjang) "" else lama?.number ?: "") }
    var sampai by remember { mutableStateOf<Long?>(if (perpanjang) lama?.validUntilDay?.plus(365) else lama?.validUntilDay) }
    var biaya by remember { mutableStateOf(if (perpanjang) "" else lama?.cost?.toString() ?: "") }
    var foto by remember { mutableStateOf(if (perpanjang) null else lama?.photoPath) }
    Lembar(if (perpanjang) "Perpanjang ${lama?.type}" else if (lama != null) "Ubah dokumen" else "Tambah dokumen", onTutup) {
        if (!perpanjang) {
            Text("Jenis", style = MaterialTheme.typography.titleMedium, color = g.teks)
            FlowRow3 {
                (kat.dokumen + JenisDokumen.semua.filter { it !in kat.dokumen }).forEach { Chip(it, jenis == it, Warna.Biru) { jenis = it } }
            }
        }
        Isian("Nomor dokumen / polis", nomor, { nomor = it }, petunjuk = if (perpanjang) "kosongkan kalau sama" else "opsional")
        IsianTanggal("Berlaku sampai", sampai, { sampai = it }, bolehKosong = false)
        Isian("Biaya (Rp)", biaya, { biaya = it.filter(Char::isDigit) }, angka = true, petunjuk = "opsional")
        if (!perpanjang) PilihFoto(foto, { foto = it }, "Foto dokumen")
        Spacer(Modifier.height(6.dp))
        TombolBrutal("Simpan", aktif = sampai != null) {
            val s = sampai ?: return@TombolBrutal
            scope.launch {
                if (perpanjang && lama != null) app.repo.perpanjang(lama, s, biaya.toLongOrNull(), nomor)
                else app.repo.simpanDokumen(
                    (lama ?: Document(householdId = aset.householdId, assetId = aset.id, type = jenis, validUntilDay = s))
                        .copy(type = jenis, number = nomor.trim(), validUntilDay = s, cost = biaya.toLongOrNull(), photoPath = foto)
                )
                onTutup()
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Jadwal
// ---------------------------------------------------------------------------

@Composable
fun LembarJadwal(app: RawatinApp, aset: Asset, lama: Schedule? = null, onTutup: () -> Unit) {
    val scope = rememberCoroutineScope()
    val kat = Kategoris.cari(aset.categoryKey)
    val g = LocalGaya.current
    var judul by remember { mutableStateOf(lama?.title ?: "") }
    var tiapHari by remember { mutableStateOf(lama?.intervalDays?.toString() ?: "") }
    var tiapKm by remember { mutableStateOf(lama?.intervalKm?.toString() ?: "") }
    var terakhir by remember { mutableStateOf<Long?>(lama?.lastDoneDay ?: Fmt.hariIni()) }
    Lembar(if (lama != null) "Ubah jadwal" else "Jadwal baru", onTutup) {
        val pilihanCepat = kat.jadwalUntuk(kat.pilihanDari(id.rawatin.app.domain.bacaExtra(aset.extraJson)))
        if (lama == null && pilihanCepat.isNotEmpty()) {
            Text("Pilih cepat", style = MaterialTheme.typography.titleMedium, color = g.teks)
            FlowRow3 {
                pilihanCepat.forEach { t ->
                    Chip(t.judul, judul == t.judul, Warna.Lime) {
                        judul = t.judul; tiapHari = t.tiapHari?.toString() ?: ""; tiapKm = t.tiapKm?.toString() ?: ""
                    }
                }
            }
        }
        Isian("Nama perawatan", judul, { judul = it })
        Isian("Tiap berapa hari?", tiapHari, { tiapHari = it.filter(Char::isDigit) }, angka = true, petunjuk = "misal 90")
        if (kat.pakaiKm) {
            Isian("…atau tiap berapa km?", tiapKm, { tiapKm = it.filter(Char::isDigit) }, angka = true, petunjuk = "misal 2000")
            Text("Kalau dua-duanya diisi, mana yang duluan yang dipakai.", color = g.teksLembut, style = MaterialTheme.typography.bodyMedium)
        }
        IsianTanggal("Terakhir dikerjakan", terakhir, { terakhir = it }, bolehKosong = false)
        Spacer(Modifier.height(6.dp))
        val sah = judul.isNotBlank() && (tiapHari.toIntOrNull() ?: 0) + (tiapKm.toIntOrNull() ?: 0) > 0
        TombolBrutal("Simpan jadwal", aktif = sah) {
            scope.launch {
                val meter = app.db.meters().forAsset(aset.id).firstOrNull()?.value
                val s = (lama ?: Schedule(householdId = aset.householdId, assetId = aset.id, title = judul, lastDoneDay = terakhir!!)).copy(
                    title = judul.trim(), intervalDays = tiapHari.toIntOrNull()?.takeIf { it > 0 },
                    intervalKm = tiapKm.toIntOrNull()?.takeIf { it > 0 }, lastDoneDay = terakhir!!,
                    lastDoneMeter = if (tiapKm.isNotBlank()) (lama?.lastDoneMeter ?: meter) else null,
                )
                app.repo.simpanJadwal(s); onTutup()
            }
        }
        if (lama != null) {
            Spacer(Modifier.height(10.dp))
            BarisTombol {
                TombolGaris(if (lama.paused) "▶️ Jalankan lagi" else "Jeda", Modifier.weight(1f)) {
                    scope.launch { app.repo.simpanJadwal(lama.copy(paused = !lama.paused)); onTutup() }
                }
                TombolGaris("Hapus", Modifier.weight(1f), ikon = Icons.Rounded.Delete) { scope.launch { app.repo.hapusJadwal(lama); onTutup() } }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Status & pelepasan
// ---------------------------------------------------------------------------

@Composable
fun LembarStatus(app: RawatinApp, aset: Asset, onTutup: () -> Unit, onLepas: () -> Unit) {
    val scope = rememberCoroutineScope()
    val g = LocalGaya.current
    Lembar("Status barang", onTutup) {
        listOf(
            Triple(StatusAset.AKTIF, "Aktif dipakai", "Jadwal jalan normal"),
            Triple(StatusAset.DIPERBAIKI, "Lagi diperbaiki", "Sementara nggak bisa dipakai"),
            Triple(StatusAset.DIPINJAMKAN, "Dipinjamkan", "Lagi dipakai orang lain"),
            Triple(StatusAset.DISIMPAN, "Disimpan", "Jadwal dijeda, pengingat dokumen tetap jalan"),
        ).forEach { (s, t, sub) ->
            KartuBrutal(
                warna = if (aset.status == s) Warna.Lime else null, bayangan = 3.dp,
                modifier = Modifier.padding(vertical = 4.dp),
                onClick = { scope.launch { app.repo.ubahStatus(aset.id, s); onTutup() } },
            ) {
                Text(t, style = MaterialTheme.typography.titleMedium, color = if (aset.status == s) Warna.Tinta else g.teks)
                Text(sub, style = MaterialTheme.typography.bodyMedium, color = if (aset.status == s) Warna.Tinta else g.teksLembut)
            }
        }
        Spacer(Modifier.height(10.dp))
        TombolBrutal("Lepas barang ini (jual/buang/hilang)", warna = Warna.Oranye, ikon = Icons.Rounded.WavingHand, onClick = onLepas)
    }
}

@Composable
fun LembarLepas(app: RawatinApp, aset: Asset, onTutup: () -> Unit) {
    val scope = rememberCoroutineScope()
    val g = LocalGaya.current
    var alasan by remember { mutableStateOf("Dijual") }
    var hari by remember { mutableStateOf<Long?>(Fmt.hariIni()) }
    var harga by remember { mutableStateOf("") }
    Lembar("Lepas ${aset.name}", onTutup) {
        Text("Riwayatnya tetap disimpan di Arsip, jadwal & tugasnya berhenti.", color = g.teksLembut)
        FlowRow3 {
            listOf("Dijual", "Dihibahkan", "Dibuang", "Hilang", "Rusak total", "Dicuri").forEach { Chip(it, alasan == it, Warna.Oranye) { alasan = it } }
        }
        IsianTanggal("Tanggal", hari, { hari = it }, bolehKosong = false)
        if (alasan == "Dijual") Isian("Harga jual (Rp)", harga, { harga = it.filter(Char::isDigit) }, angka = true)
        Spacer(Modifier.height(6.dp))
        TombolBrutal("Lepas sekarang", warna = Warna.Merah) {
            scope.launch { app.repo.lepasAset(aset.id, alasan, hari ?: Fmt.hariIni(), harga.toLongOrNull()); onTutup() }
        }
    }
}
