package id.rawatin.app.ui.layar

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import id.rawatin.app.ui.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.rawatin.app.BuildConfig
import id.rawatin.app.RawatinApp
import id.rawatin.app.data.Asset
import id.rawatin.app.data.DamageReport
import id.rawatin.app.data.Document
import id.rawatin.app.data.Ekspor
import id.rawatin.app.data.StatusRusak
import id.rawatin.app.domain.Fmt
import id.rawatin.app.domain.Kategoris
import id.rawatin.app.notif.Notif
import id.rawatin.app.notif.PekerjaPengingat
import id.rawatin.app.data.Cadangan
import id.rawatin.app.domain.Bahasa
import id.rawatin.app.ui.BarisInfo
import id.rawatin.app.ui.BarisTombol
import id.rawatin.app.ui.BentukKecil
import id.rawatin.app.ui.Chip
import id.rawatin.app.ui.Isian
import id.rawatin.app.ui.KartuBrutal
import id.rawatin.app.ui.Kosong
import id.rawatin.app.ui.Layar
import id.rawatin.app.ui.LembarRusakDetail
import id.rawatin.app.ui.Navigator
import id.rawatin.app.ui.Stiker
import id.rawatin.app.ui.SubJudul
import id.rawatin.app.ui.TombolBrutal
import id.rawatin.app.ui.TombolGaris
import id.rawatin.app.ui.theme.LocalGaya
import id.rawatin.app.ui.theme.Warna
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun LayarLainnya(app: RawatinApp, nav: Navigator) {
    val g = LocalGaya.current
    val menu = listOf(
        listOf(Icons.Rounded.ReportProblem, "Kerusakan", "Lapor & pantau yang rusak", Layar.Rusak, Warna.Oranye),
        listOf(Icons.Rounded.Description, "Dokumen", "Pajak, STNK, garansi, asuransi", Layar.Dokumen, Warna.Biru),
        listOf(Icons.Rounded.BarChart, "Laporan biaya", "Duitnya lari ke mana aja", Layar.Laporan, Warna.Mint),
        listOf(Icons.Rounded.Archive, "Arsip", "Barang yang udah dilepas", Layar.Arsip, Warna.Kuning),
        listOf(Icons.Rounded.Settings, "Pengaturan", "Tema, cadangan, ekspor data", Layar.Pengaturan, Warna.Biru),
        listOf(Icons.Rounded.QuestionAnswer, "Bantuan", "Pertanyaan yang sering muncul", Layar.Bantuan, Warna.Lime),
    )
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(16.dp)) {
        item {
            Box(Modifier.fillMaxWidth()) {
                Text("Lainnya", style = MaterialTheme.typography.displaySmall, color = g.teks)
                Stiker("gratis selamanya", Warna.Lime, Modifier.align(Alignment.CenterEnd))
            }
            Spacer(Modifier.height(12.dp))
        }
        // Menu dikelompokkan dalam dua kartu, baris dipisah garis tipis (bukan 6 kartu besar terpisah).
        listOf("Catatan" to menu.take(4), "Aplikasi" to menu.drop(4)).forEach { (judulGrup, isi) ->
            item {
                Text(judulGrup.uppercase(), style = MaterialTheme.typography.labelMedium, color = g.teksLembut, modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 8.dp))
                KartuBrutal(padding = PaddingValues(vertical = 4.dp)) {
                    isi.forEachIndexed { i, m ->
                        if (i > 0) Box(Modifier.padding(start = 70.dp).fillMaxWidth().height(1.dp).background(g.garis))
                        Row(
                            Modifier.fillMaxWidth().clickable { nav.ke(m[3] as Layar) }.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            id.rawatin.app.ui.KotakIkon(m[0] as androidx.compose.ui.graphics.vector.ImageVector, m[4] as Color)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(m[1] as String, style = MaterialTheme.typography.titleMedium, color = g.teks)
                                Text(m[2] as String, style = MaterialTheme.typography.bodyMedium, color = g.teksLembut, maxLines = 1)
                            }
                            androidx.compose.material3.Icon(Icons.Rounded.ChevronRight, null, tint = g.teksLembut)
                        }
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(18.dp))
            Text("Rawatin v${BuildConfig.VERSION_NAME} • gratis, tanpa iklan", style = MaterialTheme.typography.labelMedium, color = g.teksLembut, modifier = Modifier.fillMaxWidth())
        }
    }
}

