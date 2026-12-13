package id.rawatin.app.domain

/**
 * Jadwal bawaan (suku cadang / perawatan) yang ditawarkan saat barang didaftarkan.
 * Angka = patokan umum dari jadwal servis bengkel resmi & media otomotif/properti Indonesia
 * (riset 13 Des 2026). `saran` = tidak ada angka resmi, ini saran umum.
 */
data class TemplateJadwal(
    val judul: String,
    val tiapHari: Int? = null,
    val tiapKm: Int? = null,
    val dipilihAwal: Boolean = true,
    /** Kelompok sistem, mis. "Mesin", "CVT", "Rem". */
    val grup: String = "Umum",
    /** Varian yang cocok (kosong = semua), mis. setOf("Matic"). */
    val untuk: Set<String> = emptySet(),
    /** Keterangan singkat buat orang awam. */
    val ket: String = "",
    val saran: Boolean = false,
)

/**
 * Satu dimensi varian dalam kategori, mis. "Jenis motor" (Matic / Bebek / ...) atau
 * "Bahan bakar" (Bensin / Diesel / ...). Disimpan di extraJson dengan kunci [label].
 */
data class Varian(
    val label: String,
    val pilihan: List<String>,
    /** Nilai lama yang sudah tersimpan -> nilai baru (biar data lama tetap kebaca). */
    val lama: Map<String, String> = emptyMap(),
    /** Menebak nilai dari teks bebas lama, mis. "Pertalite" -> "Bensin". */
    val tebak: ((String) -> String?)? = null,
    /** Disembunyikan kalau varian lain bernilai ini, mis. transmisi saat bahan bakar "Listrik". */
    val sembunyiJika: Pair<String, String>? = null,
    /** Petunjuk singkat di bawah pilihan. */
    val ket: String = "",
) {
    fun rapikan(v: String?): String? = v?.trim()?.takeIf { it.isNotEmpty() }?.let { x ->
        lama[x] ?: pilihan.firstOrNull { it.equals(x, ignoreCase = true) } ?: tebak?.invoke(x.lowercase()) ?: x
    }
    fun tampil(pilih: Map<String, String>): Boolean = sembunyiJika?.let { (l, nilai) -> pilih[l] != nilai } ?: true
}

data class Kategori(
    val key: String,
    val nama: String,
    /** Isian khusus kategori (PRD: "Data yang dicatat"). */
    val isian: List<String>,
    val jadwal: List<TemplateJadwal>,
    val pakaiKm: Boolean = false,
    /** Dokumen berjangka yang lazim untuk kategori ini. */
    val dokumen: List<String> = listOf(JenisDokumen.GARANSI),
    /** Dimensi varian (0, 1, atau 2), mis. mobil: bahan bakar lalu transmisi. */
    val varian: List<Varian> = emptyList(),
    /** Kendaraan bermotor: ada nopol, pajak tahunan, STNK 5 tahunan. */
    val kendaraan: Boolean = false,
) {
    /** Buang pilihan yang disembunyikan (mis. transmisi untuk mobil listrik). */
    fun bersihkan(pilih: Map<String, String>): Map<String, String> =
        pilih.filter { (l, _) -> varian.firstOrNull { it.label == l }?.tampil(pilih) ?: false }

    /** Pilihan bawaan untuk barang baru: opsi pertama tiap dimensi (khusus kendaraan; barang lain dipilih sendiri). */
    fun pilihanAwal(): Map<String, String> = if (!kendaraan) emptyMap() else bersihkan(varian.associate { it.label to it.pilihan.first() })

    /** Pilihan varian barang ini dari extraJson-nya; untuk kendaraan yang belum tersimpan diisi opsi pertama. */
    fun pilihanDari(extra: Map<String, String>): Map<String, String> = bersihkan(
        varian.mapNotNull { v -> (v.rapikan(extra[v.label])?.takeIf { it in v.pilihan } ?: v.pilihan.first().takeIf { kendaraan })?.let { v.label to it } }.toMap(),
    )

    fun teksVarian(pilih: Map<String, String>): String? = varian.mapNotNull { pilih[it.label] }.joinToString(" • ").ifBlank { null }

    /** Teks varian untuk ditampilkan, mis. "Diesel • Matic AT". */
    fun varianDari(extra: Map<String, String>): String? = if (varian.isEmpty()) null else teksVarian(pilihanDari(extra))

    /**
     * Jadwal yang cocok. Aturan: untuk tiap dimensi varian, kalau [TemplateJadwal.untuk] menyebut
     * nilai dari dimensi itu, pilihan barang harus salah satunya. Dimensi yang tidak disebut = bebas.
     */
    fun jadwalUntuk(pilih: Map<String, String>): List<TemplateJadwal> = jadwal.filter { t ->
        varian.all { v ->
            val syarat = t.untuk.filter { it in v.pilihan }
            syarat.isEmpty() || pilih[v.label] in syarat
        }
    }

    /** Versi satu nilai (dimensi pertama), dipakai untuk motor & di tes. */
    fun jadwalUntuk(v: String?): List<TemplateJadwal> {
        val d = varian.firstOrNull() ?: return jadwalUntuk(emptyMap<String, String>())
        val nilai = d.rapikan(v) ?: return jadwalUntuk(emptyMap<String, String>())
        return jadwalUntuk(if (varian.size > 1) pilihanAwal() + (d.label to nilai) else mapOf(d.label to nilai))
    }
}

