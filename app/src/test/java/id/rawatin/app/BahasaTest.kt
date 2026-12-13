package id.rawatin.app

import id.rawatin.app.domain.Bahasa
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class BahasaTest {
    private fun muatKamus() {
        val teks = File("src/main/assets/en.json").readText()
        Bahasa.muat(kotlinx.serialization.json.Json.decodeFromString<Map<String, String>>(teks))
    }

    @After fun balik() = Bahasa.setel(Bahasa.ID)

    @Test fun indonesiaTidakDiubah() {
        muatKamus(); Bahasa.setel(Bahasa.ID)
        assertEquals("Servis berkala", Bahasa.tr("Servis berkala"))
    }

    @Test fun inggrisPakaiKamusDanPola() {
        muatKamus(); Bahasa.setel(Bahasa.EN)
        assertEquals("Periodic service", Bahasa.tr("Servis berkala"))
        assertEquals("in 3 days", Bahasa.tr("3 hari lagi"))
        // gabungan dengan pemisah
        assertEquals("Car • Diesel", Bahasa.tr("Mobil • Diesel"))
        assertEquals("Not soon  2", Bahasa.tr("Masih lama  2"))
        assertEquals("1 item", Bahasa.tr("1 barang"))
        assertEquals("BRAKES", Bahasa.tr("REM"))
        // nama buatan pengguna tidak ikut diubah
        assertEquals("Vario Merah", Bahasa.tr("Vario Merah"))
    }

    @Test fun semuaPolaPunyaPenandaSama() {
        val teks = File("src/main/assets/en.json").readText()
        val peta = kotlinx.serialization.json.Json.decodeFromString<Map<String, String>>(teks)
        val r = Regex("\\{\\d+\\}")
        peta.forEach { (k, v) -> assertEquals(k, r.findAll(k).map { it.value }.toSet(), r.findAll(v).map { it.value }.toSet()) }
    }
}
