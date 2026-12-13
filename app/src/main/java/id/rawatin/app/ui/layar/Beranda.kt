package id.rawatin.app.ui.layar

import id.rawatin.app.ui.TombolIkon
import id.rawatin.app.ui.hitungRingkasan
import id.rawatin.app.ui.Ukuran
import id.rawatin.app.ui.Aksi
import id.rawatin.app.ui.BarisAksi
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import id.rawatin.app.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.rawatin.app.RawatinApp
import id.rawatin.app.data.Asset
import id.rawatin.app.data.StatusAset
import id.rawatin.app.data.StatusRusak
import id.rawatin.app.data.Task
import id.rawatin.app.domain.Fmt
import id.rawatin.app.domain.Kategoris
import id.rawatin.app.ui.BarisTombol
import id.rawatin.app.ui.Chip
import id.rawatin.app.ui.KartuBrutal
import id.rawatin.app.ui.Kosong
import id.rawatin.app.ui.KotakIkon
import id.rawatin.app.ui.ikonKategori
import id.rawatin.app.ui.teksDi
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.vector.ImageVector
import id.rawatin.app.ui.Layar
import id.rawatin.app.ui.LembarKm
import id.rawatin.app.ui.KartuRutin
import id.rawatin.app.ui.LembarCekBulanan
import id.rawatin.app.ui.statusRutin
import id.rawatin.app.domain.Rutin
import id.rawatin.app.ui.LembarTugas
import id.rawatin.app.ui.Lencana
import id.rawatin.app.ui.Navigator
import id.rawatin.app.ui.Stiker
import id.rawatin.app.ui.SubJudul
import id.rawatin.app.ui.warnaDue
import id.rawatin.app.ui.theme.LocalGaya
import id.rawatin.app.ui.theme.Warna
import java.time.LocalDate
import java.time.LocalTime

private fun sapaan(): String = when (LocalTime.now().hour) {
    in 4..10 -> "Pagi"
    in 11..14 -> "Siang"
    in 15..17 -> "Sore"
    else -> "Malam"
}

