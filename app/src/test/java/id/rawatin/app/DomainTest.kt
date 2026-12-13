package id.rawatin.app

import id.rawatin.app.domain.Fmt
import id.rawatin.app.domain.Jadwal
import id.rawatin.app.domain.Jadwal.Pembacaan
import id.rawatin.app.domain.JenisDokumen
import id.rawatin.app.domain.Pengingat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JadwalTest {
    private val hariIni = 20_000L

    @Test fun waktuSaja() {
        assertEquals(hariIni + 30, Jadwal.jatuhTempo(hariIni - 60, null, 90, null, emptyList(), hariIni))
    }

    @Test fun kmDitaksirDariRataRata() {
        // 1.000 km dalam 50 hari = 20 km/hari. Ganti oli tiap 2.000 km dari 10.000 → target 12.000.
        val bacaan = listOf(Pembacaan(hariIni - 50, 10_000), Pembacaan(hariIni, 11_000))
        assertEquals(hariIni + 50, Jadwal.jatuhTempo(hariIni - 50, 10_000, null, 2_000, bacaan, hariIni))
    }

    @Test fun manaYangDuluan() {
        val bacaan = listOf(Pembacaan(hariIni - 50, 10_000), Pembacaan(hariIni, 11_000))
        // waktu: 60 hari sejak -50 = +10 ; km: +50 → yang dipakai +10 (A-05)
        assertEquals(hariIni + 10, Jadwal.jatuhTempo(hariIni - 50, 10_000, 60, 2_000, bacaan, hariIni))
    }

    @Test fun kmSudahLewatBerartiHariIni() {
        val bacaan = listOf(Pembacaan(hariIni - 10, 10_000), Pembacaan(hariIni, 12_500))
        assertEquals(hariIni, Jadwal.jatuhTempo(hariIni - 10, 10_000, null, 2_000, bacaan, hariIni))
    }

    @Test fun kmTanpaDataTidakBisaDihitung() {
        assertNull(Jadwal.jatuhTempo(hariIni, null, null, 2_000, emptyList(), hariIni))
    }

    @Test fun tugasDibuat7HariSebelum() {
        assertTrue(Jadwal.perluBuatTugas(hariIni + 7, hariIni))
        assertFalse(Jadwal.perluBuatTugas(hariIni + 8, hariIni))
        assertTrue(Jadwal.perluBuatTugas(hariIni - 3, hariIni))
    }

    @Test fun meterTidakBolehMundur() {
        assertFalse(Jadwal.meterSah(900, 1_000, false))
        assertTrue(Jadwal.meterSah(900, 1_000, true))
        assertTrue(Jadwal.meterSah(1_000, 1_000, false))
    }
}

class PengingatTest {
    private val h = 20_000L

    private fun tugas(sisa: Long, status: String = "AKTIF") = Pengingat.TugasIn("t$sisa", "Ganti oli", "Vario", h + sisa, status)

    @Test fun tugas7HariHariHDanTiap3HariTelat() {
        val kirim = listOf(7L, 0L, -3L, -6L)
        val diam = listOf(6L, 1L, -1L, -2L, -4L)
        kirim.forEach { assertEquals("sisa $it", 1, Pengingat.hariIni(h, listOf(tugas(it)), emptyList(), emptyList()).size) }
        diam.forEach { assertEquals("sisa $it", 0, Pengingat.hariIni(h, listOf(tugas(it)), emptyList(), emptyList()).size) }
    }

    @Test fun barangDisimpanTidakDapatPengingatTugasTapiDokumenTetap() {
        val t = Pengingat.hariIni(h, listOf(tugas(0, "DISIMPAN")), listOf(Pengingat.DokumenIn("d", JenisDokumen.PAJAK, "Vario", h + 7, "DISIMPAN")), emptyList())
        assertEquals(1, t.size)
        assertEquals(Pengingat.Jenis.DOKUMEN, t.first().jenis)
    }

