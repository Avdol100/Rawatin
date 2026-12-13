package id.rawatin.app.domain

/**
 * Aturan pengingat dari PRD (bagian Pengingat), murni tanpa Android.
 * Dipakai oleh pekerja harian di HP; aturan yang sama dipakai fungsi server.
 */
object Pengingat {

    enum class Jenis { TUGAS, DOKUMEN, GARANSI, METER, CEK_BULANAN }

    data class Butir(val jenis: Jenis, val kunci: String, val teks: String, val sisaHari: Long)

    data class TugasIn(val id: String, val judul: String, val namaAset: String, val jatuhTempo: Long, val statusAset: String)
    data class DokumenIn(val id: String, val jenis: String, val namaAset: String, val berakhir: Long, val statusAset: String)
    data class MeterIn(
        val assetId: String, val namaAset: String, val terakhirDibaca: Long?, val statusAset: String,
        /** Hari barang didaftarkan: patokan kalau km / cek belum pernah diisi. */
        val didaftar: Long? = null,
        val cekTerakhir: Long? = null,
    )

    private const val DIPELAS = "DILEPAS"
    private const val DISIMPAN = "DISIMPAN"

    fun hariIni(
        hariIni: Long,
        tugas: List<TugasIn>,
        dokumen: List<DokumenIn>,
        meter: List<MeterIn>,
    ): List<Butir> {
        val hasil = mutableListOf<Butir>()

        // Tugas perawatan: 7 hari sebelum, hari H, lalu tiap 3 hari selama terlambat.
        for (t in tugas) {
            if (t.statusAset == DIPELAS || t.statusAset == DISIMPAN) continue
            val sisa = t.jatuhTempo - hariIni
            val kirim = sisa == 7L || sisa == 0L || (sisa < 0 && (-sisa) % 3 == 0L)
            if (kirim) hasil += Butir(Jenis.TUGAS, "t:${t.id}", teksTugas(t, sisa), sisa)
        }

        // Dokumen: 30, 7, dan 0 hari sebelum. Garansi: hanya 30 hari sebelum.
        for (d in dokumen) {
            if (d.statusAset == DIPELAS) continue
            val sisa = d.berakhir - hariIni
            val garansi = d.jenis == JenisDokumen.GARANSI
            val kirim = if (garansi) sisa == 30L else (sisa == 30L || sisa == 7L || sisa == 0L)
            if (kirim) {
                val teks = when {
                    garansi -> "Garansi ${d.namaAset} habis 30 hari lagi. Cek dulu selagi masih bisa klaim"
                    sisa == 0L -> "${d.jenis} ${d.namaAset} jatuh tempo HARI INI"
                    else -> "${d.jenis} ${d.namaAset} jatuh tempo $sisa hari lagi"
                }
                hasil += Butir(if (garansi) Jenis.GARANSI else Jenis.DOKUMEN, "d:${d.id}", teks, sisa)
            }
        }

        // Kendaraan: km wajib diupdate tiap minggu, cek bulanan tiap 30 hari.
        // Diingatkan di hari batas, lalu diulang tiap 7 hari selama belum diisi.
        for (m in meter) {
            if (m.statusAset == DIPELAS || m.statusAset == DISIMPAN) continue
            val dasar = m.didaftar ?: m.terakhirDibaca ?: continue
            val s = Rutin.status(hariIni, dasar, m.terakhirDibaca, m.cekTerakhir)
            if (Rutin.waktunyaIngatkan(s.umurKm, Rutin.TIAP_KM, 7)) {
                val teks = if (s.pernahKm) "Update km ${m.namaAset} minggu ini (terakhir ${s.umurKm} hari lalu)"
                else "Isi km ${m.namaAset} dulu biar jadwal servisnya akurat"
                hasil += Butir(Jenis.METER, "m:${m.assetId}", teks, -s.umurKm)
            }
            if (m.didaftar != null && Rutin.waktunyaIngatkan(s.umurCek, Rutin.TIAP_CEK, 7)) {
                hasil += Butir(Jenis.CEK_BULANAN, "c:${m.assetId}", "Waktunya cek bulanan ${m.namaAset}: ban, oli, lampu, rem (5 menit aja)", -s.umurCek)
            }
        }
        return hasil.sortedBy { it.sisaHari }
    }

    fun teksTugas(t: TugasIn, sisa: Long): String = when {
        sisa > 0 -> "${t.judul} — ${t.namaAset}, $sisa hari lagi"
        sisa == 0L -> "${t.judul} — ${t.namaAset}, hari ini ya!"
        else -> "${t.judul} — ${t.namaAset}, telat ${-sisa} hari"
    }

    /** Satu pemberitahuan per hari: judul + isi gabungan (aturan "digabung jadi satu"). */
    fun ringkas(butir: List<Butir>): Pair<String, String>? {
        if (butir.isEmpty()) return null
        val judul = if (butir.size == 1) "1 hal butuh perhatianmu" else "${butir.size} hal butuh perhatianmu"
        val isi = butir.take(5).joinToString("\n") { "• ${it.teks}" } +
            if (butir.size > 5) "\n+${butir.size - 5} lainnya" else ""
        return judul to isi
    }
}