// ---------------------------------------------------------------------------

@Composable
fun LayarRusak(app: RawatinApp, nav: Navigator) {
    val aset by app.db.assets().watchActive().collectAsState(initial = emptyList())
    val rusak by app.db.damages().watchAll().collectAsState(initial = emptyList())
    var lapor by remember { mutableStateOf(false) }
    var dibuka by remember { mutableStateOf<DamageReport?>(null) }
    var filter by remember { mutableStateOf("Terbuka") }
    val peta = aset.associateBy { it.id }
    val tampil = rusak.filter { if (filter == "Terbuka") it.status !in StatusRusak.tertutup else it.status in StatusRusak.tertutup }
    Column(Modifier.fillMaxSize()) {
        Atas(nav, "Kerusakan")
        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp)) {
            item {
                TombolGaris("Lapor kerusakan", Modifier.fillMaxWidth(), Icons.Rounded.Add) { nav.ke(Layar.LaporRusak()) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 10.dp)) {
                    Chip("Terbuka", filter == "Terbuka", Warna.Oranye) { filter = "Terbuka" }
                    Chip("Selesai", filter == "Selesai", Warna.Lime) { filter = "Selesai" }
                }
            }
            if (tampil.isEmpty()) item { Kosong(if (filter == "Terbuka") Icons.Rounded.Verified else Icons.Rounded.Inbox, if (filter == "Terbuka") "Nggak ada yang rusak" else "Belum ada", "Mantap, semua barang sehat.", tengah = true) }
            items(tampil, key = { it.id }) { d -> ItemRusak(d, peta[d.assetId]?.name) { dibuka = d } }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
    dibuka?.let { LembarRusakDetail(app, it, peta[it.assetId]) { dibuka = null } }
}