    @Test fun barangDilepasDiamTotal() {
        val t = Pengingat.hariIni(h, listOf(tugas(0, "DILEPAS")), listOf(Pengingat.DokumenIn("d", JenisDokumen.PAJAK, "Vario", h, "DILEPAS")), emptyList())
        assertTrue(t.isEmpty())
    }

    @Test fun garansiHanya30Hari() {
        val d = { sisa: Long -> Pengingat.DokumenIn("g$sisa", JenisDokumen.GARANSI, "Laptop", h + sisa, "AKTIF") }
        assertEquals(1, Pengingat.hariIni(h, emptyList(), listOf(d(30)), emptyList()).size)
        assertEquals(0, Pengingat.hariIni(h, emptyList(), listOf(d(7)), emptyList()).size)
    }

    @Test fun meterTidakDiisi30HariLaluTiap14() {
        val m = { umur: Long -> Pengingat.MeterIn("a", "Vario", h - umur, "AKTIF") }
        // km wajib tiap minggu: hari ke-7, 14, 21 diingatkan; hari ke-6 dan 8 diam
        assertEquals(0, Pengingat.hariIni(h, emptyList(), emptyList(), listOf(m(6))).size)
        assertEquals(1, Pengingat.hariIni(h, emptyList(), emptyList(), listOf(m(7))).size)
        assertEquals(0, Pengingat.hariIni(h, emptyList(), emptyList(), listOf(m(8))).size)
        assertEquals(1, Pengingat.hariIni(h, emptyList(), emptyList(), listOf(m(14))).size)
    }

    @Test fun digabungJadiSatu() {
        val b = Pengingat.hariIni(h, (1..7).map { tugas(0).copy(id = "x$it") }, emptyList(), emptyList())
        val (judul, isi) = Pengingat.ringkas(b)!!
        assertEquals("7 hal butuh perhatianmu", judul)
        assertTrue(isi.endsWith("+2 lainnya"))
    }
}

class FormatTest {
    @Test fun rupiahDanAngka() {
        assertEquals("Rp150.000", Fmt.rupiah(150_000))
        assertEquals(150_000L, Fmt.parseAngka("Rp 150.000"))
    }

    @Test fun relatif() {
        assertEquals("hari ini", Fmt.relatif(10, 10))
        assertEquals("besok", Fmt.relatif(11, 10))
        assertEquals("telat 3 hari", Fmt.relatif(7, 10))
        assertEquals("30 hari lagi", Fmt.relatif(40, 10))
        assertEquals("4 bln lagi", Fmt.relatif(130, 10))
        assertEquals("2 thn lagi", Fmt.relatif(10 + 828, 10))
    }
}

class NopolTest {
    @org.junit.Test fun rapikanDanWilayah() {
        org.junit.Assert.assertEquals("B 1234 XYZ", id.rawatin.app.domain.Nopol.rapikan("b1234xyz"))
        org.junit.Assert.assertEquals("AB 77 KL", id.rawatin.app.domain.Nopol.rapikan(" ab-77 kl "))
        org.junit.Assert.assertTrue(id.rawatin.app.domain.Nopol.sah("D 1 A"))
        org.junit.Assert.assertFalse(id.rawatin.app.domain.Nopol.sah("1234 B"))
        org.junit.Assert.assertEquals("DI Yogyakarta", id.rawatin.app.domain.Nopol.wilayah("AB 1234 CD"))
        org.junit.Assert.assertTrue(id.rawatin.app.domain.Nopol.wilayah("B 1 A")!!.contains("Bekasi"))
    }