object JenisDokumen {
    const val GARANSI = "Garansi"
    const val PAJAK = "Pajak tahunan"
    const val STNK = "STNK 5 tahunan"
    const val ASURANSI = "Asuransi"
    const val PBB = "PBB"
    const val SEWA = "Kontrak sewa"
    const val LANGGANAN = "Lisensi atau langganan"
    const val LAIN = "Lainnya"
    val semua = listOf(GARANSI, PAJAK, STNK, ASURANSI, PBB, SEWA, LANGGANAN, LAIN)
}

private const val BLN = 30
private const val THN = 365

/** Dokumen kendaraan, satu daftar dipakai motor & mobil. */
private val DOK_KENDARAAN = listOf(JenisDokumen.PAJAK, JenisDokumen.STNK, JenisDokumen.ASURANSI, JenisDokumen.GARANSI)

object Kategoris {
    const val MATIC_V = "Matic"
    const val BEBEK_V = "Bebek"
    const val SPORT_V = "Sport kopling <250cc"
    const val MOGE_V = "Motor besar 250cc+"
    private val MATIC = setOf(MATIC_V)
    private val BEBEK = setOf(BEBEK_V)
    private val SPORT = setOf(SPORT_V)
    private val MOGE = setOf(MOGE_V)
    const val MOTOR_LISTRIK_V = "Listrik"
    private val MLISTRIK = setOf(MOTOR_LISTRIK_V)
    /** Motor bermesin bensin (semua kecuali listrik). */
    private val MBENSIN = MATIC + BEBEK + SPORT + MOGE

    // --- Mobil: dua dimensi, bahan bakar lalu transmisi ---
    const val BAHAN_BAKAR = "Bahan bakar"
    const val BENSIN = "Bensin"
    const val DIESEL = "Diesel"
    const val HYBRID = "Hybrid"
    const val LISTRIK = "Listrik"
    const val TRANSMISI = "Transmisi"
    const val MANUAL = "Manual"
    const val AT_V = "Matic AT"
    const val CVT_V = "Matic CVT"
    const val DCT_V = "Matic DCT"
    private val B = setOf(BENSIN)
    private val D = setOf(DIESEL)
    private val H = setOf(HYBRID)
    private val EV = setOf(LISTRIK)
    /** Mobil yang punya mesin (oli, busi/injektor, filter udara mesin). */
    private val BERMESIN = B + D + H
    private val MT = setOf(MANUAL)
    private val AT = setOf(AT_V)
    private val CVT = setOf(CVT_V)
    private val DCT = setOf(DCT_V)

    private fun tebakBahanBakar(x: String): String? = when {
        listOf("solar", "diesel", "dex", "biosolar").any { it in x } -> DIESEL
        listOf("hybrid", "hibrid", "hev").any { it in x } -> HYBRID
        listOf("listrik", "baterai", "bev", "ev").any { it in x } -> LISTRIK
        listOf("bensin", "pertalite", "pertamax", "premium", "shell", "ron", "gasoline").any { it in x } -> BENSIN
        else -> null
    }

