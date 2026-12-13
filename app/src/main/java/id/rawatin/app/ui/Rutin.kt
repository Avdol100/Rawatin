package id.rawatin.app.ui

import id.rawatin.app.ui.tepiSiber
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import id.rawatin.app.RawatinApp
import id.rawatin.app.data.Asset
import id.rawatin.app.data.DamageReport
import id.rawatin.app.data.MaintenanceLog
import id.rawatin.app.domain.Fmt
import id.rawatin.app.domain.Kategoris
import id.rawatin.app.domain.Rutin
import id.rawatin.app.domain.bacaExtra
import id.rawatin.app.ui.theme.LocalGaya
import id.rawatin.app.ui.theme.Warna
import kotlinx.coroutines.launch

/** Status rutin satu kendaraan dari data yang sudah ada. */
fun statusRutin(a: Asset, kmTerakhirHari: Long?, cekTerakhirHari: Long?): Rutin.Status =
    Rutin.status(Fmt.hariIni(), Fmt.hariDari(a.createdAt), kmTerakhirHari, cekTerakhirHari)

private fun teksUmur(umur: Long, pernah: Boolean): String = when {
    !pernah -> "belum pernah"
    umur == 0L -> "hari ini"
    umur == 1L -> "kemarin"
    else -> "$umur hari lalu"
}

/**
 * Kartu rutin satu kendaraan: tombol "Update km" (mingguan) dan "Cek bulanan".
 * Merah = sudah lewat waktunya, hijau = beres.
 */
@Composable
fun KartuRutin(
    a: Asset,
    s: Rutin.Status,
    modifier: Modifier = Modifier,
    tampilNama: Boolean = true,
    onKm: () -> Unit,
    onCek: () -> Unit,
) {
    val g = LocalGaya.current
    KartuBrutal(modifier.padding(vertical = 5.dp), padding = PaddingValues(14.dp)) {
        if (tampilNama) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                KotakIkon(ikonKategori(a.categoryKey), warnaKategoriIkon(a.categoryKey), 38.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(a.name, style = MaterialTheme.typography.titleMedium, color = g.teks)
                    bacaExtra(a.extraJson)[Kategoris.KUNCI_NOPOL]?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = g.teksLembut) }
                }
                if (!s.kmTelat && !s.cekTelat) Lencana("beres", Warna.Lime, Icons.Rounded.CheckCircle)
            }
            Spacer(Modifier.height(10.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TombolRutin(
                Icons.Rounded.Speed, "Update km", "Mingguan • " + teksUmur(s.umurKm, s.pernahKm),
                s.kmTelat, Modifier.weight(1f), onKm,
            )
            TombolRutin(
                Icons.Rounded.FactCheck, "Cek bulanan", "Bulanan • " + teksUmur(s.umurCek, s.pernahCek),
                s.cekTelat, Modifier.weight(1f), onCek,
            )
        }
    }
}

@Composable
private fun TombolRutin(ikon: ImageVector, judul: String, sub: String, telat: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val g = LocalGaya.current
    val w = if (telat) Warna.Merah else Warna.Lime
    Column(
        modifier.clip(BentukKecil).background(if (telat) g.aksen(w).copy(alpha = 0.16f) else g.tombol2)
            .tepiSiber(if (telat) g.neon(w) else g.tepiTombol, Color.Transparent, BentukKecil.potong, BentukKecil.bulat)
            .clickable(onClick = onClick).padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(if (telat) Icons.Rounded.Warning else ikon, null, tint = g.aksen(w), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(judul, style = MaterialTheme.typography.labelLarge, color = g.teks)
        }
        Spacer(Modifier.height(4.dp))
        Text(sub, style = MaterialTheme.typography.labelMedium, color = if (telat) g.aksen(w) else g.teksLembut)
    }
}

/**
 * Cek bulanan: centang yang aman, tandai yang bermasalah. Bisa sekalian isi km.
 * Hasilnya masuk Riwayat ("Cek bulanan"); yang bermasalah otomatis jadi laporan rusak.
 */
