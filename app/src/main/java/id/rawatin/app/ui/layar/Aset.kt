package id.rawatin.app.ui.layar

import androidx.compose.foundation.shape.RoundedCornerShape
import id.rawatin.app.ui.TerakhirRutin
import id.rawatin.app.ui.Ukuran
import id.rawatin.app.ui.Aksi
import id.rawatin.app.ui.BarisAksi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import id.rawatin.app.ui.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import id.rawatin.app.domain.Jadwal
import id.rawatin.app.domain.Kategoris
import id.rawatin.app.domain.TemplateJadwal
import id.rawatin.app.domain.JenisDokumen
import id.rawatin.app.domain.Nopol
import id.rawatin.app.domain.PajakKendaraan
import id.rawatin.app.ui.BarisInfo
import id.rawatin.app.ui.BarisTombol
import id.rawatin.app.ui.Bentuk
import id.rawatin.app.ui.BentukKecil
import id.rawatin.app.ui.Chip
import id.rawatin.app.ui.FlowRow3
import id.rawatin.app.ui.Isian
import id.rawatin.app.ui.IsianTanggal
import id.rawatin.app.ui.KartuBrutal
import id.rawatin.app.ui.Kosong
import id.rawatin.app.ui.KotakIkon
import id.rawatin.app.ui.ikonKategori
import androidx.compose.material3.Icon
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import id.rawatin.app.ui.Layar
import id.rawatin.app.ui.LembarCatat
import id.rawatin.app.ui.LembarDokumen
import id.rawatin.app.ui.LembarJadwal
import id.rawatin.app.ui.LembarKm
import id.rawatin.app.ui.KartuRutin
import id.rawatin.app.ui.LembarCekBulanan
import id.rawatin.app.ui.statusRutin
import id.rawatin.app.domain.Rutin
import id.rawatin.app.ui.LembarLaporRusak
import id.rawatin.app.ui.LembarLepas
import id.rawatin.app.ui.LembarRusakDetail
import id.rawatin.app.ui.LembarStatus
import id.rawatin.app.ui.LembarTugas
import id.rawatin.app.ui.Lencana
import id.rawatin.app.ui.Navigator
import id.rawatin.app.ui.PesanGalat
import id.rawatin.app.ui.PilihFoto
import id.rawatin.app.ui.Stiker
import id.rawatin.app.ui.SubJudul
import id.rawatin.app.ui.TombolBrutal
import id.rawatin.app.ui.TombolGaris
import id.rawatin.app.ui.ingatGambar
import id.rawatin.app.ui.labelRusak
import id.rawatin.app.ui.theme.LocalGaya
import id.rawatin.app.ui.theme.Warna
import id.rawatin.app.ui.warnaDue
import id.rawatin.app.ui.warnaRusak
import kotlinx.coroutines.launch
import id.rawatin.app.domain.bacaExtra
import id.rawatin.app.domain.tulisExtra

fun warnaKategori(key: String): Color = id.rawatin.app.ui.warnaKategoriIkon(key)

fun labelStatus(s: String) = when (s) {
    StatusAset.AKTIF -> "Aktif"
    StatusAset.DIPERBAIKI -> "Diperbaiki"
    StatusAset.DISIMPAN -> "Disimpan"
    StatusAset.DIPINJAMKAN -> "Dipinjamkan"
    else -> "Dilepas"
}

/** Bilah atas dengan tombol kembali. */
@Composable
fun Atas(nav: Navigator, judul: String, aksi: (@Composable () -> Unit)? = null) {
    val g = LocalGaya.current
    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(Ukuran.tombol).clip(CircleShape).background(g.kartu).clickable { nav.kembali() },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali", tint = g.teks, modifier = Modifier.size(22.dp)) }
        Spacer(Modifier.width(12.dp))
        Text(judul, style = MaterialTheme.typography.titleLarge, color = g.teks, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        aksi?.invoke()
    }
}

// ---------------------------------------------------------------------------
// Daftar barang
// ---------------------------------------------------------------------------