    @org.junit.Test fun rutinMingguanBulanan() {
        val h = 20_000L
        val m = { km: Long?, cek: Long?, daftar: Long -> id.rawatin.app.domain.Pengingat.MeterIn("a", "NMAX", km, "AKTIF", daftar, cek) }
        val jalan = { x: id.rawatin.app.domain.Pengingat.MeterIn -> id.rawatin.app.domain.Pengingat.hariIni(h, emptyList(), emptyList(), listOf(x)).map { it.jenis } }
        // baru daftar 7 hari lalu, km belum pernah diisi -> diingatkan isi km
        org.junit.Assert.assertEquals(listOf(id.rawatin.app.domain.Pengingat.Jenis.METER), jalan(m(null, null, h - 7)))
        // km rajin diisi, tapi 30 hari belum cek bulanan -> cek bulanan
        org.junit.Assert.assertEquals(listOf(id.rawatin.app.domain.Pengingat.Jenis.CEK_BULANAN), jalan(m(h - 2, null, h - 30)))
        // cek bulanan telat 37 hari -> diulang seminggu kemudian
        org.junit.Assert.assertEquals(listOf(id.rawatin.app.domain.Pengingat.Jenis.CEK_BULANAN), jalan(m(h - 2, h - 37, h - 100)))
        org.junit.Assert.assertTrue(jalan(m(h - 2, h - 33, h - 100)).isEmpty())
        val s = id.rawatin.app.domain.Rutin.status(h, h - 50, h - 9, h - 12)
        org.junit.Assert.assertTrue(s.kmTelat && !s.cekTelat)
        org.junit.Assert.assertEquals(-2L, s.sisaKm)
        fun m(v: String) = mapOf("Jenis motor" to v)
        org.junit.Assert.assertTrue(id.rawatin.app.domain.Rutin.daftarCek("MOTOR", m("Kopling / manual")).any { it.kunci == "rantai" })
        org.junit.Assert.assertTrue(id.rawatin.app.domain.Rutin.daftarCek("MOTOR", m("Bebek")).let { c -> c.any { it.kunci == "rantai" } && c.none { it.kunci == "radiator" } })
        org.junit.Assert.assertTrue(id.rawatin.app.domain.Rutin.daftarCek("MOTOR", m("Motor besar 250cc+")).any { it.kunci == "radiator" })
        org.junit.Assert.assertTrue(id.rawatin.app.domain.Rutin.daftarCek("MOTOR", m("Matic")).none { it.kunci == "rantai" })
        // motor listrik: tanpa oli & aki starter, ada baterai
        id.rawatin.app.domain.Rutin.daftarCek("MOTOR", m("Listrik")).let { c -> org.junit.Assert.assertTrue(c.none { it.kunci == "oli" } && c.any { it.kunci == "baterai" }) }
        // mobil: listrik tanpa oli, diesel ada indikator air solar, hybrid ada kipas baterai
        fun mb(bb: String) = id.rawatin.app.domain.Rutin.daftarCek("MOBIL", mapOf("Bahan bakar" to bb)).map { it.kunci }
        org.junit.Assert.assertTrue("oli" !in mb("Listrik") && "baterai" in mb("Listrik"))
        org.junit.Assert.assertTrue("air_solar" in mb("Diesel") && "air_solar" !in mb("Bensin"))
        org.junit.Assert.assertTrue("hybrid" in mb("Hybrid") && "oli" in mb("Hybrid"))
    }

    @org.junit.Test fun pajakIkutTanggalStnk() {
        val d = { s: String -> java.time.LocalDate.parse(s).toEpochDay() }
        val f = id.rawatin.app.domain.PajakKendaraan::pajakBerikut
        // STNK s.d. 20 Mar 2029, hari ini 13 Des 2026 -> pajak berikut 20 Mar 2027
        org.junit.Assert.assertEquals(d("2027-03-20"), f(d("2029-03-20"), d("2026-12-13")))
        // tanggalnya belum lewat tahun ini
        org.junit.Assert.assertEquals(d("2026-12-20"), f(d("2028-12-20"), d("2026-12-13")))
        // tahun terakhir = tanggal STNK itu sendiri
        org.junit.Assert.assertEquals(d("2027-02-01"), f(d("2027-02-01"), d("2026-12-13")))
    }

