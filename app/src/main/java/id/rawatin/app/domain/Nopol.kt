package id.rawatin.app.domain

import java.time.LocalDate

/**
 * Nomor polisi (nopol) Indonesia: kode wilayah 1–2 huruf, angka 1–4 digit, akhiran 0–3 huruf.
 * Contoh: "b1234xyz" -> "B 1234 XYZ".
 */
object Nopol {
    private val pola = Regex("^([A-Z]{1,2})(\\d{1,4})([A-Z]{0,3})$")

    private fun ringkas(teks: String) = teks.uppercase().filter { it.isLetterOrDigit() }

    /** Rapikan penulisan; kalau bukan pola nopol, dikembalikan apa adanya (huruf besar). */
    fun rapikan(teks: String): String {
        val m = pola.find(ringkas(teks)) ?: return teks.trim().uppercase()
        return m.groupValues.drop(1).filter { it.isNotEmpty() }.joinToString(" ")
    }

    fun sah(teks: String): Boolean = pola.matches(ringkas(teks))

    /** Perkiraan wilayah dari kode depan (buat tahu Samsat mana). */
    fun wilayah(teks: String): String? {
        val kode = pola.find(ringkas(teks))?.groupValues?.get(1) ?: return null
        return kodeWilayah[kode]
    }

    private val kodeWilayah = mapOf(
        "A" to "Banten (Serang, Cilegon, Pandeglang, Lebak)",
        "B" to "Jakarta, Depok, Bekasi, Tangerang",
        "D" to "Bandung Raya, Cimahi",
        "E" to "Cirebon, Indramayu, Majalengka, Kuningan",
        "F" to "Bogor, Sukabumi, Cianjur",
        "T" to "Karawang, Purwakarta, Subang",
        "Z" to "Garut, Tasikmalaya, Sumedang, Ciamis, Banjar",
        "G" to "Pekalongan, Tegal, Brebes, Pemalang, Batang",
        "H" to "Semarang, Salatiga, Kendal, Demak",
        "K" to "Pati, Kudus, Jepara, Rembang, Blora",
        "R" to "Banyumas, Purbalingga, Cilacap, Banjarnegara",
        "AA" to "Magelang, Purworejo, Kebumen, Wonosobo, Temanggung",
        "AD" to "Solo, Sukoharjo, Klaten, Boyolali, Sragen, Wonogiri",
        "AB" to "DI Yogyakarta",
        "L" to "Surabaya",
        "W" to "Sidoarjo, Gresik",
        "N" to "Malang, Pasuruan, Probolinggo",
        "P" to "Jember, Banyuwangi, Bondowoso, Situbondo",
        "S" to "Bojonegoro, Tuban, Lamongan, Mojokerto, Jombang",
        "AE" to "Madiun, Ngawi, Magetan, Ponorogo, Pacitan",
        "AG" to "Kediri, Blitar, Tulungagung, Nganjuk, Trenggalek",
        "M" to "Madura",
        "DK" to "Bali",
        "BL" to "Aceh",
        "BK" to "Sumatera Utara (timur)",
        "BB" to "Sumatera Utara (barat)",
        "BA" to "Sumatera Barat",
        "BM" to "Riau",
        "BP" to "Kepulauan Riau",
        "BH" to "Jambi",
        "BG" to "Sumatera Selatan",
        "BN" to "Bangka Belitung",
        "BD" to "Bengkulu",
        "BE" to "Lampung",
        "KB" to "Kalimantan Barat",
        "DA" to "Kalimantan Selatan",
        "KH" to "Kalimantan Tengah",
        "KT" to "Kalimantan Timur",
        "KU" to "Kalimantan Utara",
        "DB" to "Sulawesi Utara",
        "DL" to "Sangihe Talaud",
        "DM" to "Gorontalo",
        "DN" to "Sulawesi Tengah",
        "DD" to "Sulawesi Selatan",
        "DP" to "Sulawesi Selatan (Parepare dsk.)",
        "DW" to "Sulawesi Selatan (Bone dsk.)",
        "DC" to "Sulawesi Barat",
        "DT" to "Sulawesi Tenggara",
        "DE" to "Maluku",
        "DG" to "Maluku Utara",
        "DR" to "NTB (Lombok)",
        "EA" to "NTB (Sumbawa)",
        "DH" to "NTT (Timor)",
        "EB" to "NTT (Flores)",
        "ED" to "NTT (Sumba)",
        "PA" to "Papua",
        "PB" to "Papua Barat",
    )
}

/**
 * Pajak kendaraan (PKB) dibayar tiap tahun pada tanggal & bulan yang sama dengan masa berlaku STNK;
 * STNK + plat diganti tiap 5 tahun.
 */
object PajakKendaraan {
    /** Jatuh tempo pajak tahunan berikutnya (>= hari ini) dari tanggal STNK. */
    fun pajakBerikut(stnkSampai: Long, hariIni: Long): Long {
        val s = LocalDate.ofEpochDay(stnkSampai)
        val now = LocalDate.ofEpochDay(hariIni)
        var t = s.withYear(now.year)
        if (t.isBefore(now)) t = t.plusYears(1)
        if (t.isAfter(s)) t = s // tak boleh lewat dari STNK 5 tahunan
        return t.toEpochDay()
    }

}
