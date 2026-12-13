package id.rawatin.app.ui

import id.rawatin.app.data.Asset
import id.rawatin.app.data.DamageReport
import id.rawatin.app.data.Document
import id.rawatin.app.data.MaintenanceLog
import id.rawatin.app.data.MeterReading
import id.rawatin.app.data.StatusAset
import id.rawatin.app.data.StatusRusak
import id.rawatin.app.data.Task
import id.rawatin.app.domain.Kategoris
import id.rawatin.app.domain.Rutin
import java.time.LocalDate

/**
 * Hitungan bersama, dipakai beberapa layar. Fungsi biasa (bukan Composable): layar memanggilnya
 * di dalam `remember(data)`, jadi hanya dihitung ulang saat datanya berubah, bukan tiap layar digambar.
 */

/** Hari terakhir isi km & cek bulanan per barang, dalam satu kali jalan. Dipakai Beranda & halaman barang. */
class TerakhirRutin(meter: List<MeterReading>, log: List<MaintenanceLog>) {
    private val km = HashMap<String, Long>()
    private val cek = HashMap<String, Long>()
    init {
        meter.forEach { m -> if (m.day > (km[m.assetId] ?: Long.MIN_VALUE)) km[m.assetId] = m.day }
        log.forEach { l -> if (l.work == Rutin.JUDUL_CEK && l.day > (cek[l.assetId] ?: Long.MIN_VALUE)) cek[l.assetId] = l.day }
    }
    fun status(a: Asset): Rutin.Status = statusRutin(a, km[a.id], cek[a.id])
}

data class RingkasanBeranda(
    val petaAset: Map<String, Asset>,
    val tugasAktif: List<Task>,
    val telat: Int,
    val mingguIni: Int,
    val dokSegera: List<Document>,
    val rusakBuka: Int,
    val biayaBulan: Long,
    val kendaraan: List<Asset>,
    val rutin: List<Pair<Asset, Rutin.Status>>,
    val rutinTelat: Int,
)

fun hitungRingkasan(
    aset: List<Asset>, tugas: List<Task>, dok: List<Document>, rusak: List<DamageReport>,
    log: List<MaintenanceLog>, meter: List<MeterReading>, today: Long,
): RingkasanBeranda {
    val peta = aset.associateBy { it.id }
    val aktif = tugas.filter { peta[it.assetId]?.let { a -> a.status != StatusAset.DISIMPAN } == true }
    val awalBulan = LocalDate.ofEpochDay(today).withDayOfMonth(1).toEpochDay()
    val kendaraan = aset.filter { Kategoris.cari(it.categoryKey).pakaiKm && it.status != StatusAset.DISIMPAN }
    val terakhir = TerakhirRutin(meter, log)
    val rutin = kendaraan.map { it to terakhir.status(it) }
    return RingkasanBeranda(
        petaAset = peta,
        tugasAktif = aktif,
        telat = aktif.count { it.dueDay < today },
        mingguIni = aktif.count { it.dueDay in today..today + 7 },
        dokSegera = dok.filter { it.validUntilDay - today in 0..30 && peta.containsKey(it.assetId) },
        rusakBuka = rusak.count { it.status !in StatusRusak.tertutup && peta.containsKey(it.assetId) },
        biayaBulan = log.sumOf { if (it.day >= awalBulan) it.cost else 0L },
        kendaraan = kendaraan,
        rutin = rutin,
        rutinTelat = rutin.sumOf { (_, s) -> (if (s.kmTelat) 1 else 0) + (if (s.cekTelat) 1 else 0) },
    )
}

data class RingkasanLaporan(
    val total: Long,
    val jumlah: Int,
    val perBulan: LongArray,
    val perKat: List<Pair<String, Long>>,
    val perAset: List<Pair<String, Long>>,
    val tahunAda: List<Int>,
)

/** Laporan biaya setahun dalam SATU kali jalan (sebelumnya 12 kali, sekali per bulan). */
fun hitungLaporan(log: List<MaintenanceLog>, peta: Map<String, Asset>, tahun: Int, tahunIni: Int): RingkasanLaporan {
    val perBulan = LongArray(12)
    val perKat = HashMap<String, Long>()
    val perAset = HashMap<String, Long>()
    val tahunAda = sortedSetOf<Int>(Comparator.reverseOrder()).apply { add(tahunIni) }
    var total = 0L
    var jumlah = 0
    log.forEach { l ->
        val d = LocalDate.ofEpochDay(l.day)
        tahunAda += d.year
        if (d.year != tahun) return@forEach
        total += l.cost
        jumlah++
        perBulan[d.monthValue - 1] += l.cost
        val k = peta[l.assetId]?.categoryKey ?: "LAIN"
        perKat[k] = (perKat[k] ?: 0L) + l.cost
        perAset[l.assetId] = (perAset[l.assetId] ?: 0L) + l.cost
    }
    return RingkasanLaporan(
        total, jumlah, perBulan,
        perKat.toList().sortedByDescending { it.second },
        perAset.toList().sortedByDescending { it.second }.take(5),
        tahunAda.toList(),
    )
}