@Composable
fun LayarBeranda(app: RawatinApp, nav: Navigator) {
    val g = LocalGaya.current
    val rumah by app.db.households().watch().collectAsState(initial = null)
    val aset by app.db.assets().watchActive().collectAsState(initial = emptyList())
    val tugas by app.db.tasks().watchOpen().collectAsState(initial = emptyList())
    val dok by app.db.documents().watchCurrent().collectAsState(initial = emptyList())
    val rusak by app.db.damages().watchAll().collectAsState(initial = emptyList())
    val log by app.db.logs().watchAll().collectAsState(initial = emptyList())
    var tugasDibuka by remember { mutableStateOf<Task?>(null) }
    var lapor by remember { mutableStateOf(false) }
    var kmUntuk by remember { mutableStateOf<Asset?>(null) }
    var pilihKm by remember { mutableStateOf(false) }
    var cekUntuk by remember { mutableStateOf<Asset?>(null) }
    val meterSemua by app.db.meters().watchAll().collectAsState(initial = emptyList())

    val today = Fmt.hariIni()
    // Semua angka ringkasan dihitung sekali per perubahan data (bukan tiap layar digambar).
    val r = remember(aset, tugas, dok, rusak, log, meterSemua, today) { hitungRingkasan(aset, tugas, dok, rusak, log, meterSemua, today) }
    val (petaAset, tugasAktif, telat, mingguIni, dokSegera, rusakBuka, biayaBulan, kendaraan, rutin, rutinTelat) = r

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(16.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("${sapaan()}, ${rumah?.ownerName ?: ""}", style = MaterialTheme.typography.headlineMedium, color = g.teks)
                    Text(Fmt.tanggal(today) + " • " + (rumah?.name ?: ""), style = MaterialTheme.typography.bodyMedium, color = g.teksLembut)
                }
                TombolIkon(Icons.Rounded.Settings, "Pengaturan", warna = g.aksen(Warna.Lime)) { nav.ke(Layar.Pengaturan) }
            }
            Spacer(Modifier.height(18.dp))
            // Kartu besar status
            val (warna, ikon, judul) = when {
                aset.isEmpty() -> Triple(Warna.Lime, Icons.Rounded.RocketLaunch, "Yuk mulai!")
                telat > 0 -> Triple(Warna.Merah, Icons.Rounded.Warning, "$telat tugas telat")
                rusakBuka > 0 -> Triple(Warna.Oranye, Icons.Rounded.Build, "$rusakBuka barang lagi rusak")
                rutinTelat > 0 -> Triple(Warna.Oranye, Icons.Rounded.Speed, "$rutinTelat rutin kendaraan belum diisi")
                mingguIni > 0 -> Triple(Warna.Kuning, Icons.Rounded.Schedule, "$mingguIni tugas minggu ini")
                dokSegera.isNotEmpty() -> Triple(Warna.Biru, Icons.Rounded.Description, "${dokSegera.size} dokumen mau habis")
                else -> Triple(Warna.Lime, Icons.Rounded.CheckCircle, "Semua aman")
            }
            val sub = when {
                aset.isEmpty() -> "Daftarin barang pertamamu, sisanya Rawatin yang ingetin."
                telat > 0 -> "Gas beresin sekarang biar nggak makin mahal."
                rusakBuka > 0 -> "Pantau perbaikannya biar cepet beres."
                rutinTelat > 0 -> "Km tiap minggu, cek tiap bulan. Biar jadwal servisnya pas."
                mingguIni > 0 -> "Santai, masih ada waktu. Cek di bawah ya."
                dokSegera.isNotEmpty() -> "Siapin perpanjangannya dari sekarang."
                else -> "Barang-barangmu lagi prima. Mantap!"
            }
            val tTinta = teksDi(warna)
            KartuBrutal(warna = warna, padding = PaddingValues(16.dp), hias = true, onClick = {
                when {
                    aset.isEmpty() -> nav.ke(Layar.AsetBaru())
                    telat == 0 && rusakBuka > 0 -> nav.ke(Layar.Rusak)
                    telat == 0 && rutinTelat > 0 -> rutin.first { (_, s) -> s.kmTelat || s.cekTelat }.let { (a, s) -> if (s.kmTelat) kmUntuk = a else cekUntuk = a }
                    telat == 0 && mingguIni == 0 && dokSegera.isNotEmpty() -> nav.ke(Layar.Dokumen)
                    else -> nav.tab(Layar.DaftarTugas)
                }
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(ikon, null, tint = tTinta, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(judul, style = MaterialTheme.typography.titleMedium, color = tTinta, modifier = Modifier.weight(1f))
                    if (aset.isNotEmpty()) Stiker("${aset.size} barang", Warna.Tinta)
                    // tanda kartu ini bisa ditekan
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = tTinta, modifier = Modifier.padding(start = 6.dp).size(22.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text(Fmt.rupiah(biayaBulan), fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp, color = tTinta, style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum"))
                Text("biaya perawatan bulan ini", style = MaterialTheme.typography.labelMedium, color = tTinta.copy(alpha = 0.7f))
                Spacer(Modifier.height(10.dp))
                Text(sub, style = MaterialTheme.typography.bodyMedium, color = tTinta)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Statistik(Icons.Rounded.Description, "${dokSegera.size}", "dokumen\n≤30 hari", Warna.Biru, Modifier.weight(1f)) { nav.ke(Layar.Dokumen) }
                Statistik(Icons.Rounded.ReportProblem, "$rusakBuka", "kerusakan\nterbuka", Warna.Oranye, Modifier.weight(1f)) { nav.ke(Layar.Rusak) }
                Statistik(Icons.Rounded.Inventory2, "${aset.size}", "barang\nterdaftar", Warna.Lime, Modifier.weight(1f)) { nav.tab(Layar.DaftarAset) }
            }
            SubJudul("Aksi cepat")
            BarisAksi(listOf(
                Aksi(Icons.Rounded.Add, "Barang", Warna.Lime) { nav.ke(Layar.AsetBaru()) },
                Aksi(Icons.Rounded.ReportProblem, "Rusak", Warna.Oranye) { nav.ke(Layar.LaporRusak()) },
                Aksi(Icons.Rounded.Speed, "Km", Warna.Biru) { if (kendaraan.size == 1) kmUntuk = kendaraan.first() else pilihKm = true },
                Aksi(Icons.Rounded.BarChart, "Laporan", Warna.Biru) { nav.ke(Layar.Laporan) },
            ))
            if (pilihKm) {
                Spacer(Modifier.height(8.dp))
                if (kendaraan.isEmpty()) Text("Belum ada motor/mobil terdaftar.", color = g.teksLembut)
                else androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    kendaraan.forEach { k -> Chip(k.name, false, Warna.Biru, ikon = ikonKategori(k.categoryKey)) { kmUntuk = k; pilihKm = false } }
                }
            }
            if (rutin.isNotEmpty()) {
                SubJudul("Rutin kendaraan")
                Text("Update km tiap minggu dan cek tiap bulan biar pengingat servisnya akurat.", style = MaterialTheme.typography.bodyMedium, color = g.teksLembut)
                Spacer(Modifier.height(6.dp))
                rutin.sortedByDescending { (_, s) -> (if (s.kmTelat) 1 else 0) + (if (s.cekTelat) 1 else 0) }.forEach { (a, s) ->
                    KartuRutin(a, s, onKm = { kmUntuk = a }, onCek = { cekUntuk = a })
                }
            }
            SubJudul("Butuh perhatian", aksi = if (tugasAktif.size > 5) "Lihat semua" else null) { nav.tab(Layar.DaftarTugas) }
        }
        if (tugasAktif.isEmpty()) item {
            Kosong(Icons.Rounded.SelfImprovement, "Nggak ada tugas", if (aset.isEmpty()) "Tambah barang dulu, nanti jadwalnya muncul di sini." else "Tugas muncul 7 hari sebelum jatuh tempo.")
        }
        items(tugasAktif.take(5), key = { it.id }) { t ->
            KartuTugas(t, petaAset[t.assetId]) { tugasDibuka = t }
        }
        if (dokSegera.isNotEmpty()) {
            item { SubJudul("Dokumen mau habis", aksi = "Semua") { nav.ke(Layar.Dokumen) } }
            items(dokSegera.take(3), key = { it.id }) { d ->
                val a = petaAset[d.assetId]
                KartuBrutal(Modifier.padding(vertical = 5.dp), bayangan = 3.dp, onClick = { a?.let { nav.ke(Layar.AsetDetail(it.id)) } }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        KotakIkon(Icons.Rounded.Description, Warna.Biru)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(d.type, style = MaterialTheme.typography.titleMedium, color = g.teks)
                            Text(a?.name ?: "", style = MaterialTheme.typography.bodyMedium, color = g.teksLembut)
                        }
                        Lencana(Fmt.relatif(d.validUntilDay), warnaDue(d.validUntilDay - today))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }

    tugasDibuka?.let { LembarTugas(app, it) { tugasDibuka = null } }
    kmUntuk?.let { k ->
        var terakhir by remember(k.id) { mutableStateOf<Long?>(null) }
        androidx.compose.runtime.LaunchedEffect(k.id) { terakhir = app.db.meters().forAsset(k.id).firstOrNull()?.value }
        LembarKm(app, k, terakhir) { kmUntuk = null }
    }
    cekUntuk?.let { k ->
        val terakhir = meterSemua.filter { it.assetId == k.id }.maxByOrNull { it.day }?.value
        LembarCekBulanan(app, k, terakhir) { cekUntuk = null }
    }
}

fun singkat(n: Long): String = when {
    n >= 1_000_000_000 -> "%.1fM".format(n / 1e9).replace(".0", "")
    n >= 1_000_000 -> "%.1fjt".format(n / 1e6).replace(".0", "")
    n >= 1_000 -> "${n / 1000}rb"
    else -> n.toString()
}

@Composable
private fun Statistik(ikon: ImageVector, angka: String, label: String, warna: Color, modifier: Modifier, onClick: () -> Unit) {
    val g = LocalGaya.current
    KartuBrutal(modifier, padding = PaddingValues(12.dp), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            KotakIkon(ikon, warna, Ukuran.ikonKecil)
            Spacer(Modifier.weight(1f))
            Text(angka, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = g.teks, maxLines = 1, style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum"))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = g.teksLembut, lineHeight = 14.sp, minLines = 2)
    }
}

@Composable
private fun AksiCepat(ikon: ImageVector, label: String, warna: Color, modifier: Modifier, onClick: () -> Unit) {
    val g = LocalGaya.current
    KartuBrutal(modifier, padding = PaddingValues(vertical = 14.dp), onClick = onClick) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            KotakIkon(ikon, warna, 40.dp)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = g.teks)
        }
    }
}