    val semua: List<Kategori> = listOf(
        Kategori(
            "GAWAI", "Gawai & Komputer",
            listOf("Prosesor", "Memori", "Penyimpanan", "Sistem operasi"),
            listOf(
                TemplateJadwal("Bersihin debu & kipas", tiapHari = 6 * BLN, grup = "Perawatan", ket = "Lebih sering kalau berdebu / ada hewan"),
                TemplateJadwal("Cek kesehatan baterai", tiapHari = 6 * BLN, grup = "Perawatan", saran = true),
                TemplateJadwal("Ganti pasta termal", tiapHari = 3 * THN, dipilihAwal = false, grup = "Perawatan", ket = "Atau saat suhu makin panas"),
                TemplateJadwal("Cadangkan data (backup)", tiapHari = BLN, grup = "Data", saran = true),
            ),
            dokumen = listOf(JenisDokumen.GARANSI, JenisDokumen.LANGGANAN),
        ),
        Kategori(
            "MOTOR", "Motor",
            listOf("Nomor rangka", "Nomor mesin", "Tahun", "Warna", "Kapasitas mesin (cc)"),
            listOf(
                // --- Servis rutin & oli: beda tiap jenis ---
                TemplateJadwal("Servis berkala", tiapHari = 4 * BLN, tiapKm = 4_000, grup = "Servis rutin", untuk = MATIC + BEBEK, ket = "Gratis servis (KPB) Honda: 1.000 / 4.000 / 8.000 / 12.000 km"),
                TemplateJadwal("Servis berkala", tiapHari = 4 * BLN, tiapKm = 4_000, grup = "Servis rutin", untuk = SPORT, ket = "Yamaha 1.000 / 4.000 / 7.000 / 12.000 km; Honda CBR150R tiap 6.000 km"),
                TemplateJadwal("Servis berkala", tiapHari = 6 * BLN, tiapKm = 6_000, grup = "Servis rutin", untuk = MOGE, ket = "CBR250RR tiap 6.000 km; ZX-25R tiap 4.000 km"),
                TemplateJadwal("Ganti oli mesin", tiapHari = 4 * BLN, tiapKm = 4_000, grup = "Servis rutin", untuk = MATIC + BEBEK, ket = "Honda tiap 4.000 km; Yamaha NMAX/Aerox baru tiap 3.000 km. Sering macet parah: 2.000 km"),
                TemplateJadwal("Ganti oli mesin", tiapHari = 3 * BLN, tiapKm = 3_000, grup = "Servis rutin", untuk = SPORT, ket = "Buku manual R15: tiap 3.000 km"),
                TemplateJadwal("Ganti oli mesin", tiapHari = 6 * BLN, tiapKm = 5_000, grup = "Servis rutin", untuk = MOGE, ket = "Bengkel resmi RI 3.000–5.000 km; buku manual luar negeri 10.000–12.000 km"),
                TemplateJadwal("Ganti filter oli", tiapHari = THN, tiapKm = 10_000, grup = "Servis rutin", untuk = SPORT + MOGE, ket = "Pertama kali di servis 1.000 km"),
                TemplateJadwal("Ganti oli gardan", tiapHari = 8 * BLN, tiapKm = 8_000, grup = "Servis rutin", untuk = MATIC, ket = "Buku servis Honda: 8.000 km / 8 bulan. Yamaha: tiap 12.000 km"),
                // --- Mesin ---
                TemplateJadwal("Ganti busi", tiapHari = THN, tiapKm = 8_000, grup = "Mesin", untuk = MATIC + BEBEK + SPORT, ket = "Busi iridium lebih awet (20.000–30.000 km)"),
                TemplateJadwal("Ganti busi", tiapHari = THN, tiapKm = 10_000, grup = "Mesin", untuk = MOGE, ket = "Busi iridium lebih awet, cek buku manual"),
                TemplateJadwal("Ganti filter udara", tiapHari = 2 * THN, tiapKm = 16_000, grup = "Mesin", untuk = MATIC + BEBEK, ket = "Jenis kertas basah, jangan disemprot angin"),
                TemplateJadwal("Ganti filter udara", tiapHari = THN, tiapKm = 12_000, grup = "Mesin", untuk = SPORT, ket = "Dibersihin tiap 3.000 km"),
                TemplateJadwal("Ganti filter udara", tiapHari = 2 * THN, tiapKm = 15_000, grup = "Mesin", untuk = MOGE),
                TemplateJadwal("Bersihin injektor / throttle body", tiapHari = 8 * BLN, tiapKm = 8_000, grup = "Mesin", untuk = BEBEK + SPORT, saran = true, ket = "Motor injeksi"),
                TemplateJadwal("Sinkron throttle body", tiapHari = THN, tiapKm = 12_000, grup = "Mesin", untuk = MOGE, ket = "Khusus mesin 2 silinder ke atas"),
                TemplateJadwal("Cek & setel celah klep", tiapHari = THN, tiapKm = 12_000, grup = "Mesin", untuk = SPORT),
                TemplateJadwal("Cek & setel celah klep", tiapKm = 24_000, grup = "Mesin", untuk = MOGE, ket = "Beda jauh antar model (12.000–40.000 km), cek buku manual"),
                TemplateJadwal("Turun mesin ringan (rantai keteng, ring)", tiapHari = 3 * THN, tiapKm = 30_000, dipilihAwal = false, grup = "Mesin", untuk = BEBEK, saran = true),
                // --- CVT (matic) ---
                TemplateJadwal("Servis CVT (roller, slider, gemuk)", tiapHari = 8 * BLN, tiapKm = 8_000, grup = "CVT", untuk = MATIC),
                TemplateJadwal("Ganti V-belt", tiapHari = 2 * THN, tiapKm = 24_000, grup = "CVT", untuk = MATIC, ket = "Biasanya sekalian roller"),
                TemplateJadwal("Ganti roller CVT", tiapHari = 2 * THN, tiapKm = 24_000, grup = "CVT", untuk = MATIC),
                // --- Rantai & kopling (non-matic) ---
                TemplateJadwal("Lumasin & setel rantai", tiapHari = BLN, tiapKm = 1_000, grup = "Rantai & kopling", untuk = BEBEK, saran = true, ket = "Idealnya tiap 500–1.000 km atau habis hujan"),
                TemplateJadwal("Lumasin & setel rantai", tiapHari = BLN, tiapKm = 600, grup = "Rantai & kopling", untuk = SPORT + MOGE, ket = "Manual pabrikan: tiap 500–600 km atau habis hujan"),
                TemplateJadwal("Ganti gir set (rantai & gir)", tiapKm = 20_000, grup = "Rantai & kopling", untuk = BEBEK + SPORT, saran = true, ket = "Atau saat gigi gir lancip / rantai mentok setelan"),
                TemplateJadwal("Ganti gir set (rantai & gir)", tiapKm = 25_000, grup = "Rantai & kopling", untuk = MOGE, saran = true, ket = "Atau saat gigi gir lancip / rantai mentok setelan"),
                TemplateJadwal("Cek kampas kopling", tiapKm = 20_000, grup = "Rantai & kopling", untuk = SPORT, ket = "Honda CBR150R: maks 20.000 km"),
                TemplateJadwal("Cek kopling", tiapHari = THN, tiapKm = 12_000, grup = "Rantai & kopling", untuk = MOGE),
                // --- Rem ---
                TemplateJadwal("Cek kampas rem", tiapHari = 4 * BLN, tiapKm = 4_000, grup = "Rem", ket = "Ganti kalau tipis"),
                TemplateJadwal("Ganti minyak rem", tiapHari = 2 * THN, grup = "Rem", ket = "AHM: kuras tiap 2 tahun, level dicek tiap servis"),
                TemplateJadwal("Ganti selang rem", tiapHari = 4 * THN, dipilihAwal = false, grup = "Rem", untuk = SPORT + MOGE),
                // --- Kaki-kaki & ban ---
                TemplateJadwal("Ganti oli shock depan", tiapKm = 25_000, grup = "Kaki-kaki & ban", untuk = SPORT + MOGE, saran = true, ket = "Lebih cepat kalau rembes"),
                TemplateJadwal("Cek bearing roda & komstir", tiapHari = THN, tiapKm = 12_000, grup = "Kaki-kaki & ban", untuk = SPORT + MOGE),
                TemplateJadwal("Ganti ban", tiapHari = 5 * THN, tiapKm = 20_000, grup = "Kaki-kaki & ban", ket = "Atau saat aus sampai tanda TWI"),
                // --- Pendingin ---
                TemplateJadwal("Ganti air radiator", tiapHari = 2 * THN, tiapKm = 12_000, dipilihAwal = false, grup = "Pendingin", untuk = MATIC + BEBEK, ket = "Khusus yang ada radiatornya (PCX, ADV, Vario 160, NMAX, Aerox, MX King). BeAT, Scoopy, Genio tidak. Yamaha: 10.000 km"),
                TemplateJadwal("Ganti air radiator", tiapHari = 2 * THN, tiapKm = 12_000, grup = "Pendingin", untuk = SPORT, ket = "Bengkel resmi Honda 12.000 km, Yamaha 10.000 km"),
                TemplateJadwal("Ganti air radiator & selang", tiapHari = 3 * THN, tiapKm = 36_000, grup = "Pendingin", untuk = MOGE),
                TemplateJadwal("Ganti selang bensin", tiapHari = 5 * THN, dipilihAwal = false, grup = "Mesin", untuk = MOGE, ket = "Buku manual Ninja 650"),
                // --- Kelistrikan ---
                TemplateJadwal("Cek aki", tiapHari = 6 * BLN, grup = "Kelistrikan", untuk = MBENSIN),
                TemplateJadwal("Ganti aki", tiapHari = 3 * THN, dipilihAwal = false, grup = "Kelistrikan", untuk = MBENSIN, ket = "Aki bawaan 3–4 tahun, aki pengganti 2–3 tahun"),
                // --- Motor listrik: tanpa oli mesin, busi, CVT ---
                TemplateJadwal("Servis berkala", tiapHari = 6 * BLN, tiapKm = 6_000, grup = "Servis rutin", untuk = MLISTRIK, saran = true, ket = "Rem, kaki-kaki, kelistrikan, update software. Belum ada angka resmi; telat servis bisa menggugurkan garansi (mis. Alva)"),
                TemplateJadwal("Cek kesehatan baterai & charger", tiapHari = 6 * BLN, grup = "Baterai", untuk = MLISTRIK, saran = true, ket = "Garansi baterai umumnya 1–3 tahun (Honda EM1 e: & Gesits 3 tahun, Viar & Volta 1 tahun)"),
                TemplateJadwal("Ganti oli gear motor listrik", tiapHari = 2 * THN, tiapKm = 12_000, dipilihAwal = false, grup = "Servis rutin", untuk = MLISTRIK, ket = "Hanya yang pakai gear, mis. Honda CUV e:. Dinamo di roda (EM1 e:, ICON e:) tidak perlu"),
                TemplateJadwal("Cek belt / rantai penggerak", tiapHari = 6 * BLN, tiapKm = 6_000, dipilihAwal = false, grup = "Rantai & kopling", untuk = MLISTRIK, saran = true, ket = "Hanya kalau dinamonya tidak di roda (pakai belt atau rantai)"),
            ),
            pakaiKm = true,
            dokumen = DOK_KENDARAAN,
            varian = listOf(Varian("Jenis motor", listOf(MATIC_V, BEBEK_V, SPORT_V, MOGE_V, MOTOR_LISTRIK_V), lama = mapOf("Kopling / manual" to SPORT_V))),
            kendaraan = true,
        ),
        Kategori(
            "MOBIL", "Mobil",
            listOf("Nomor rangka", "Nomor mesin", "Tahun", "Warna"),
            listOf(
                // --- Servis rutin ---
                TemplateJadwal("Servis berkala", tiapHari = 6 * BLN, tiapKm = 10_000, grup = "Servis rutin", untuk = BERMESIN, ket = "Toyota: servis tepat waktu di bengkel resmi jadi syarat garansi 3 thn / 100.000 km"),
                TemplateJadwal("Servis berkala", tiapHari = THN, tiapKm = 15_000, grup = "Servis rutin", untuk = EV, ket = "Ioniq 5: 15.000 km / 1 thn; BYD: 20.000 km / 1 thn; Wuling Air ev: tiap 10.000 km"),
                TemplateJadwal("Ganti oli mesin", tiapHari = 6 * BLN, tiapKm = 10_000, grup = "Servis rutin", untuk = BERMESIN, ket = "Fortuner & Pajero Sport diesel juga tiap 10.000 km"),
                TemplateJadwal("Ganti filter oli", tiapHari = 6 * BLN, tiapKm = 10_000, grup = "Servis rutin", untuk = BERMESIN, ket = "Sebagian merek tiap 20.000 km"),
                // --- Filter ---
                TemplateJadwal("Ganti filter udara", tiapHari = THN, tiapKm = 20_000, grup = "Filter", untuk = B + D),
                TemplateJadwal("Ganti filter udara", tiapHari = 2 * THN, tiapKm = 40_000, grup = "Filter", untuk = H, ket = "Veloz Hybrid: 40.000 km / 24 bulan"),
                TemplateJadwal("Ganti filter kabin (AC)", tiapHari = THN, tiapKm = 20_000, grup = "Filter", ket = "Lebih cepat kalau AC bau / kurang dingin"),
                TemplateJadwal("Ganti filter bensin", tiapHari = 2 * THN, tiapKm = 20_000, grup = "Filter", untuk = B + H, ket = "Auto2000: 20.000 km. Banyak mobil baru filternya di dalam tangki & lebih awet, cek buku servis"),
                TemplateJadwal("Ganti filter solar", tiapHari = 6 * BLN, tiapKm = 10_000, grup = "Filter", untuk = D, ket = "Toyota & Mitsubishi: 10.000 km. Sering isi biosolar: 5.000 km"),
                TemplateJadwal("Kuras water sedimenter", tiapHari = 6 * BLN, tiapKm = 10_000, grup = "Filter", untuk = D, saran = true, ket = "Wajib saat lampu indikatornya menyala; dicek tiap servis"),
                // --- Mesin ---
                TemplateJadwal("Ganti busi", tiapHari = 2 * THN, tiapKm = 40_000, grup = "Mesin", untuk = B + H, ket = "Busi iridium bisa sampai 100.000 km"),
                TemplateJadwal("Cek fan belt / drive belt", tiapHari = THN, tiapKm = 20_000, grup = "Mesin", untuk = BERMESIN, saran = true),
                TemplateJadwal("Ganti timing belt", tiapKm = 60_000, dipilihAwal = false, grup = "Mesin", untuk = BERMESIN, ket = "Hanya kalau mesinnya pakai belt, bukan rantai"),
                // --- Baterai (hybrid & listrik) ---
                TemplateJadwal("Bersihin filter kipas baterai hybrid", tiapHari = 6 * BLN, tiapKm = 10_000, grup = "Baterai", untuk = H, ket = "Dicek tiap servis. Innova Zenix: di bawah jok penumpang depan. Tersumbat = baterai cepat panas"),
                TemplateJadwal("Cek kesehatan baterai hybrid", tiapHari = 3 * THN, tiapKm = 50_000, grup = "Baterai", untuk = H, ket = "Toyota: cek gratis di 3 thn / 50.000 km. Garansi baterai 8 thn / 160.000 km (Toyota, Honda, Suzuki, Hyundai)"),
                TemplateJadwal("Cek kesehatan baterai & sistem listrik", tiapHari = THN, grup = "Baterai", untuk = EV, ket = "Biasanya sekalian servis berkala. Garansi baterai umumnya 8 thn / 160.000 km"),
                TemplateJadwal("Ganti oli reduction gear", tiapHari = THN, tiapKm = 20_000, grup = "Transmisi", untuk = EV, ket = "Wuling Air ev: pertama di 5.000 km, lalu 20.000 km / 12 bulan. Merek lain cek buku servis"),
                TemplateJadwal("Ganti cairan pendingin baterai", tiapHari = 4 * THN, dipilihAwal = false, grup = "Pendingin & AC", untuk = EV, saran = true, ket = "Angka beda tiap merek, cek buku servis"),
                // --- Transmisi ---
                TemplateJadwal("Ganti oli transmisi manual", tiapHari = 4 * THN, tiapKm = 80_000, grup = "Transmisi", untuk = BERMESIN + MT, ket = "Auto2000: sekitar 80.000 km"),
                TemplateJadwal("Cek kampas kopling", tiapHari = THN, tiapKm = 20_000, grup = "Transmisi", untuk = BERMESIN + MT, saran = true, ket = "Ganti kalau selip / bau gosong"),
                TemplateJadwal("Ganti oli transmisi otomatis (ATF)", tiapHari = 2 * THN, tiapKm = 40_000, grup = "Transmisi", untuk = BERMESIN + AT, ket = "Auto2000: 40.000–50.000 km. Fortuner & Pajero Sport 8AT: 100.000 km"),
                TemplateJadwal("Ganti oli transmisi CVT", tiapHari = 4 * THN, tiapKm = 80_000, grup = "Transmisi", untuk = BERMESIN + CVT, ket = "Daihatsu: sekitar 80.000 km / 48 bulan. Merek lain bisa lebih cepat, cek buku servis"),
                TemplateJadwal("Ganti oli transmisi DCT", tiapHari = 3 * THN, tiapKm = 60_000, grup = "Transmisi", untuk = BERMESIN + DCT, saran = true, ket = "Angka resmi beda tiap merek, cek buku servis"),
                TemplateJadwal("Ganti oli gardan", tiapHari = 2 * THN, tiapKm = 40_000, dipilihAwal = false, grup = "Transmisi", untuk = BERMESIN, ket = "Khusus mobil penggerak roda belakang / 4x4"),
                // --- Rem ---
                TemplateJadwal("Cek kampas rem", tiapHari = 6 * BLN, tiapKm = 10_000, grup = "Rem", ket = "Depan umumnya habis di 30.000–40.000 km"),
                TemplateJadwal("Ganti minyak rem", tiapHari = 2 * THN, tiapKm = 40_000, grup = "Rem", ket = "Fortuner & Pajero: tiap servis besar 40.000 km. Wuling Air ev: 30.000 km / 18 bulan"),
                // --- Ban & kaki-kaki ---
                TemplateJadwal("Rotasi ban", tiapHari = 6 * BLN, tiapKm = 10_000, grup = "Ban & kaki-kaki", ket = "Auto2000: tiap 10.000 km atau tiap servis"),
                TemplateJadwal("Spooring & balancing", tiapHari = THN, tiapKm = 10_000, grup = "Ban & kaki-kaki"),
                TemplateJadwal("Cek kaki-kaki & shock", tiapHari = THN, tiapKm = 20_000, grup = "Ban & kaki-kaki", saran = true),
                // --- Pendingin & AC ---
                TemplateJadwal("Ganti air radiator (coolant)", tiapHari = 2 * THN, tiapKm = 40_000, grup = "Pendingin & AC", untuk = BERMESIN),
                TemplateJadwal("Servis AC", tiapHari = THN, grup = "Pendingin & AC", saran = true),
                // --- Kelistrikan ---
                TemplateJadwal("Cek aki", tiapHari = 6 * BLN, grup = "Kelistrikan", untuk = B + D),
                TemplateJadwal("Cek aki 12V", tiapHari = 6 * BLN, grup = "Kelistrikan", untuk = H + EV, ket = "Aki kecil ini tetap ada; kalau soak mobil tidak bisa menyala"),
                TemplateJadwal("Ganti aki", tiapHari = 2 * THN, dipilihAwal = false, grup = "Kelistrikan", ket = "Umumnya 1,5–2 tahun. Hyundai: garansi aki 12V 24 bulan / 40.000 km"),
                TemplateJadwal("Ganti karet wiper", tiapHari = THN, grup = "Kelistrikan"),
                // --- Surat ---
                TemplateJadwal("Uji emisi", tiapHari = THN, dipilihAwal = false, grup = "Surat & aturan", untuk = BERMESIN, ket = "Wajib tiap tahun di Jakarta untuk mobil umur > 3 tahun (Pergub DKI 66/2020)"),
            ),
            pakaiKm = true,
            dokumen = DOK_KENDARAAN,
            varian = listOf(
                Varian(BAHAN_BAKAR, listOf(BENSIN, DIESEL, HYBRID, LISTRIK), tebak = ::tebakBahanBakar,
                    ket = "Hybrid = ada mesin bensin + baterai (mis. Innova Zenix Hybrid). Listrik = tanpa mesin (mis. Ioniq 5, Air ev)."),
                Varian(TRANSMISI, listOf(MANUAL, AT_V, CVT_V, DCT_V), lama = mapOf("Otomatis" to AT_V), sembunyiJika = BAHAN_BAKAR to LISTRIK,
                    ket = "Tidak yakin? Lihat brosur / buku manual. Banyak matic Toyota, Daihatsu, Honda & Suzuki terbaru pakai CVT."),
            ),
            kendaraan = true,
        ),
        Kategori(
            "SEPEDA", "Sepeda",
            listOf("Jenis", "Ukuran rangka", "Nomor rangka"),
            listOf(
                TemplateJadwal("Lumasin rantai", tiapHari = BLN, grup = "Perawatan", saran = true),
                TemplateJadwal("Cek rem & ban", tiapHari = BLN, grup = "Perawatan", saran = true),
                TemplateJadwal("Setel ulang (tune up)", tiapHari = 6 * BLN, grup = "Perawatan", saran = true),
            ),
        ),
        Kategori(
            "RUMAH", "Rumah",
            listOf("Alamat", "Luas tanah (m²)", "Luas bangunan (m²)", "Tahun bangun", "Milik atau sewa", "Daya listrik (VA)"),
            listOf(
                TemplateJadwal("Cek atap & genteng bocor", tiapHari = THN, grup = "Atap & air hujan", ket = "Paling pas sebelum musim hujan"),
                TemplateJadwal("Bersihin talang", tiapHari = 6 * BLN, grup = "Atap & air hujan", ket = "Tiap 2 bulan kalau dekat pohon tinggi"),
                TemplateJadwal("Kuras toren / tandon air", tiapHari = 6 * BLN, grup = "Air bersih", ket = "Lebih sering kalau air kuning/keruh"),
                TemplateJadwal("Ganti filter air", tiapHari = 6 * BLN, dipilihAwal = false, grup = "Air bersih"),
                TemplateJadwal("Servis pompa air", tiapHari = THN, grup = "Air bersih", saran = true),
                TemplateJadwal("Cek bocor pipa & keran", tiapHari = BLN, dipilihAwal = false, grup = "Air bersih"),
                TemplateJadwal("Cek water heater", tiapHari = THN, dipilihAwal = false, grup = "Air bersih"),
                TemplateJadwal("Sedot septic tank", tiapHari = 3 * THN, grup = "Pembuangan", ket = "Umumnya tiap 2–3 tahun"),
                TemplateJadwal("Bersihin saluran air / got", tiapHari = BLN, dipilihAwal = false, grup = "Pembuangan", saran = true),
                TemplateJadwal("Cek instalasi listrik & MCB", tiapHari = THN, grup = "Listrik & gas", saran = true, ket = "Instalasi > 15 tahun sebaiknya diperiksa ulang (SLO)"),
                TemplateJadwal("Ganti selang & regulator gas", tiapHari = 2 * THN, grup = "Listrik & gas", saran = true, ket = "Pakai yang ber-SNI; cek tiap ganti tabung"),
                TemplateJadwal("Ganti baterai detektor asap", tiapHari = THN, dipilihAwal = false, grup = "Listrik & gas"),
                TemplateJadwal("Cek rayap", tiapHari = THN, grup = "Struktur", ket = "Perlindungan anti rayap umumnya 3–5 tahun"),
                TemplateJadwal("Cat ulang luar", tiapHari = 5 * THN, dipilihAwal = false, grup = "Struktur", ket = "Jangan pas musim hujan"),
                TemplateJadwal("Cat ulang dalam", tiapHari = 5 * THN, dipilihAwal = false, grup = "Struktur"),
                TemplateJadwal("Pangkas pohon", tiapHari = THN, dipilihAwal = false, grup = "Halaman", saran = true),
            ),
            dokumen = listOf(JenisDokumen.PBB, JenisDokumen.ASURANSI, JenisDokumen.SEWA),
        ),
        Kategori(
            "ISI_RUMAH", "Isi Rumah",
            listOf("Kapasitas atau ukuran", "Daya listrik (W)"),
            listOf(
                TemplateJadwal("Cuci AC", tiapHari = 3 * BLN, grup = "AC", untuk = setOf("AC"), ket = "Tiap 2 bulan kalau ruangan berdebu"),
                TemplateJadwal("Bersihin filter AC", tiapHari = BLN, grup = "AC", untuk = setOf("AC"), saran = true),
                TemplateJadwal("Cek tekanan freon", tiapHari = 6 * BLN, grup = "AC", untuk = setOf("AC"), ket = "Freon awet 5–10 tahun; sering habis = bocor"),
                TemplateJadwal("Bersihin kulkas & kondensor", tiapHari = 3 * BLN, grup = "Kulkas", untuk = setOf("Kulkas")),
                TemplateJadwal("Bersihin tabung mesin cuci", tiapHari = BLN, grup = "Mesin cuci", untuk = setOf("Mesin cuci"), saran = true),
                TemplateJadwal("Bersihin filter mesin cuci", tiapHari = 2 * BLN, grup = "Mesin cuci", untuk = setOf("Mesin cuci")),
                TemplateJadwal("Bersihin dispenser", tiapHari = BLN, grup = "Dapur", untuk = setOf("Dispenser")),
                TemplateJadwal("Bersihin kompor & cek selang", tiapHari = BLN, grup = "Dapur", untuk = setOf("Kompor"), saran = true),
                TemplateJadwal("Ganti filter HEPA penyedot debu", tiapHari = 6 * BLN, grup = "Kebersihan", untuk = setOf("Penyedot debu")),
                TemplateJadwal("Ganti filter air purifier", tiapHari = THN, grup = "Kebersihan", untuk = setOf("Air purifier")),
            ),
            varian = listOf(Varian("Jenis barang", listOf("AC", "Kulkas", "Mesin cuci", "Dispenser", "Kompor", "Penyedot debu", "Air purifier", "Lainnya"))),
        ),
        Kategori(
            "HOBI", "Peralatan & Hobi",
            listOf("Spesifikasi"),
            emptyList(),
        ),
        Kategori("LAIN", "Lain-lain", emptyList(), emptyList()),
    )

    private val peta by lazy { semua.associateBy { it.key } }
    fun cari(key: String): Kategori = peta[key] ?: semua.last()

    const val KUNCI_NOPOL = "Nomor polisi"
}
