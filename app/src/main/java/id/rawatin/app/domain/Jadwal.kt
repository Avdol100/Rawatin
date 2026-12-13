package id.rawatin.app.domain

import kotlin.math.ceil

/**
 * Hitungan jatuh tempo murni (tanpa Android), supaya bisa diuji dengan JUnit.
 * Semua tanggal = epochDay (hari sejak 1970-01-01).
 */
object Jadwal {

    /** Tugas dibuat saat jatuh tempo tinggal sekian hari (PRD proses 3, teknis: 7 hari). */
    const val BUAT_TUGAS_SEBELUM_HARI = 7

    data class Pembacaan(val hari: Long, val nilai: Long)

    /** Rata-rata km per hari dari pembacaan 90 hari terakhir. Null bila datanya belum cukup. */
    fun kmPerHari(bacaan: List<Pembacaan>, hariIni: Long): Double? {
        val baru = bacaan.filter { it.hari >= hariIni - 90 }.sortedBy { it.hari }
        if (baru.size < 2) return null
        val awal = baru.first()
        val akhir = baru.last()
        val hari = akhir.hari - awal.hari
        val jarak = akhir.nilai - awal.nilai
        if (hari <= 0 || jarak <= 0) return null
        return jarak.toDouble() / hari
    }

    /**
     * Jatuh tempo berikutnya.
     * - berbasis waktu: terakhir + tiapHari
     * - berbasis km: meter terakhir + tiapKm, tanggalnya ditaksir dari rata-rata pemakaian
     * - keduanya: mana yang lebih dulu (aturan A-05)
     * Null bila tidak bisa dihitung (misal jadwal km tanpa data meter).
     */
    fun jatuhTempo(
        terakhirHari: Long,
        terakhirMeter: Long?,
        tiapHari: Int?,
        tiapKm: Int?,
        bacaan: List<Pembacaan>,
        hariIni: Long,
    ): Long? {
        val olehWaktu = tiapHari?.let { terakhirHari + it }
        val olehKm = if (tiapKm != null) {
            val meterAwal = terakhirMeter ?: bacaan.filter { it.hari <= terakhirHari }.maxByOrNull { it.hari }?.nilai
            val meterKini = bacaan.maxByOrNull { it.hari }?.nilai
            if (meterAwal == null || meterKini == null) null else {
                val target = meterAwal + tiapKm
                if (meterKini >= target) hariIni
                else {
                    val laju = kmPerHari(bacaan, hariIni)
                    laju?.let { hariIni + ceil((target - meterKini) / it).toLong() }
                }
            }
        } else null
        return listOfNotNull(olehWaktu, olehKm).minOrNull()
    }

    /** Sisa km sebelum jadwal km jatuh tempo; null bila tidak relevan. */
    fun sisaKm(terakhirMeter: Long?, tiapKm: Int?, meterKini: Long?): Long? {
        if (tiapKm == null || terakhirMeter == null || meterKini == null) return null
        return terakhirMeter + tiapKm - meterKini
    }

    fun perluBuatTugas(jatuhTempo: Long?, hariIni: Long): Boolean =
        jatuhTempo != null && jatuhTempo - hariIni <= BUAT_TUGAS_SEBELUM_HARI

    /** Meter baru tidak boleh lebih kecil dari pembacaan sebelumnya, kecuali ganti meter (A-13). */
    fun meterSah(nilaiBaru: Long, terakhir: Long?, gantiMeter: Boolean): Boolean =
        gantiMeter || terakhir == null || nilaiBaru >= terakhir
}
