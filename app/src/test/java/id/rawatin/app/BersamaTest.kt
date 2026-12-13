package id.rawatin.app

import id.rawatin.app.data.Asset
import id.rawatin.app.data.MaintenanceLog
import id.rawatin.app.data.MeterReading
import id.rawatin.app.data.StatusAset
import id.rawatin.app.data.Task
import id.rawatin.app.domain.Kategoris
import id.rawatin.app.domain.Rutin
import id.rawatin.app.domain.bacaExtra
import id.rawatin.app.domain.tulisExtra
import id.rawatin.app.ui.TerakhirRutin
import id.rawatin.app.ui.hitungLaporan
import id.rawatin.app.ui.hitungRingkasan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Komponen & hitungan bersama: hasilnya sama dengan cara lama, tapi tidak dikerjakan berulang. */
class BersamaTest {
    private val hari = LocalDate.of(2026, 12, 13).toEpochDay()

    @Test fun extraDibacaSekaliLaluDipakaiBersama() {
        val teks = tulisExtra(mapOf("Nomor polisi" to " B 1 X ", "Kosong" to ""))
        assertEquals("""{"Nomor polisi":"B 1 X"}""", teks)
        val a = bacaExtra(teks); val b = bacaExtra(teks)
        assertEquals(mapOf("Nomor polisi" to "B 1 X"), a)
        assertSame("teks yang sama tidak di-parse ulang", a, b)
        assertEquals(emptyMap<String, String>(), bacaExtra("rusak{"))
        assertEquals(emptyMap<String, String>(), bacaExtra("{}"))
    }

    @Test fun cariKategoriLewatPeta() {
        assertEquals("MOBIL", Kategoris.cari("MOBIL").key)
        assertSame(Kategoris.cari("MOTOR").dokumen, Kategoris.cari("MOBIL").dokumen)
        assertEquals(Kategoris.semua.last().key, Kategoris.cari("TIDAK_ADA").key)
    }

    @Test fun capWaktuMembuatSalinanBaru() {
        val a = Asset(householdId = "h", name = "Motor", categoryKey = "MOTOR", updatedAt = 1)
        val b = a.dicap(99)
        assertEquals(1, a.updatedAt); assertEquals(99, b.updatedAt)
        assertEquals(a.copy(updatedAt = 99), b)
    }

    @Test fun terakhirRutinSamaDenganCaraLama() {
        val log = listOf(
            MaintenanceLog(householdId = "h", assetId = "m", day = hari - 40, work = Rutin.JUDUL_CEK),
            MaintenanceLog(householdId = "h", assetId = "m", day = hari - 3, work = Rutin.JUDUL_CEK),
            MaintenanceLog(householdId = "h", assetId = "m", day = hari - 1, work = "Ganti oli"),
        )
        val meter = listOf(MeterReading(householdId = "h", assetId = "m", day = hari - 2, value = 100),
            MeterReading(householdId = "h", assetId = "m", day = hari - 9, value = 90))
        val a = Asset(id = "m", householdId = "h", name = "Motor", categoryKey = "MOTOR")
        val baru = TerakhirRutin(meter, log).status(a)
        val lama = id.rawatin.app.ui.statusRutin(a, meter.maxOf { it.day }, log.filter { it.work == Rutin.JUDUL_CEK }.maxOf { it.day })
        assertEquals(lama, baru)
    }

    @Test fun ringkasanBeranda() {
        val motor = Asset(id = "m", householdId = "h", name = "Motor", categoryKey = "MOTOR")
        val simpan = Asset(id = "s", householdId = "h", name = "Kulkas lama", categoryKey = "ELEKTRONIK", status = StatusAset.DISIMPAN)
        val tugas = listOf(
            Task(householdId = "h", assetId = "m", title = "Telat", dueDay = hari - 1),
            Task(householdId = "h", assetId = "m", title = "Minggu ini", dueDay = hari + 3),
            Task(householdId = "h", assetId = "s", title = "Barang disimpan", dueDay = hari - 5),
        )
        val log = listOf(MaintenanceLog(householdId = "h", assetId = "m", day = hari, work = "Ganti oli", cost = 50_000),
            MaintenanceLog(householdId = "h", assetId = "m", day = hari - 30, work = "Ganti oli", cost = 40_000))
        val r = hitungRingkasan(listOf(motor, simpan), tugas, emptyList(), emptyList(), log, emptyList(), hari)
        assertEquals(2, r.tugasAktif.size)
        assertEquals(1, r.telat); assertEquals(1, r.mingguIni)
        assertEquals(50_000, r.biayaBulan)
        assertEquals(listOf("m"), r.kendaraan.map { it.id })
    }

    @Test fun laporanSatuJalanSamaDenganCaraLama() {
        val aset = listOf(Asset(id = "m", householdId = "h", name = "Motor", categoryKey = "MOTOR"))
        val log = (0 until 400 step 7).map { MaintenanceLog(householdId = "h", assetId = if (it % 2 == 0) "m" else "x", day = hari - it, work = "Servis", cost = 1000L + it) }
        val peta = aset.associateBy { it.id }
        val lap = hitungLaporan(log, peta, 2026, 2026)
        val logTahun = log.filter { LocalDate.ofEpochDay(it.day).year == 2026 }
        assertEquals(logTahun.sumOf { it.cost }, lap.total)
        assertEquals(logTahun.size, lap.jumlah)
        assertEquals((1..12).map { b -> logTahun.filter { LocalDate.ofEpochDay(it.day).monthValue == b }.sumOf { it.cost } }, lap.perBulan.toList())
        assertEquals(logTahun.groupBy { peta[it.assetId]?.categoryKey ?: "LAIN" }.mapValues { e -> e.value.sumOf { it.cost } }.toList().sortedByDescending { it.second }, lap.perKat)
        assertEquals(listOf(2026, 2025), lap.tahunAda)
        assertNotEquals(0L, lap.total)
        assertTrue(lap.perAset.size <= 5)
    }

    @Test fun saringBarangUntukPemilih() {
        val semua = listOf(
            Asset(id = "1", householdId = "h", name = "Vario Merah", categoryKey = "MOTOR", extraJson = """{"Nomor polisi":"B 1234 XYZ"}"""),
            Asset(id = "2", householdId = "h", name = "avanza", categoryKey = "MOBIL", brand = "Toyota"),
            Asset(id = "3", householdId = "h", name = "NMAX", categoryKey = "MOTOR"),
        )
        assertEquals(listOf("avanza", "NMAX", "Vario Merah"), id.rawatin.app.ui.saringBarang(semua, "", null).map { it.name })
        assertEquals(listOf("NMAX", "Vario Merah"), id.rawatin.app.ui.saringBarang(semua, "", "MOTOR").map { it.name })
        assertEquals(listOf("Vario Merah"), id.rawatin.app.ui.saringBarang(semua, " 1234 ", null).map { it.name })
        assertEquals(listOf("avanza"), id.rawatin.app.ui.saringBarang(semua, "TOYOTA", null).map { it.name })
        assertTrue(id.rawatin.app.ui.saringBarang(semua, "toyota", "MOTOR").isEmpty())
    }
}