@Composable
fun LayarDokumen(app: RawatinApp, nav: Navigator) {
    val g = LocalGaya.current
    val aset by app.db.assets().watchActive().collectAsState(initial = emptyList())
    val dok by app.db.documents().watchCurrent().collectAsState(initial = emptyList())
    var dibuka by remember { mutableStateOf<Pair<Document, Boolean>?>(null) }
    val peta = aset.associateBy { it.id }
    val today = Fmt.hariIni()
    val tampil = dok.filter { peta.containsKey(it.assetId) }
    Column(Modifier.fillMaxSize()) {
        Atas(nav, "Dokumen")
        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp)) {
            item { Text("Diurutkan dari yang paling dekat habis. Tambah dokumen dari halaman barangnya.", color = g.teksLembut, style = MaterialTheme.typography.bodyMedium) }
            if (tampil.isEmpty()) item { Kosong(Icons.Rounded.Description, "Belum ada dokumen", "Buka salah satu barang, pilih tab Dokumen, lalu tambah.", tengah = true) }
            val habis = tampil.filter { it.validUntilDay < today }
            val segera = tampil.filter { it.validUntilDay - today in 0..30 }
            val nanti = tampil.filter { it.validUntilDay - today > 30 }
            listOf("Udah lewat" to habis, "≤ 30 hari" to segera, "Masih lama" to nanti).forEach { (j, l) ->
                if (l.isNotEmpty()) {
                    item(key = j) { SubJudul("$j  ${l.size}") }
                    items(l, key = { it.id }) { d -> ItemDokumen(d, peta[d.assetId]?.name) { dibuka = d to false } }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
    dibuka?.let { (d, p) ->
        val a = peta[d.assetId] ?: return@let
        if (p) id.rawatin.app.ui.LembarDokumen(app, a, d, true) { dibuka = null }
        else LembarDokumenAksi(app, a, d, onTutup = { dibuka = null }, onPerpanjang = { dibuka = d to true })
    }
}

@Composable
fun LayarArsip(app: RawatinApp, nav: Navigator) {
    val g = LocalGaya.current
    val arsip by app.db.assets().watchArchived().collectAsState(initial = emptyList())
    Column(Modifier.fillMaxSize()) {
        Atas(nav, "Arsip")
        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp)) {
            item { Text("Barang yang udah dilepas. Riwayatnya tetap aman di sini.", color = g.teksLembut) }
            if (arsip.isEmpty()) item { Kosong(Icons.Rounded.Archive, "Arsip kosong", "Barang yang dijual, dibuang, atau hilang bakal pindah ke sini.", tengah = true) }
            items(arsip, key = { it.id }) { a ->
                KartuBrutal(Modifier.padding(vertical = 5.dp), bayangan = 3.dp, onClick = { nav.ke(Layar.AsetDetail(a.id)) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        id.rawatin.app.ui.KotakIkon(id.rawatin.app.ui.ikonKategori(a.categoryKey), warnaKategori(a.categoryKey), 42.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(a.name, style = MaterialTheme.typography.titleMedium, color = g.teks)
                            Text("${a.disposeReason} • ${Fmt.tanggal(a.disposedDay)}", style = MaterialTheme.typography.bodyMedium, color = g.teksLembut)
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Laporan biaya
// ---------------------------------------------------------------------------

@Composable
fun LayarLaporan(app: RawatinApp, nav: Navigator) {
    val g = LocalGaya.current
    val log by app.db.logs().watchAll().collectAsState(initial = emptyList())
    var semuaAset by remember { mutableStateOf<List<Asset>>(emptyList()) }
    LaunchedEffect(log) { semuaAset = app.db.assets().all() }
    var tahun by remember { mutableStateOf(LocalDate.now().year) }
    val peta = remember(semuaAset) { semuaAset.associateBy { it.id } }
    val lap = remember(log, peta, tahun) { id.rawatin.app.ui.hitungLaporan(log, peta, tahun, LocalDate.now().year) }
    val total = lap.total
    val perBulan = lap.perBulan
    val puncak = perBulan.max()
    val maks = puncak.coerceAtLeast(1)
    val perKat = lap.perKat
    val perAset = lap.perAset
    val tahunAda = lap.tahunAda
    val idLocale = id.rawatin.app.domain.Fmt.lokal()

    Column(Modifier.fillMaxSize()) {
        Atas(nav, "Laporan biaya")
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { tahunAda.take(4).forEach { t -> Chip("$t", tahun == t, Warna.Mint) { tahun = t } } }
            Spacer(Modifier.height(12.dp))
            KartuBrutal(warna = Warna.Mint, bayangan = 6.dp, hias = true) {
                Text("Total $tahun", style = MaterialTheme.typography.titleMedium, color = Warna.Tinta)
                Text(Fmt.rupiah(total), style = MaterialTheme.typography.displaySmall, color = Warna.Tinta)
                Text("${lap.jumlah} kali perawatan • rata-rata ${Fmt.rupiah(total / 12)}/bulan", color = Warna.Tinta)
            }
            SubJudul("Per bulan")
            KartuBrutal(bayangan = 3.dp) {
                // Batang ramping di atas, label bulan di baris sendiri supaya semua sejajar.
                Row(Modifier.fillMaxWidth().height(130.dp), verticalAlignment = Alignment.Bottom) {
                    perBulan.forEach { v ->
                        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.Bottom, horizontalAlignment = Alignment.CenterHorizontally) {
                            if (v > 0) Text(singkat(v), fontSize = 9.sp, color = g.teks, maxLines = 1, softWrap = false)
                            Spacer(Modifier.height(2.dp))
                            Box(
                                Modifier.fillMaxWidth(0.5f).height((100f * v / maks).dp.coerceAtLeast(if (v > 0) 4.dp else 2.dp))
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(if (v > 0 && v == puncak) Warna.Oranye else if (v > 0) Warna.Lime else g.garis)
                            )
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(g.garis))
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth()) {
                    perBulan.indices.forEach { i ->
                        Text(
                            java.time.Month.of(i + 1).getDisplayName(TextStyle.NARROW, idLocale), fontSize = 11.sp, color = g.teksLembut,
                            modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 1,
                        )
                    }
                }
            }
            SubJudul("Per kategori")
            if (perKat.isEmpty()) Text("Belum ada biaya tercatat di $tahun.", color = g.teksLembut)
            perKat.forEach { (k, v) ->
                val c = Kategoris.cari(k)
                Batang(c.nama, v, total, warnaKategori(k))
            }
            SubJudul("Barang paling boros")
            perAset.forEachIndexed { i, (id, v) ->
                Batang("${i + 1}. ${peta[id]?.name ?: "?"}", v, perAset.first().second, Warna.kartu[i % Warna.kartu.size])
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun Batang(label: String, nilai: Long, maks: Long, warna: Color) {
    val g = LocalGaya.current
    Column(Modifier.padding(vertical = 5.dp)) {
        Row {
            Text(label, style = MaterialTheme.typography.titleMedium, color = g.teks, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(Fmt.rupiah(nilai), style = MaterialTheme.typography.titleMedium, color = g.teks)
        }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(14.dp).clip(BentukKecil).background(g.kartu2)) {
            Box(Modifier.fillMaxWidth((nilai.toFloat() / maks.coerceAtLeast(1)).coerceIn(0.02f, 1f)).height(14.dp).clip(BentukKecil).background(warna))
        }
    }
}

// ---------------------------------------------------------------------------
// Pengaturan
// ---------------------------------------------------------------------------

@Composable
fun LayarPengaturan(app: RawatinApp, nav: Navigator, onTema: (String) -> Unit, onKeluar: () -> Unit) {
    val g = LocalGaya.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val rumah by app.db.households().watch().collectAsState(initial = null)
    var tema by remember { mutableStateOf(app.prefs.getString("tema", "gelap") ?: "gelap") }
    var sibuk by remember { mutableStateOf<String?>(null) }
    var pesan by remember { mutableStateOf<String?>(null) }
    var konfirm by remember { mutableStateOf(false) }
    var ketik by remember { mutableStateOf("") }
    var namaRumah by remember(rumah?.id) { mutableStateOf(rumah?.name ?: "") }
    var namaSaya by remember(rumah?.id) { mutableStateOf(rumah?.ownerName ?: "") }
    var mauPulihkan by remember { mutableStateOf<android.net.Uri?>(null) }
    val simpanCadangan = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            sibuk = "cadangan"
            scope.launch {
                pesan = runCatching { Cadangan.tulis(ctx, app.db, uri) }
                    .fold({ n -> app.prefs.edit().putLong("cadanganTerakhir", System.currentTimeMillis()).apply(); "Cadangan tersimpan: $n barang + semua foto." }, { "Gagal bikin cadangan: ${it.message}" })
                sibuk = null
            }
        }
    }
    val pilihCadangan = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) mauPulihkan = uri }
    val cadanganTerakhir = app.prefs.getLong("cadanganTerakhir", 0L)

    Column(Modifier.fillMaxSize()) {
        Atas(nav, "Pengaturan")
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            SubJudul("Tampilan")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("sistem" to "Ikut HP", "terang" to "Terang", "gelap" to "Gelap").forEach { (k, t) ->
                    Chip(t, tema == k, Warna.Lime) { tema = k; onTema(k) }
                }
            }
            SubJudul("Bahasa")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(Bahasa.ID to "Indonesia", Bahasa.EN to "English").forEach { (k, t) ->
                    Chip(t, (if (Bahasa.inggris) Bahasa.EN else Bahasa.ID) == k, Warna.Lime) {
                        Bahasa.setel(k); app.prefs.edit().putString("bahasa", k).apply()
                        id.rawatin.app.notif.Notif.siapkanKanal(app)
                    }
                }
            }

            SubJudul("Rumah")
            Isian("Nama rumah", namaRumah, { namaRumah = it })
            Isian("Nama panggilanmu", namaSaya, { namaSaya = it })
            TombolGaris("Simpan nama", Modifier.fillMaxWidth(), ikon = Icons.Rounded.Check) {
                val r = rumah ?: return@TombolGaris
                scope.launch {
                    app.repo.ubahRumah(r, namaRumah, namaSaya)
                    pesan = "Nama disimpan"
                }
            }

            SubJudul("Penyimpanan")
            KartuBrutal(bayangan = 3.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    id.rawatin.app.ui.KotakIkon(Icons.Rounded.PhoneAndroid, Warna.Mint)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Semua data cuma di HP ini", style = MaterialTheme.typography.titleMedium, color = g.teks)
                        Text("Rawatin nggak punya server dan nggak butuh internet. Gratis, tanpa akun, tanpa iklan.", style = MaterialTheme.typography.bodyMedium, color = g.teksLembut)
                    }
                }
            }

            SubJudul("Pengingat")
            KartuBrutal(bayangan = 3.dp) {
                Text(if (Notif.boleh(ctx)) "Pemberitahuan aktif, tiap pagi jam 07.00" else "Pemberitahuan dimatiin. Nyalain di pengaturan HP biar nggak kelewat.", color = g.teks)
                Spacer(Modifier.height(8.dp))
                TombolGaris("Coba kirim pengingat sekarang", Modifier.fillMaxWidth(), ikon = Icons.Rounded.NotificationsActive) {
                    app.getSharedPreferences("pengingat", 0).edit().remove("terakhir").apply()
                    androidx.work.WorkManager.getInstance(ctx).enqueue(androidx.work.OneTimeWorkRequestBuilder<PekerjaPengingat>().build())
                    pesan = "Kalau ada yang jatuh tempo, pemberitahuannya muncul sebentar lagi."
                }
            }

            SubJudul("Cadangan")
            KartuBrutal(bayangan = 3.dp) {
                Text(
                    if (cadanganTerakhir == 0L) "Belum pernah bikin cadangan. Kalau HP hilang atau rusak, data ikut hilang, jadi simpan cadangan sebulan sekali ya."
                    else "Cadangan terakhir: ${Fmt.tanggal(Fmt.hariDari(cadanganTerakhir))}",
                    style = MaterialTheme.typography.bodyMedium, color = if (cadanganTerakhir == 0L) g.aksen(Warna.Oranye) else g.teksLembut,
                )
                Spacer(Modifier.height(10.dp))
                BarisTombol {
                    TombolGaris(if (sibuk == "cadangan") "Nyimpen…" else "Cadangkan", Modifier.weight(1f), ikon = Icons.Rounded.Save) { simpanCadangan.launch(Cadangan.namaFile()) }
                    TombolGaris(if (sibuk == "pulihkan") "Mulihin…" else "Pulihkan", Modifier.weight(1f), ikon = Icons.Rounded.Restore) { pilihCadangan.launch(arrayOf("application/zip", "application/octet-stream")) }
                }
                Spacer(Modifier.height(8.dp))
                Text("File cadangan bisa kamu simpan di memori HP, flashdisk, atau kirim ke diri sendiri. Pindah HP? Pasang Rawatin di HP baru lalu tekan Pulihkan.", style = MaterialTheme.typography.labelMedium, color = g.teksLembut)
            }
            Spacer(Modifier.height(8.dp))
            TombolGaris(if (sibuk == "ekspor") "Nyiapin…" else "Ekspor ke Excel (CSV)", Modifier.fillMaxWidth(), ikon = Icons.Rounded.TableChart) { ekspor(app, ctx, false, scope, { sibuk = it }, { pesan = it }) }
            Spacer(Modifier.height(8.dp))
            TombolGaris("Kebijakan privasi", Modifier.fillMaxWidth(), ikon = Icons.Rounded.Lock) { nav.ke(Layar.Privasi) }

            pesan?.let { Text(it, color = g.teks, modifier = Modifier.padding(vertical = 10.dp)) }

            SubJudul("Zona bahaya")
            TombolBrutal("Hapus semua data", warna = Warna.Merah, ikon = Icons.Rounded.DeleteForever) { konfirm = true }
            Spacer(Modifier.height(10.dp))
        }
    }

    if (konfirm) AlertDialog(
        onDismissRequest = { konfirm = false },
        title = { Text("Yakin hapus semua data?") },
        text = {
            Column {
                Text("Semua data dan foto di HP ini langsung dihapus. Nggak bisa dikembalikan kecuali kamu punya file cadangan.")
                Isian("Ketik HAPUS buat lanjut", ketik, { ketik = it })
            }
        },
        confirmButton = {
            TextButton(enabled = ketik.trim().uppercase() in setOf("HAPUS", "DELETE"), onClick = {
                scope.launch {
                    app.repo.hapusSemuaLokal()
                    File(ctx.filesDir, "foto").deleteRecursively()
                    app.prefs.edit().clear().putBoolean("panduan", true).apply()
                    konfirm = false
                    onKeluar()
                }
            }) { Text("Hapus semuanya", color = Warna.Merah) }
        },
        dismissButton = { TextButton(onClick = { konfirm = false }) { Text("Nggak jadi") } },
    )

    mauPulihkan?.let { uri ->
        AlertDialog(
            onDismissRequest = { mauPulihkan = null },
            title = { Text("Pulihkan dari cadangan?") },
            text = { Text("Data yang ada di HP ini sekarang akan diganti dengan isi file cadangan.") },
            confirmButton = {
                TextButton(onClick = {
                    mauPulihkan = null; sibuk = "pulihkan"
                    scope.launch {
                        pesan = runCatching { Cadangan.pulihkan(ctx, app.db, uri) }
                            .fold({ n -> app.repo.segarkanTugas(); "Beres! $n barang dipulihkan." }, { "Gagal memulihkan: ${it.message}" })
                        sibuk = null
                    }
                }) { Text("Pulihkan") }
            },
            dismissButton = { TextButton(onClick = { mauPulihkan = null }) { Text("Nggak jadi") } },
        )
    }
}

private fun ekspor(app: RawatinApp, ctx: android.content.Context, foto: Boolean, scope: kotlinx.coroutines.CoroutineScope, sibuk: (String?) -> Unit, pesan: (String) -> Unit) {
    sibuk("ekspor")
    scope.launch {
        runCatching { Ekspor.buat(ctx, app.db, foto) }
            .onSuccess { Ekspor.bagikan(ctx, it); pesan("File ekspor siap (${it.length() / 1024} KB)") }
            .onFailure { pesan("Gagal ekspor: ${it.message}") }
        sibuk(null)
    }
}

// ---------------------------------------------------------------------------
// Bantuan & privasi
// ---------------------------------------------------------------------------

private val tanyaJawab = listOf(
    "Kok tugasnya belum muncul?" to "Tugas baru muncul 7 hari sebelum jatuh tempo, biar daftar tugasmu nggak penuh. Jadwalnya tetap kelihatan di halaman barang Jadwal.",
    "Jadwal km-nya bilang \"isi km dulu\"?" to "Rawatin butuh minimal dua catatan kilometer buat nebak kapan servis berikutnya. Update km tiap isi bensin atau seminggu sekali ya.",
    "Bedanya tunda sama lewati?" to "Tunda = dikerjain nanti, tanggalnya mundur. Lewati = siklus ini nggak dikerjain (wajib kasih alasan), jadwal lanjut ke siklus berikutnya.",
    "Kenapa barang nggak bisa dihapus?" to "Barang yang udah punya riwayat servis atau kerusakan cuma bisa dilepas (jual/buang/hilang) supaya riwayatnya tetap ada. Hapus cuma buat salah input.",
    "Datanya dikirim ke mana?" to "Nggak ke mana-mana. Rawatin nggak punya server dan nggak minta izin internet, jadi semua data cuma ada di HP ini.",
    "Ganti HP gimana?" to "Di HP lama: Pengaturan, Cadangkan, simpan filenya. Pindahin file itu ke HP baru, pasang Rawatin, lalu Pengaturan, Pulihkan.",
    "Kalau HP hilang?" to "Data ikut hilang kalau nggak ada cadangan. Biasakan Cadangkan sebulan sekali dan simpan filenya di tempat lain (flashdisk, laptop).",
    "Ini beneran gratis?" to "Iya, gratis selamanya: tanpa akun, tanpa langganan, tanpa iklan.",
)

@Composable
fun LayarBantuan(nav: Navigator) {
    val g = LocalGaya.current
    var buka by remember { mutableStateOf<Int?>(0) }
    Column(Modifier.fillMaxSize()) {
        Atas(nav, "Bantuan")
        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp)) {
            items(tanyaJawab.size) { i ->
                val (q, a) = tanyaJawab[i]
                KartuBrutal(Modifier.padding(vertical = 5.dp), warna = if (buka == i) Warna.Lime else null, bayangan = 3.dp, onClick = { buka = if (buka == i) null else i }) {
                    Text(q, style = MaterialTheme.typography.titleMedium, color = if (buka == i) Warna.Tinta else g.teks)
                    if (buka == i) Text(a, color = Warna.Tinta, modifier = Modifier.padding(top = 6.dp))
                }
            }
            item {
                Spacer(Modifier.height(14.dp))
                Text("Masih bingung? Kirim pertanyaan lewat halaman Rawatin di Play Store. Dijawab maksimal 2 hari kerja", color = g.teksLembut)
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
fun LayarPrivasi(nav: Navigator) {
    val g = LocalGaya.current
    val bagian = listOf(
        "Data yang kami simpan" to "Nama panggilan, data barang, jadwal, catatan perawatan, dokumen, kerusakan, dan foto yang kamu masukkan sendiri. Nggak ada email, nomor HP, atau akun.",
        "Buat apa" to "Cuma buat menjalankan Rawatin: menyimpan catatanmu, menghitung jadwal, dan mengirim pengingat. Data nggak dijual, nggak dipakai buat iklan.",
        "Di mana disimpan" to "Hanya di HP kamu. Rawatin tidak punya server dan tidak meminta izin internet, jadi data tidak bisa terkirim ke mana pun.",
        "Pihak lain" to "Tidak ada. Pengingat dibuat langsung oleh HP kamu, tanpa layanan luar. File cadangan baru keluar dari HP kalau kamu sendiri yang memindahkannya.",
        "Hak kamu" to "Kamu bisa melihat, mengubah, mencadangkan, mengekspor (CSV), dan menghapus semua data kapan saja dari Pengaturan. Penghapusan langsung berlaku.",
        "Dasar hukum" to "Mengikuti UU No. 27 Tahun 2022 tentang Pelindungan Data Pribadi.",
    )
    Column(Modifier.fillMaxSize()) {
        Atas(nav, "Kebijakan privasi")
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Text("Versi singkat & jujur, tanpa bahasa ribet.", color = g.teksLembut)
            bagian.forEach { (j, isi) ->
                SubJudul(j)
                Text(isi, color = g.teks, style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