    @org.junit.Test fun sukuCadangIkutVarian() {
        val motor = id.rawatin.app.domain.Kategoris.cari("MOTOR")
        val matic = motor.jadwalUntuk("Matic").map { it.judul }
        val kopling = motor.jadwalUntuk("Kopling / manual").map { it.judul } // nilai lama -> Sport kopling
        val moge = motor.jadwalUntuk("Motor besar 250cc+")
        val bebek = motor.jadwalUntuk("Bebek").map { it.judul }
        org.junit.Assert.assertEquals(5_000, moge.single { it.judul == "Ganti oli mesin" }.tiapKm)
        org.junit.Assert.assertEquals(3_000, motor.jadwalUntuk("Sport kopling <250cc").single { it.judul == "Ganti oli mesin" }.tiapKm)
        org.junit.Assert.assertTrue("Sinkron throttle body" in moge.map { it.judul } && "Ganti V-belt" !in bebek && "Lumasin & setel rantai" in bebek)
        // tiap jenis cuma punya satu versi tiap item
        listOf("Matic", "Bebek", "Sport kopling <250cc", "Motor besar 250cc+").forEach { v ->
            val j = motor.jadwalUntuk(v).map { it.judul }
            org.junit.Assert.assertEquals(v, j.size, j.toSet().size)
        }
        org.junit.Assert.assertTrue("Ganti V-belt" in matic && "Ganti V-belt" !in kopling)
        org.junit.Assert.assertTrue("Ganti gir set (rantai & gir)" in kopling && "Ganti gir set (rantai & gir)" !in matic)
        org.junit.Assert.assertTrue("Ganti oli mesin" in matic && "Ganti oli mesin" in kopling)
        val mobil = id.rawatin.app.domain.Kategoris.cari("MOBIL")
        fun mobilJ(bb: String, tr: String? = null) = mobil.jadwalUntuk(mobil.bersihkan(listOfNotNull("Bahan bakar" to bb, tr?.let { "Transmisi" to it }).toMap())).map { it.judul }
        // tiap kombinasi cuma punya satu versi tiap item
        listOf("Bensin", "Diesel", "Hybrid").forEach { bb -> listOf("Manual", "Matic AT", "Matic CVT", "Matic DCT").forEach { tr ->
            val j = mobilJ(bb, tr); org.junit.Assert.assertEquals("$bb/$tr", j.size, j.toSet().size)
        } }
        // mobil listrik: tanpa oli mesin, busi, oli transmisi
        val ev = mobilJ("Listrik", "Manual")
        org.junit.Assert.assertTrue(ev.none { it.startsWith("Ganti oli mesin") || it.startsWith("Ganti busi") || it.startsWith("Ganti oli transmisi") })
        org.junit.Assert.assertTrue(ev.any { "baterai" in it.lowercase() })
        // diesel: filter solar, tanpa busi; bensin: busi, tanpa filter solar
        org.junit.Assert.assertTrue(mobilJ("Diesel", "Manual").let { "Ganti filter solar" in it && it.none { j -> j.startsWith("Ganti busi") } })
        org.junit.Assert.assertTrue(mobilJ("Bensin", "Manual").let { "Ganti filter solar" !in it && it.any { j -> j.startsWith("Ganti busi") } })
        // transmisi: CVT punya oli CVT sendiri, bukan ATF
        org.junit.Assert.assertTrue(mobilJ("Bensin", "Matic CVT").any { "CVT" in it } && mobilJ("Bensin", "Matic CVT").none { "ATF" in it })
        org.junit.Assert.assertTrue(mobilJ("Bensin", "Matic AT").any { "ATF" in it })
        // data lama: transmisi "Otomatis" -> Matic AT, bahan bakar teks bebas ditebak
        org.junit.Assert.assertEquals(mapOf("Bahan bakar" to "Diesel", "Transmisi" to "Matic AT"), mobil.pilihanDari(mapOf("Bahan bakar" to "Solar", "Transmisi" to "Otomatis")))
        org.junit.Assert.assertEquals(mapOf("Bahan bakar" to "Listrik"), mobil.pilihanDari(mapOf("Bahan bakar" to "Listrik", "Transmisi" to "Manual")))
        org.junit.Assert.assertTrue(id.rawatin.app.domain.Kategoris.cari("ISI_RUMAH").jadwalUntuk(null).isEmpty())
    }
}
