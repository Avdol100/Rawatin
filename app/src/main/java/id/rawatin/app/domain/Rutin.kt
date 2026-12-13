package id.rawatin.app.domain

/**
 * Rutinitas wajib pemilik motor/mobil:
 * - Update kilometer tiap minggu (biar jadwal berbasis km akurat).
 * - Cek bulanan singkat (ban, oli, lampu, rem, dll.) tiap bulan.
 * Murni tanpa Android supaya bisa diuji.
 */
object Rutin {
    const val TIAP_KM = 7
    const val TIAP_CEK = 30
    const val JUDUL_CEK = "Cek bulanan"

    data class Status(
        /** Hari sejak km terakhir diisi (atau sejak barang didaftarkan kalau belum pernah). */
        val umurKm: Long,
        val umurCek: Long,
        val pernahKm: Boolean,
        val pernahCek: Boolean,
    ) {
        val kmTelat get() = umurKm >= TIAP_KM
        val cekTelat get() = umurCek >= TIAP_CEK
        /** Sisa hari sampai wajib update (negatif = sudah lewat). */
        val sisaKm get() = TIAP_KM - umurKm
        val sisaCek get() = TIAP_CEK - umurCek
    }

    fun status(hariIni: Long, didaftar: Long, kmTerakhir: Long?, cekTerakhir: Long?): Status = Status(
        umurKm = (hariIni - (kmTerakhir ?: didaftar)).coerceAtLeast(0),
        umurCek = (hariIni - (cekTerakhir ?: didaftar)).coerceAtLeast(0),
        pernahKm = kmTerakhir != null,
        pernahCek = cekTerakhir != null,
    )

    /** Kirim pemberitahuan di hari batas, lalu diulang tiap [ulang] hari selama belum diisi. */
    fun waktunyaIngatkan(umur: Long, batas: Int, ulang: Int): Boolean =
        umur >= batas && (umur - batas) % ulang == 0L

    data class Butir(val kunci: String, val label: String, val ket: String = "")

    /**
     * Daftar cek bulanan, menyesuaikan jenis kendaraan.
     * [pilihan] = varian barang (label -> nilai), mis. {"Bahan bakar": "Diesel", "Transmisi": "Matic CVT"}.
     */
    fun daftarCek(kategori: String, pilihan: Map<String, String>): List<Butir> = when (kategori) {
        "MOBIL" -> buildList {
            val bb = pilihan[Kategoris.BAHAN_BAKAR] ?: Kategoris.BENSIN
            val listrik = bb == Kategoris.LISTRIK
            add(Butir("ban", "Tekanan angin & kondisi ban", if (listrik) "Mobil listrik lebih berat, ban lebih cepat aus. Termasuk ban serep kalau ada" else "Termasuk ban serep"))
            if (!listrik) add(Butir("oli", "Level oli mesin", "Cek pakai dipstick saat mesin dingin"))
            if (listrik) add(Butir("baterai", "Baterai & pengisian", "Jarak tempuh saat penuh tidak turun drastis, kabel & colokan charger tidak retak/panas"))
            add(Butir("radiator", if (listrik) "Cairan pendingin baterai/motor" else "Air radiator / coolant", "Di antara garis MIN–MAX tabung cadangan"))
            if (bb == Kategoris.DIESEL) add(Butir("air_solar", "Lampu indikator air di filter solar", "Kalau menyala, kuras water sedimenter secepatnya"))
            if (bb == Kategoris.HYBRID) add(Butir("hybrid", "Lubang hisap kipas baterai hybrid", "Biasanya di dekat jok belakang; jangan tertutup barang/debu"))
            add(Butir("rem", "Minyak rem & rasa pengereman"))
            add(Butir("wiper", "Air wiper & karet wiper"))
            add(Butir("lampu", "Lampu utama, rem, sein, mundur"))
            add(Butir("aki", if (listrik || bb == Kategoris.HYBRID) "Aki 12V: terminal bersih" else "Aki: terminal bersih, starter enteng", if (listrik || bb == Kategoris.HYBRID) "Aki kecil ini tetap ada; kalau soak mobil tidak bisa menyala" else ""))
            add(Butir("bocor", if (listrik) "Rembesan cairan di bawah mobil" else "Rembesan oli/air di bawah mobil"))
        }
        else -> buildList {
            val v = Kategoris.cari("MOTOR").varian.first().let { it.rapikan(pilihan[it.label]) }
            val listrik = v == Kategoris.MOTOR_LISTRIK_V
            add(Butir("ban", "Tekanan angin & kondisi ban"))
            if (!listrik) add(Butir("oli", "Level / warna oli mesin", "Lihat dari lubang intip atau dipstick"))
            if (listrik) add(Butir("baterai", "Baterai & charger", "Jarak tempuh saat penuh tidak turun drastis, colokan charger tidak longgar/gosong"))
            add(Butir("rem", "Rem depan & belakang pakem"))
            add(Butir("lampu", "Lampu utama, rem, sein, klakson"))
            if (v != null && v != Kategoris.MATIC_V && !listrik) add(Butir("rantai", "Rantai: kekencangan & pelumas", "Rantai kendor / kering bikin gir cepat habis"))
            if (v == Kategoris.SPORT_V || v == Kategoris.MOGE_V) add(Butir("radiator", "Air radiator", "Di antara garis MIN–MAX tabung cadangan"))
            if (v == Kategoris.SPORT_V || v == Kategoris.MOGE_V) add(Butir("shock", "Shock depan tidak rembes oli"))
            if (!listrik) add(Butir("aki", "Aki: starter elektrik normal"))
            add(Butir("baut", "Baut & spion kencang"))
        }
    }
}