@Composable
fun LayarDaftarAset(app: RawatinApp, nav: Navigator) {
    val g = LocalGaya.current
    val aset by app.db.assets().watchActive().collectAsState(initial = emptyList())
    val lokasi by app.db.locations().watchAll().collectAsState(initial = emptyList())
    val tugas by app.db.tasks().watchOpen().collectAsState(initial = emptyList())
    var cari by remember { mutableStateOf("") }
    var kat by remember { mutableStateOf<String?>(null) }
    val petaLokasi = lokasi.associateBy { it.id }
    val today = Fmt.hariIni()
    val tampil = aset.filter { a ->
        (kat == null || a.categoryKey == kat) &&
            (cari.isBlank() || listOf(a.name, a.brand, a.model, a.serial, a.extraJson, petaLokasi[a.locationId]?.name ?: "").any { it.contains(cari, true) })
    }

    LazyVerticalGrid(
        GridCells.Fixed(2), Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(span = { GridItemSpan(2) }) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Barangku", style = MaterialTheme.typography.displaySmall, color = g.teks, modifier = Modifier.weight(1f))
                    TombolBrutal("Tambah", Modifier.width(120.dp), warna = Warna.Lime, ikon = Icons.Rounded.Add) { nav.ke(Layar.AsetBaru()) }
                }
                Isian("Cari nama, merek, nomor polisi…", cari, { cari = it })
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                    item { Chip("Semua", kat == null, Warna.Lime, jumlah = aset.size) { kat = null } }
                    items(Kategoris.semua) { k ->
                        val n = aset.count { it.categoryKey == k.key }
                        if (n > 0) Chip(k.nama, kat == k.key, warnaKategori(k.key), ikon = ikonKategori(k.key), jumlah = n) { kat = k.key }
                    }
                }
            }
        }
        if (aset.isEmpty()) item(span = { GridItemSpan(2) }) {
            Kosong(Icons.Rounded.Inventory2, "Masih kosong nih", "Mulai dari barang yang paling sering bikin pusing: motor, AC, atau laptop.", aksi = "Tambah barang") { nav.ke(Layar.AsetBaru()) }
        } else if (tampil.isEmpty()) item(span = { GridItemSpan(2) }) {
            Kosong(Icons.Rounded.SearchOff, "Nggak ketemu", "Coba kata kunci lain.")
        }
        items(tampil, key = { it.id }) { a ->
            val k = Kategoris.cari(a.categoryKey)
            val img = ingatGambar(a.photoPath, 300)
            val terdekat = tugas.filter { it.assetId == a.id }.minByOrNull { it.dueDay }
            val wk = warnaKategori(a.categoryKey)
            KartuBrutal(padding = PaddingValues(10.dp), onClick = { nav.ke(Layar.AsetDetail(a.id)) }) {
                Box(Modifier.fillMaxWidth().aspectRatio(if (img != null) 1.4f else 2.2f).clip(BentukKecil).background(wk.copy(alpha = if (g.gelap) 0.12f else 0.18f)), contentAlignment = Alignment.Center) {
                    if (img != null) Image(img, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    else Icon(ikonKategori(a.categoryKey), null, tint = g.aksen(wk), modifier = Modifier.size(32.dp))
                    if (a.status != StatusAset.AKTIF) Stiker(labelStatus(a.status), Warna.Kuning, Modifier.align(Alignment.TopStart).padding(6.dp))
                }
                Spacer(Modifier.height(10.dp))
                Text(a.name, style = MaterialTheme.typography.titleMedium, color = g.teks, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOf(bacaExtra(a.extraJson)[Kategoris.KUNCI_NOPOL] ?: a.brand, petaLokasi[a.locationId]?.name ?: "").filter { it.isNotBlank() }.joinToString(" • ").ifBlank { k.nama },
                    style = MaterialTheme.typography.labelMedium, color = g.teksLembut, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                if (terdekat != null) Lencana("${terdekat.title.take(12)} • ${Fmt.relatif(terdekat.dueDay)}", warnaDue(terdekat.dueDay - today))
                else Lencana("aman", Warna.Mint, ikon = Icons.Rounded.CheckCircle)
            }
        }
        item(span = { GridItemSpan(2) }) {
            Column {
                Spacer(Modifier.height(8.dp))
                TombolGaris("Lihat arsip (barang yang udah dilepas)", Modifier.fillMaxWidth(), ikon = Icons.Rounded.Archive) { nav.ke(Layar.Arsip) }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Form tambah / ubah barang
// ---------------------------------------------------------------------------


@Composable
fun LayarAsetForm(app: RawatinApp, nav: Navigator, asetId: String?, kategoriAwal: String?) {
    val g = LocalGaya.current
    val scope = rememberCoroutineScope()
    val lokasi by app.db.locations().watchAll().collectAsState(initial = emptyList())
    var lama by remember { mutableStateOf<Asset?>(null) }
    var siap by remember { mutableStateOf(asetId == null) }

    var kat by remember { mutableStateOf(kategoriAwal) }
    var nama by remember { mutableStateOf("") }
    var merek by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var seri by remember { mutableStateOf("") }
    var lokasiId by remember { mutableStateOf<String?>(null) }
    var pic by remember { mutableStateOf("") }
    var tglBeli by remember { mutableStateOf<Long?>(null) }
    var harga by remember { mutableStateOf("") }
    var toko by remember { mutableStateOf("") }
    var garansi by remember { mutableStateOf<Long?>(null) }
    var kondisi by remember { mutableStateOf("Baik") }
    var catatan by remember { mutableStateOf("") }
    var foto by remember { mutableStateOf<String?>(null) }
    val extra = remember { mutableStateMapOf<String, String>() }
    val jadwalDipilih = remember { mutableStateListOf<TemplateJadwal>() }
    var terakhirServis by remember { mutableStateOf<Long?>(null) }
    var km by remember { mutableStateOf("") }
    var lokasiBaru by remember { mutableStateOf("") }
    var galat by remember { mutableStateOf<String?>(null) }
    val pilih = remember { mutableStateMapOf<String, String>() }
    var nopol by remember { mutableStateOf("") }
    var pajak by remember { mutableStateOf<Long?>(null) }
    var stnk by remember { mutableStateOf<Long?>(null) }
    var biayaPajak by remember { mutableStateOf("") }

    LaunchedEffect(asetId) {
        if (asetId != null) {
            app.db.assets().get(asetId)?.let { a ->
                lama = a; kat = a.categoryKey; nama = a.name; merek = a.brand; model = a.model; seri = a.serial
                lokasiId = a.locationId; pic = a.picName; tglBeli = a.purchaseDay; harga = a.purchasePrice?.toString() ?: ""
                toko = a.store; garansi = a.warrantyUntilDay; kondisi = a.condition; catatan = a.notes; foto = a.photoPath
                extra.putAll(bacaExtra(a.extraJson))
                nopol = extra.remove(Kategoris.KUNCI_NOPOL) ?: ""
                Kategoris.cari(a.categoryKey).let { kc -> val pv = kc.pilihanDari(extra); kc.varian.forEach { extra.remove(it.label) }; pilih.putAll(pv) }
                val dok = app.db.documents().all().filter { it.assetId == a.id && it.replacedById == null }
                dok.firstOrNull { it.type == JenisDokumen.PAJAK }?.let { pajak = it.validUntilDay; biayaPajak = it.cost?.toString() ?: "" }
                dok.firstOrNull { it.type == JenisDokumen.STNK }?.let { stnk = it.validUntilDay }
            }
            siap = true
        }
    }

    Column(Modifier.fillMaxSize()) {
        Atas(nav, if (asetId == null) "Tambah barang" else "Ubah barang")
        if (!siap) return@Column
        val k = kat
        if (k == null) {
            // Langkah 1: pilih kategori
            LazyVerticalGrid(GridCells.Fixed(2), contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item(span = { GridItemSpan(2) }) {
                    Text("Barangnya jenis apa?", style = MaterialTheme.typography.headlineMedium, color = g.teks, modifier = Modifier.padding(bottom = 10.dp))
                }
                items(Kategoris.semua) { c ->
                    KartuBrutal(onClick = {
                        kat = c.key
                        pilih.clear(); pilih.putAll(c.pilihanAwal())
                        jadwalDipilih.clear(); jadwalDipilih.addAll(c.jadwalUntuk(pilih.toMap()).filter { it.dipilihAwal })
                    }) {
                        KotakIkon(ikonKategori(c.key), warnaKategori(c.key))
                        Spacer(Modifier.height(10.dp))
                        Text(c.nama, style = MaterialTheme.typography.titleMedium, color = g.teks)
                        Text(if (c.jadwal.isEmpty()) "jadwal bebas" else "${c.jadwal.size} jadwal siap pakai", style = MaterialTheme.typography.labelMedium, color = g.teksLembut)
                    }
                }
            }
            return@Column
        }
        val c = Kategoris.cari(k)
        LaunchedEffect(k) {
            if (asetId == null && pilih.isEmpty()) pilih.putAll(c.pilihanAwal())
            if (asetId == null && jadwalDipilih.isEmpty()) jadwalDipilih.addAll(c.jadwalUntuk(pilih.toMap()).filter { it.dipilihAwal })
        }
        Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                KotakIkon(ikonKategori(k), warnaKategori(k))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(c.nama, style = MaterialTheme.typography.titleLarge, color = g.teks)
                    if (asetId == null) Text("Ganti kategori", color = g.aksen(Warna.Lime), style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable { kat = null })
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Yang wajib cuma nama. Sisanya bisa nyusul", color = g.teksLembut, style = MaterialTheme.typography.bodyMedium)
            Isian("Nama barang *", nama, { nama = it }, petunjuk = when (k) { "MOTOR" -> "Vario Merah"; "GAWAI" -> "Laptop Kerja"; "RUMAH" -> "Rumah Utama"; else -> "kasih nama yang gampang diinget" })
            c.varian.filter { it.tampil(pilih) }.forEach { v ->
                Text(v.label, style = MaterialTheme.typography.titleMedium, color = g.teks, modifier = Modifier.padding(top = 14.dp))
                FlowRow3 {
                    v.pilihan.forEach { p ->
                        Chip(p, pilih[v.label] == p, warnaKategori(k)) {
                            pilih[v.label] = p
                            // dimensi yang tadinya tersembunyi (mis. transmisi) dapat nilai awal lagi
                            c.varian.forEach { d -> if (d.label !in pilih) pilih[d.label] = d.pilihan.first() }
                            val bersih = c.bersihkan(pilih.toMap()); pilih.clear(); pilih.putAll(bersih)
                            if (asetId == null) { jadwalDipilih.clear(); jadwalDipilih.addAll(c.jadwalUntuk(bersih).filter { it.dipilihAwal }) }
                        }
                    }
                }
                if (v.ket.isNotBlank()) Text(v.ket, color = g.teksLembut, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 2.dp, bottom = 4.dp))
            }
            if (c.kendaraan) {
                Isian("Nomor polisi", nopol, { nopol = it.uppercase() }, petunjuk = "B 1234 XYZ")
                if (nopol.isNotBlank()) {
                    val w = Nopol.wilayah(nopol)
                    Text(
                        if (!Nopol.sah(nopol)) "Format nopol belum pas, contoh: B 1234 XYZ"
                        else "${Nopol.rapikan(nopol)}" + (w?.let { " • wilayah $it" } ?: ""),
                        color = if (Nopol.sah(nopol)) g.teksLembut else Warna.Oranye, style = MaterialTheme.typography.labelMedium,
                    )
                }
                SubJudul("Pajak & STNK")
                Text("Lihat tanggalnya di lembar STNK. Pajak tahunan jatuh tempo di tanggal & bulan yang sama tiap tahun.", color = g.teksLembut, style = MaterialTheme.typography.bodyMedium)
                IsianTanggal("STNK berlaku sampai (5 tahunan)", stnk, { s ->
                    stnk = s
                    if (s != null && pajak == null) pajak = PajakKendaraan.pajakBerikut(s, Fmt.hariIni())
                })
                IsianTanggal("Pajak tahunan berikutnya", pajak, { pajak = it })
                if (pajak != null && stnk != null) Text("Diisi otomatis dari tanggal STNK, boleh diganti.", color = g.teksLembut, style = MaterialTheme.typography.labelMedium)
                Isian("Biaya pajak tahunan (Rp, opsional)", biayaPajak, { biayaPajak = it.filter(Char::isDigit) }, angka = true)
            }
            PilihFoto(foto, { foto = it }, "Foto barang")

            SubJudul("Lokasi")
            FlowRow3 {
                Chip("Belum diatur", lokasiId == null, Warna.Lime) { lokasiId = null }
                lokasi.forEach { l -> Chip(l.name, lokasiId == l.id, Warna.Lime) { lokasiId = l.id } }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Isian("Lokasi baru", lokasiBaru, { lokasiBaru = it }, Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                TombolBrutal("+", Modifier.width(64.dp), warna = Warna.Lime, aktif = lokasiBaru.isNotBlank()) {
                    scope.launch {
                        val induk = lokasi.firstOrNull { it.parentId == null }?.id
                        lokasiId = app.repo.tambahLokasi(lokasiBaru, induk).id; lokasiBaru = ""
                    }
                }
            }

            SubJudul("Detail")
            Isian("Merek", merek, { merek = it })
            Isian("Model / tipe", model, { model = it })
            Isian("Nomor seri", seri, { seri = it })
            c.isian.forEach { f -> Isian(f, extra[f] ?: "", { extra[f] = it }) }
            Isian("Penanggung jawab", pic, { pic = it }, petunjuk = "kosong = kamu")
            Text("Kondisi", style = MaterialTheme.typography.titleMedium, color = g.teks)
            FlowRow3 { listOf("Baik", "Cukup", "Kurang", "Rusak").forEach { Chip(it, kondisi == it, Warna.Mint) { kondisi = it } } }

            SubJudul("Pembelian")
            IsianTanggal("Tanggal beli", tglBeli, { tglBeli = it })
            Isian("Harga beli (Rp)", harga, { harga = it.filter(Char::isDigit) }, angka = true)
            Isian("Toko", toko, { toko = it })
            if (asetId == null) IsianTanggal("Garansi sampai", garansi, { garansi = it })
            Isian("Catatan", catatan, { catatan = it }, baris = 2)

            if (asetId == null) {
                val daftar = c.jadwalUntuk(pilih.toMap())
                SubJudul(if (c.kendaraan) "Suku cadang & perawatan" else "Jadwal perawatan", aksi = if (daftar.isEmpty()) null else if (jadwalDipilih.size == daftar.size) "Kosongkan" else "Pilih semua") {
                    if (jadwalDipilih.size == daftar.size) jadwalDipilih.clear() else { jadwalDipilih.clear(); jadwalDipilih.addAll(daftar) }
                }
                if (daftar.isEmpty()) Text(
                    if (c.varian.any { it.label !in pilih && it.tampil(pilih) }) "Pilih ${c.varian.first { it.label !in pilih }.label.lowercase()} dulu, nanti daftar perawatannya muncul."
                    else "Belum ada jadwal bawaan buat ini. Tambah sendiri nanti dari halaman barang.",
                    color = g.teksLembut,
                )
                else Text("${jadwalDipilih.size} dari ${daftar.size} dipilih. Mana yang duluan (waktu atau km), itu yang dipakai.", color = g.teksLembut, style = MaterialTheme.typography.bodyMedium)
                daftar.groupBy { it.grup }.forEach { (grup, isi) ->
                    Text(grup.uppercase(), style = MaterialTheme.typography.labelMedium, color = g.aksen(warnaKategori(k)), modifier = Modifier.padding(top = 14.dp, bottom = 2.dp))
                    KartuBrutal(padding = PaddingValues(vertical = 4.dp)) {
                        isi.forEach { t ->
                            Row(Modifier.fillMaxWidth().clickable { if (t in jadwalDipilih) jadwalDipilih.remove(t) else jadwalDipilih.add(t) }.padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(t in jadwalDipilih, { if (it) jadwalDipilih.add(t) else jadwalDipilih.remove(t) })
                                Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
                                    Text(t.judul, style = MaterialTheme.typography.titleMedium, color = g.teks)
                                    Text(listOfNotNull(t.tiapKm?.let { "${Fmt.angka(it.toLong())} km" }, t.tiapHari?.let { hariKeTeks(it) }).joinToString(" / "), color = g.aksen(Warna.Lime), style = MaterialTheme.typography.labelMedium)
                                    if (t.ket.isNotBlank()) Text(t.ket, color = g.teksLembut, style = MaterialTheme.typography.bodyMedium)
                                }
                                if (t.saran) Lencana("saran", Color.LightGray)
                            }
                        }
                    }
                }
                if (daftar.isNotEmpty()) Text(
                    "Patokan umum dari jadwal servis bengkel resmi & media otomotif. Kalau beda, ikutin buku manual barangmu. \"saran\" = belum ada angka resmi.",
                    color = g.teksLembut, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 10.dp),
                )
                if (jadwalDipilih.isNotEmpty()) {
                    IsianTanggal("Terakhir diservis kapan?", terakhirServis, { terakhirServis = it })
                    Text("Kosong = mulai dihitung dari hari ini. Tiap suku cadang bisa diubah nanti di tab Jadwal.", color = g.teksLembut, style = MaterialTheme.typography.labelMedium)
                }
                if (c.pakaiKm) Isian("Kilometer sekarang", km, { km = it.filter(Char::isDigit) }, angka = true)
            }
            PesanGalat(galat)
            Spacer(Modifier.height(12.dp))
            TombolBrutal(if (asetId == null) "Simpan barang" else "Simpan perubahan", aktif = nama.isNotBlank()) {
                scope.launch {
                    runCatching {
                        val dasar = lama ?: Asset(householdId = "", name = nama, categoryKey = k)
                        val a = dasar.copy(
                            name = nama.trim(), categoryKey = k, brand = merek.trim(), model = model.trim(), serial = seri.trim(),
                            locationId = lokasiId, picName = pic.trim(), purchaseDay = tglBeli, purchasePrice = harga.toLongOrNull(),
                            store = toko.trim(), warrantyUntilDay = garansi, condition = kondisi, notes = catatan.trim(),
                            extraJson = tulisExtra(extra + listOfNotNull(
                                nopol.takeIf { it.isNotBlank() }?.let { Kategoris.KUNCI_NOPOL to Nopol.rapikan(it) },
                            ) + c.bersihkan(pilih.toMap())), photoPath = foto,
                        )
                        if (lama == null) app.repo.simpanAsetBaru(a, jadwalDipilih.toList(), terakhirServis, km.toLongOrNull())
                        else app.repo.ubahAset(a)
                        if (c.kendaraan && (pajak != null || stnk != null)) {
                            app.repo.simpanDokumenKendaraan(a.id, if (nopol.isBlank()) "" else Nopol.rapikan(nopol), pajak, biayaPajak.toLongOrNull(), stnk)
                        }
                        if (lama == null) nav.ganti(Layar.AsetDetail(a.id)) else nav.kembali()
                    }.onFailure { galat = it.message }
                }
            }
            Spacer(Modifier.height(10.dp))
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

fun hariKeTeks(h: Int): String = when {
    h % 365 == 0 -> "${h / 365} tahun"
    h % 30 == 0 -> "${h / 30} bulan"
    h % 7 == 0 -> "${h / 7} minggu"
    else -> "$h hari"
}

// ---------------------------------------------------------------------------
// Detail barang
// ---------------------------------------------------------------------------

@Composable
fun LayarAsetDetail(app: RawatinApp, nav: Navigator, id: String) {
    val g = LocalGaya.current
    val scope = rememberCoroutineScope()
    val a by app.db.assets().watch(id).collectAsState(initial = null)
    val jadwal by app.db.schedules().watchFor(id).collectAsState(initial = emptyList())
    val tugas by app.db.tasks().watchFor(id).collectAsState(initial = emptyList())
    val log by app.db.logs().watchFor(id).collectAsState(initial = emptyList())
    val dok by app.db.documents().watchFor(id).collectAsState(initial = emptyList())
    val rusak by app.db.damages().watchFor(id).collectAsState(initial = emptyList())
    val meter by app.db.meters().watchFor(id).collectAsState(initial = emptyList())
    val lokasi by app.db.locations().watchAll().collectAsState(initial = emptyList())
    var tab by remember { mutableStateOf("Ringkas") }
    var lembar by remember { mutableStateOf<String?>(null) }
    var tugasDibuka by remember { mutableStateOf<Task?>(null) }
    var jadwalDibuka by remember { mutableStateOf<Schedule?>(null) }
    var logDibuka by remember { mutableStateOf<MaintenanceLog?>(null) }
    var dokDibuka by remember { mutableStateOf<Pair<Document, Boolean>?>(null) }
    var rusakDibuka by remember { mutableStateOf<DamageReport?>(null) }
    var konfirmHapus by remember { mutableStateOf(false) }
    var pesan by remember { mutableStateOf<String?>(null) }
    val jatuhTempo = remember { mutableStateMapOf<String, Long?>() }
    LaunchedEffect(jadwal, meter) { jadwal.forEach { jatuhTempo[it.id] = app.repo.jatuhTempo(it) } }

    val aset = a ?: run { Column(Modifier.fillMaxSize()) { Atas(nav, "") }; return }
    val k = Kategoris.cari(aset.categoryKey)
    val warna = warnaKategori(aset.categoryKey)
    val img = ingatGambar(aset.photoPath, 1000)
    val kmKini = meter.firstOrNull()?.value
    val totalBiaya = log.sumOf { it.cost }
    val today = Fmt.hariIni()
    val dilepas = aset.status == StatusAset.DILEPAS

    LazyColumn(Modifier.fillMaxSize()) {
        item { Atas(nav, "") { if (!dilepas) TombolGaris("Ubah", ikon = Icons.Rounded.Edit) { nav.ke(Layar.AsetUbah(aset.id)) } } }
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                KartuBrutal(padding = PaddingValues(0.dp)) {
                    // Foto asli tampil lebar; tanpa foto cukup ikon kecil di samping nama (tidak ada kotak kosong besar).
                    if (img != null) Image(img, null, Modifier.fillMaxWidth().height(190.dp), contentScale = ContentScale.Crop)
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (img == null) {
                                KotakIkon(ikonKategori(k.key), warna, Ukuran.ikonBesar)
                                Spacer(Modifier.width(14.dp))
                            }
                            Column(Modifier.weight(1f)) {
                                Text(aset.name, style = MaterialTheme.typography.headlineSmall, color = g.teks, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                val varianAset = k.varianDari(bacaExtra(aset.extraJson))
                                Text(
                                    listOfNotNull(k.nama, varianAset, listOf(aset.brand, aset.model).filter { it.isNotBlank() }.joinToString(" ").ifBlank { null }).joinToString(" • "),
                                    style = MaterialTheme.typography.bodyMedium, color = g.teksLembut, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        bacaExtra(aset.extraJson)[Kategoris.KUNCI_NOPOL]?.let { np ->
                            Spacer(Modifier.height(12.dp))
                            Text(np, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp, color = Color.White,
                                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Warna.Tinta).border(1.5.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.clip(CircleShape).clickable(enabled = !dilepas) { lembar = "status" }) { Lencana(labelStatus(aset.status), Warna.Lime, ikon = Icons.Rounded.ExpandMore) }
                            Lencana(Fmt.rupiah(totalBiaya), Warna.Mint, ikon = Icons.Rounded.Payments)
                            if (kmKini != null) Lencana("${Fmt.angka(kmKini)} km", Warna.Biru, ikon = Icons.Rounded.Speed)
                        }
                    }
                }
                if (dilepas) {
                    Spacer(Modifier.height(8.dp))
                    KartuBrutal(warna = Warna.Oranye, bayangan = 3.dp) {
                        Text("${aset.disposeReason} pada ${Fmt.tanggal(aset.disposedDay)}" + (aset.salePrice?.let { " • laku ${Fmt.rupiah(it)}" } ?: ""), color = Warna.Tinta)
                    }
                } else {
                    Spacer(Modifier.height(12.dp))
                    BarisAksi(listOfNotNull(
                        Aksi(Icons.Rounded.Build, "Catat", Warna.Lime) { lembar = "catat" },
                        if (k.pakaiKm) Aksi(Icons.Rounded.Speed, "Km", Warna.Biru) { lembar = "km" } else null,
                        Aksi(Icons.Rounded.ReportProblem, "Rusak", Warna.Oranye) { lembar = "rusak" },
                        Aksi(Icons.Rounded.Description, "Dokumen", Warna.Kuning) { lembar = "dok" },
                    ))
                }
            }
            // Tab bisa digeser sampai tepi layar (tidak terpotong di dalam padding).
            LazyRow(
                Modifier.padding(top = 16.dp, bottom = 8.dp),
                contentPadding = PaddingValues(horizontal = Ukuran.tepi),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(listOf("Ringkas", "Jadwal", "Riwayat", "Dokumen", "Rusak")) { t ->
                    val n = when (t) { "Jadwal" -> jadwal.size; "Riwayat" -> log.size; "Dokumen" -> dok.size; "Rusak" -> rusak.size; else -> 0 }
                    Chip(t, tab == t, Warna.Lime, jumlah = n) { tab = t }
                }
            }
        }
        when (tab) {
            "Ringkas" -> item {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    if (k.pakaiKm && aset.status != StatusAset.DILEPAS) {
                        SubJudul("Rutin")
                        val s = remember(aset, meter, log) { TerakhirRutin(meter, log).status(aset) }
                        KartuRutin(aset, s, tampilNama = false, onKm = { lembar = "km" }, onCek = { lembar = "cek" })
                    }
                    val terbuka = tugas.filter { it.status == "TERBUKA" }
                    if (terbuka.isNotEmpty()) {
                        SubJudul("Tugas terbuka")
                        terbuka.forEach { t -> KartuTugas(t, aset) { tugasDibuka = t } }
                    }
                    SubJudul("Info")
                    KartuBrutal(bayangan = 3.dp) {
                        BarisInfo("Lokasi", lokasi.firstOrNull { it.id == aset.locationId }?.name ?: "-")
                        BarisInfo("Penanggung jawab", aset.picName.ifBlank { "-" })
                        BarisInfo("Kondisi", aset.condition)
                        if (aset.serial.isNotBlank()) BarisInfo("Nomor seri", aset.serial)
                        bacaExtra(aset.extraJson).forEach { (kk, v) -> BarisInfo(kk, v) }
                        BarisInfo("Tanggal beli", Fmt.tanggal(aset.purchaseDay))
                        BarisInfo("Harga beli", Fmt.rupiah(aset.purchasePrice))
                        if (aset.store.isNotBlank()) BarisInfo("Toko", aset.store)
                        aset.warrantyUntilDay?.let { BarisInfo("Garansi", "${Fmt.tanggal(it)} (${if (it >= today) Fmt.relatif(it) else "habis"})") }
                        if (aset.notes.isNotBlank()) BarisInfo("Catatan", aset.notes)
                    }
                    aset.purchasePrice?.takeIf { it > 0 }?.let { h ->
                        val p = (totalBiaya * 100 / h).toInt()
                        Spacer(Modifier.height(8.dp))
                        KartuBrutal(warna = if (p >= 50) Warna.Oranye else Warna.Mint, bayangan = 3.dp) {
                            Text("Biaya rawat = $p% dari harga beli", style = MaterialTheme.typography.titleMedium, color = Warna.Tinta)
                            Text(if (p >= 50) "Udah lumayan mahal, pertimbangin ganti baru" else "Masih hemat, lanjutkan", color = Warna.Tinta)
                        }
                    }
                    if (!dilepas) {
                        Spacer(Modifier.height(10.dp))
                        TombolGaris("Hapus (cuma buat salah input)", Modifier.fillMaxWidth(), ikon = Icons.Rounded.Delete) {
                            scope.launch { if (app.repo.bisaDihapus(aset.id)) konfirmHapus = true else pesan = "Barang ini udah punya riwayat, jadi nggak bisa dihapus. Pakai \"Lepas\" aja ya (ketuk status)." }
                        }
                        pesan?.let { Text(it, color = Warna.Merah, modifier = Modifier.padding(top = 8.dp)) }
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }
            "Jadwal" -> {
                item {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        if (!dilepas) TombolGaris("Jadwal baru", Modifier.fillMaxWidth(), Icons.Rounded.Add) { lembar = "jadwal" }
                        if (jadwal.isEmpty()) Kosong(Icons.Rounded.CalendarMonth, "Belum ada jadwal", "Tambah jadwal biar Rawatin bisa ngingetin.")
                    }
                }
                items(jadwal, key = { it.id }) { s ->
                    val due = jatuhTempo[s.id]
                    val sisaKm = Jadwal.sisaKm(s.lastDoneMeter, s.intervalKm, kmKini)
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        KartuBrutal(Modifier.padding(vertical = 5.dp), padding = PaddingValues(horizontal = 16.dp, vertical = 12.dp), onClick = { if (!dilepas) jadwalDibuka = s }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(s.title, style = MaterialTheme.typography.titleMedium, color = g.teks, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "Tiap " + listOfNotNull(s.intervalKm?.let { "${Fmt.angka(it.toLong())} km" }, s.intervalDays?.let { hariKeTeks(it) }).joinToString(" / "),
                                        style = MaterialTheme.typography.bodyMedium, color = g.teksLembut, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        listOfNotNull(
                                            s.lastDoneDay?.let { "terakhir ${Fmt.tanggal(it)}" },
                                            sisaKm?.let { if (it > 0) "sisa ${Fmt.angka(it)} km" else "lewat ${Fmt.angka(-it)} km" },
                                        ).joinToString(" • "),
                                        style = MaterialTheme.typography.labelMedium, color = if (sisaKm != null && sisaKm <= 0) g.aksen(Warna.Merah) else g.teksLembut.copy(alpha = 0.75f),
                                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                if (s.paused) Lencana("dijeda", Color.LightGray)
                                else if (due != null) Lencana(Fmt.relatif(due), warnaDue(due - today))
                                else Lencana("isi km dulu", Color.LightGray)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(14.dp)) }
            }
            "Riwayat" -> {
                if (log.isEmpty()) item { Kosong(Icons.Rounded.History, "Riwayat masih kosong", "Setiap servis yang dicatat bakal muncul di sini.") }
                else item {
                    // Ringkasan: dua angka sejajar, ukuran sama.
                    Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KartuBrutal(Modifier.weight(1f), padding = PaddingValues(14.dp)) {
                            Text("${log.size}", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = g.teks)
                            Text("catatan", style = MaterialTheme.typography.labelMedium, color = g.teksLembut)
                        }
                        KartuBrutal(Modifier.weight(1f), padding = PaddingValues(14.dp)) {
                            Text(Fmt.rupiah(totalBiaya), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = g.teks, maxLines = 1)
                            Text("total biaya", style = MaterialTheme.typography.labelMedium, color = g.teksLembut)
                        }
                    }
                }
                // Dikelompokkan per bulan biar gampang dibaca.
                log.sortedByDescending { it.day }.groupBy { java.time.LocalDate.ofEpochDay(it.day).withDayOfMonth(1) }.forEach { (bln, isi) ->
                    item(key = "b$bln") {
                        Text(
                            bln.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy", Fmt.lokal())).uppercase(),
                            style = MaterialTheme.typography.labelMedium, color = g.teksLembut,
                            modifier = Modifier.padding(start = 24.dp, end = 20.dp, top = 18.dp, bottom = 4.dp),
                        )
                    }
                    items(isi, key = { it.id }) { l -> Box(Modifier.padding(horizontal = 16.dp)) { ItemLog(l) { if (!dilepas) logDibuka = l } } }
                }
                val dilewati = tugas.filter { it.status == "DILEWATI" }
                if (dilewati.isNotEmpty()) {
                    item { SubJudul("Dilewati", Modifier.padding(horizontal = 16.dp)) }
                    items(dilewati, key = { "s" + it.id }) { t ->
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            KartuBrutal(Modifier.padding(vertical = 5.dp), warna = g.kartu2, padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
                                Text(t.title, style = MaterialTheme.typography.titleMedium, color = g.teksLembut, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${Fmt.tanggal(t.dueDay)} • ${t.skipReason}", style = MaterialTheme.typography.labelMedium, color = g.teksLembut, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(14.dp)) }
            }
            "Dokumen" -> {
                item {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        if (!dilepas) TombolGaris("Tambah dokumen", Modifier.fillMaxWidth(), Icons.Rounded.Add) { lembar = "dok" }
                        if (dok.isEmpty()) Kosong(Icons.Rounded.Description, "Belum ada dokumen", "Garansi, pajak, STNK, asuransi, PBB — simpan di sini biar nggak lupa.")
                    }
                }
                items(dok, key = { it.id }) { d -> Box(Modifier.padding(horizontal = 16.dp)) { ItemDokumen(d, null) { if (!dilepas) dokDibuka = d to false } } }
                item { Spacer(Modifier.height(14.dp)) }
            }
            "Rusak" -> {
                item {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        if (!dilepas) TombolGaris("Lapor kerusakan", Modifier.fillMaxWidth(), Icons.Rounded.Add) { lembar = "rusak" }
                        if (rusak.isEmpty()) Kosong(Icons.Rounded.Verified, "Belum pernah rusak", "Semoga awet terus ya!")
                    }
                }
                items(rusak, key = { it.id }) { d -> Box(Modifier.padding(horizontal = 16.dp)) { ItemRusak(d, null) { rusakDibuka = d } } }
                item { Spacer(Modifier.height(14.dp)) }
            }
        }
    }

    when (lembar) {
        "catat" -> LembarCatat(app, aset) { lembar = null }
        "km" -> LembarKm(app, aset, kmKini) { lembar = null }
        "cek" -> LembarCekBulanan(app, aset, kmKini) { lembar = null }
        "rusak" -> LembarLaporRusak(app, aset, emptyList()) { lembar = null }
        "dok" -> LembarDokumen(app, aset) { lembar = null }
        "jadwal" -> LembarJadwal(app, aset) { lembar = null }
        "status" -> LembarStatus(app, aset, onTutup = { lembar = null }, onLepas = { lembar = "lepas" })
        "lepas" -> LembarLepas(app, aset) { lembar = null }
    }
    tugasDibuka?.let { LembarTugas(app, it) { tugasDibuka = null } }
    jadwalDibuka?.let { LembarJadwal(app, aset, it) { jadwalDibuka = null } }
    logDibuka?.let { LembarCatat(app, aset, it) { logDibuka = null } }
    dokDibuka?.let { (d, perpanjang) ->
        if (perpanjang) LembarDokumen(app, aset, d, true) { dokDibuka = null }
        else LembarDokumenAksi(app, aset, d, onTutup = { dokDibuka = null }, onPerpanjang = { dokDibuka = d to true })
    }
    rusakDibuka?.let { LembarRusakDetail(app, it, aset) { rusakDibuka = null } }
    if (konfirmHapus) AlertDialog(
        onDismissRequest = { konfirmHapus = false },
        title = { Text("Hapus ${aset.name}?") },
        text = { Text("Barang ini belum punya riwayat, jadi aman dihapus. Nggak bisa dibatalin ya.") },
        confirmButton = { TextButton(onClick = { scope.launch { app.repo.hapusAset(aset.id); konfirmHapus = false; nav.kembali() } }) { Text("Hapus") } },
        dismissButton = { TextButton(onClick = { konfirmHapus = false }) { Text("Batal") } },
    )
}

@Composable
private fun AksiDetail(ikon: androidx.compose.ui.graphics.vector.ImageVector, label: String, warna: Color, modifier: Modifier, onClick: () -> Unit) {
    val g = LocalGaya.current
    KartuBrutal(modifier, padding = PaddingValues(vertical = 12.dp), onClick = onClick) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            KotakIkon(ikon, warna, 38.dp)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = g.teks)
        }
    }
}

/** Ringkasan isi catatan: cek bulanan jadi "5 aman • 1 masalah", catatan biasa apa adanya. */
fun ringkasCatatan(l: MaintenanceLog): String? {
    if (l.notes.isBlank()) return null
    if (l.work == Rutin.JUDUL_CEK) {
        val baris = l.notes.lines().filter { it.isNotBlank() }
        val masalah = baris.count { it.startsWith("✗") }
        return "${baris.size - masalah} aman" + if (masalah > 0) " • $masalah masalah" else ""
    }
    return l.notes.lines().firstOrNull { it.isNotBlank() }
}

@Composable
fun ItemLog(l: MaintenanceLog, namaAset: String? = null, onClick: () -> Unit) {
    val g = LocalGaya.current
    val cek = l.work == Rutin.JUDUL_CEK
    val masalah = cek && l.notes.contains("✗")
    KartuBrutal(Modifier.padding(vertical = 5.dp), padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            KotakIkon(if (cek) Icons.Rounded.FactCheck else Icons.Rounded.Build, if (masalah) Warna.Oranye else if (cek) Warna.Biru else Warna.Lime)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(l.work, style = MaterialTheme.typography.titleMedium, color = g.teks, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOfNotNull(Fmt.tanggal(l.day), namaAset, l.meter?.let { "${Fmt.angka(it)} km" }).joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium, color = g.teksLembut, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                val isi = listOfNotNull(l.vendor.ifBlank { null }, ringkasCatatan(l)).joinToString(" • ")
                if (isi.isNotBlank()) Text(
                    isi, style = MaterialTheme.typography.labelMedium, color = if (masalah) g.aksen(Warna.Oranye) else g.teksLembut.copy(alpha = 0.8f),
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            if (l.cost > 0) Text(Fmt.rupiah(l.cost), style = MaterialTheme.typography.labelLarge, color = g.teks)
            else Lencana("gratis", Color.LightGray)
        }
    }
}

@Composable
fun ItemDokumen(d: Document, namaAset: String?, onClick: () -> Unit) {
    val g = LocalGaya.current
    val sisa = d.validUntilDay - Fmt.hariIni()
    val riwayat = d.replacedById != null
    KartuBrutal(Modifier.padding(vertical = 5.dp), warna = if (riwayat) g.kartu2 else null, padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            KotakIkon(if (riwayat) Icons.Rounded.FolderOpen else Icons.Rounded.Description, if (riwayat) g.teksLembut else Warna.Biru)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(d.type + if (riwayat) " (lama)" else "", style = MaterialTheme.typography.titleMedium, color = g.teks, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(listOfNotNull(namaAset, d.number.ifBlank { null }).joinToString(" • ").ifBlank { "Dokumen" }, style = MaterialTheme.typography.bodyMedium, color = g.teksLembut, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("berlaku s.d. ${Fmt.tanggal(d.validUntilDay)}", style = MaterialTheme.typography.labelMedium, color = g.teksLembut.copy(alpha = 0.8f), maxLines = 1)
            }
            Spacer(Modifier.width(10.dp))
            if (!riwayat) Lencana(if (sisa < 0) "habis" else Fmt.relatif(d.validUntilDay), warnaDue(sisa))
        }
    }
}

@Composable
fun ItemRusak(d: DamageReport, namaAset: String?, onClick: () -> Unit) {
    val g = LocalGaya.current
    KartuBrutal(Modifier.padding(vertical = 5.dp), padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (d.status in StatusRusak.tertutup) KotakIkon(Icons.Rounded.CheckCircle, Warna.Mint) else KotakIkon(Icons.Rounded.ReportProblem, Warna.Oranye)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(d.symptom, style = MaterialTheme.typography.titleMedium, color = g.teks, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(listOfNotNull(namaAset, Fmt.tanggal(d.reportedDay), d.urgency).joinToString(" • "), style = MaterialTheme.typography.bodyMedium, color = g.teksLembut, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(10.dp))
            Lencana(labelRusak(d.status), warnaRusak(d.status))
        }
    }
}

@Composable
fun LembarDokumenAksi(app: RawatinApp, aset: Asset, d: Document, onTutup: () -> Unit, onPerpanjang: () -> Unit) {
    var ubah by remember { mutableStateOf(false) }
    if (ubah) { LembarDokumen(app, aset, d) { onTutup() }; return }
    val g = LocalGaya.current
    id.rawatin.app.ui.Lembar(d.type, onTutup) {
        val img = ingatGambar(d.photoPath, 900)
        if (img != null) Image(img, null, Modifier.fillMaxWidth().height(200.dp).clip(Bentuk), contentScale = ContentScale.Crop)
        BarisInfo("Barang", aset.name)
        BarisInfo("Nomor", d.number.ifBlank { "-" })
        BarisInfo("Berlaku", "${Fmt.tanggal(d.validFromDay)} – ${Fmt.tanggal(d.validUntilDay)}")
        BarisInfo("Biaya", Fmt.rupiah(d.cost))
        Spacer(Modifier.height(12.dp))
        if (d.replacedById == null) {
            TombolBrutal("Udah diperpanjang", warna = Warna.Lime, onClick = onPerpanjang)
            Spacer(Modifier.height(10.dp))
            TombolGaris("Ubah data", Modifier.fillMaxWidth()) { ubah = true }
        } else Text("Ini dokumen lama yang udah diperpanjang. Disimpan sebagai riwayat.", color = g.teksLembut)
    }
}