@Composable
fun LembarCekBulanan(app: RawatinApp, aset: Asset, kmTerakhir: Long?, onTutup: () -> Unit) {
    val g = LocalGaya.current
    val scope = rememberCoroutineScope()
    val pilihan = Kategoris.cari(aset.categoryKey).pilihanDari(bacaExtra(aset.extraJson))
    val daftar = remember(aset.id) { Rutin.daftarCek(aset.categoryKey, pilihan) }
    // null = belum dicek, true = aman, false = ada masalah
    val hasil = remember(aset.id) { mutableStateMapOf<String, Boolean>() }
    var km by remember { mutableStateOf("") }
    var galat by remember { mutableStateOf<String?>(null) }
    Lembar("Cek bulanan", onTutup) {
        Text("${aset.name} • cukup 5 menit. Tap \"Aman\" atau \"Masalah\" di tiap baris.", color = g.teksLembut)
        Spacer(Modifier.height(4.dp))
        daftar.forEach { b ->
            KartuBrutal(Modifier.padding(vertical = 5.dp), warna = g.kartu2, padding = PaddingValues(12.dp)) {
                Text(b.label, style = MaterialTheme.typography.titleMedium, color = g.teks)
                if (b.ket.isNotBlank()) Text(b.ket, style = MaterialTheme.typography.bodyMedium, color = g.teksLembut)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Chip("Aman", hasil[b.kunci] == true, Warna.Lime, Icons.Rounded.CheckCircle) { hasil[b.kunci] = true }
                    Chip("Masalah", hasil[b.kunci] == false, Warna.Merah, Icons.Rounded.Warning) { hasil[b.kunci] = false }
                }
            }
        }
        TombolGaris("Semua aman", Modifier.padding(top = 6.dp), Icons.Rounded.CheckCircle) {
            daftar.forEach { if (hasil[it.kunci] == null) hasil[it.kunci] = true }
        }
        Isian(
            "Km sekarang (sekalian update mingguan)", km, { km = it.filter(Char::isDigit) }, angka = true,
            petunjuk = kmTerakhir?.let { "Terakhir ${Fmt.angka(it)} km" },
        )
        PesanGalat(galat)
        val masalah = daftar.filter { hasil[it.kunci] == false }
        val lengkap = daftar.all { hasil[it.kunci] != null }
        if (masalah.isNotEmpty()) Text(
            "${masalah.size} hal bermasalah akan dicatat sebagai laporan rusak biar nggak lupa dibenerin.",
            color = g.aksen(Warna.Oranye), style = MaterialTheme.typography.labelMedium,
        )
        TombolBrutal(if (lengkap) "Simpan cek bulanan" else "Isi semua dulu (${daftar.count { hasil[it.kunci] != null }}/${daftar.size})", aktif = lengkap) {
            scope.launch {
                runCatching {
                    val hari = Fmt.hariIni()
                    val catatan = daftar.joinToString("\n") { (if (hasil[it.kunci] == true) "✓ " else "✗ ") + it.label }
                    app.repo.catatPerawatan(
                        MaintenanceLog(householdId = aset.householdId, assetId = aset.id, day = hari, work = Rutin.JUDUL_CEK, meter = km.toLongOrNull(), notes = catatan),
                    )
                    if (masalah.isNotEmpty()) app.repo.laporRusak(
                        DamageReport(
                            householdId = aset.householdId, assetId = aset.id, reportedDay = hari,
                            symptom = "Dari cek bulanan: " + masalah.joinToString(", ") { it.label.lowercase() },
                        ),
                    )
                }.onSuccess { onTutup() }.onFailure { galat = it.message }
            }
        }
    }
}

/** Warna lembut untuk teks status rutin di tempat lain. */
fun warnaRutin(telat: Boolean): Color = if (telat) Warna.Merah else Warna.Lime