@Composable
fun KartuTugas(t: Task, a: Asset?, onClick: () -> Unit) {
    val g = LocalGaya.current
    val sisa = t.dueDay - Fmt.hariIni()
    val kat = a?.let { Kategoris.cari(it.categoryKey) }
    KartuBrutal(Modifier.padding(vertical = 5.dp), bayangan = 4.dp, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            KotakIkon(kat?.let { ikonKategori(it.key) } ?: Icons.Rounded.Build, warnaDue(sisa))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(t.title, style = MaterialTheme.typography.titleMedium, color = g.teks, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    (a?.name ?: "") + if (t.snoozeCount > 0) " • ditunda ${t.snoozeCount}x" else "",
                    style = MaterialTheme.typography.bodyMedium, color = g.teksLembut, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Lencana(Fmt.relatif(t.dueDay), warnaDue(sisa))
        }
    }
}

@Composable
fun LayarDaftarTugas(app: RawatinApp, nav: Navigator) {
    val g = LocalGaya.current
    val aset by app.db.assets().watchActive().collectAsState(initial = emptyList())
    val tugas by app.db.tasks().watchOpen().collectAsState(initial = emptyList())
    var dibuka by remember { mutableStateOf<Task?>(null) }
    var filter by remember { mutableStateOf("Semua") }
    val today = Fmt.hariIni()
    val peta = aset.associateBy { it.id }
    val semua = tugas.filter { peta[it.assetId]?.status?.let { s -> s != StatusAset.DISIMPAN } == true }
    val kelompok = listOf(
        "Telat" to semua.filter { it.dueDay < today },
        "Hari ini" to semua.filter { it.dueDay == today },
        "Minggu ini" to semua.filter { it.dueDay in (today + 1)..(today + 7) },
        "Nanti" to semua.filter { it.dueDay > today + 7 },
    ).map { (j, l) -> j to l.filter { filter == "Semua" || peta[it.assetId]?.categoryKey == filter } }

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(16.dp)) {
        item {
            Text("Tugas", style = MaterialTheme.typography.displaySmall, color = g.teks)
            Text("${semua.size} tugas terbuka. Ketuk buat beresin, tunda, atau lewati.", style = MaterialTheme.typography.bodyMedium, color = g.teksLembut)
            Spacer(Modifier.height(12.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { Chip("Semua", filter == "Semua", Warna.Lime) { filter = "Semua" } }
                items(Kategoris.semua.filter { k -> aset.any { it.categoryKey == k.key } }) { k ->
                    Chip(k.nama, filter == k.key, Warna.Lime, ikon = ikonKategori(k.key)) { filter = k.key }
                }
            }
        }
        if (semua.isEmpty()) item { Kosong(Icons.Rounded.Celebration, "Bersih total!", "Nggak ada tugas yang nunggu. Nikmatin hari ini", tengah = true) }
        kelompok.forEach { (judul, daftar) ->
            if (daftar.isNotEmpty()) {
                item(key = judul) { SubJudul("$judul  ${daftar.size}") }
                items(daftar, key = { it.id }) { t -> KartuTugas(t, peta[t.assetId]) { dibuka = t } }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
    dibuka?.let { LembarTugas(app, it) { dibuka = null } }
}
