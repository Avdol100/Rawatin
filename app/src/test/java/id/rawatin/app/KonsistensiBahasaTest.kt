package id.rawatin.app

import id.rawatin.app.domain.Bahasa
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Penjaga konsistensi bahasa: semua teks yang tampil ke pengguna (diambil langsung dari kode)
 * harus punya terjemahan Inggris. Kalau ada teks baru yang lupa diterjemahkan, tes ini gagal
 * dan menyebut teksnya, jadi tidak ada layar yang bahasanya campur.
 */
class KonsistensiBahasaTest {
    private val akar = File("src/main/java/id/rawatin/app")
    private val lewatiBerkas = setOf("Daos.kt", "Entities.kt", "Theme.kt", "Nav.kt", "Ikon.kt", "Foto.kt", "AppDatabase.kt", "Bahasa.kt", "Siber.kt")

    /** Teks yang sengaja tidak diterjemahkan: contoh nama, catatan sumber, nama berkas, kata serapan yang sama. */
    private val bolehUtuh = setOf(
        "Vario Merah", "Laptop Kerja", "Rumah Utama", "Update km", "Dispenser", "Air purifier", "Data",
        "Auto2000: 40.000–50.000 km. Fortuner & Pajero Sport 8AT: 100.000 km",
        "foto/{0}", "foto/", "BACA_SAYA.txt", ".files", "pengingat-harian", "rawatin.",
    )

    /** Kata yang memang sama di dua bahasa, satuan, atau bukan teks layar. */
    private val boleh = setOf(
        "Rawatin", "km", "Km", "ok", "Rp", "cc", "AC", "TV", "STNK", "BPKB", "SIM", "PBB", "KIR", "CVT", "ATF", "DCT", "LED",
        "Indonesia", "English", "Email", "Online", "Info", "Status", "Model", "Total", "Diesel", "Hybrid", "Manual", "Sport", "Laptop", "Printer", "Router",
    )

    @After fun balik() = Bahasa.setel(Bahasa.ID)

    /** Semua literal string Kotlin di luar komentar; $x dan ${...} jadi {0},{1}. */
    private fun literal(src: String): List<String> {
        val out = ArrayList<String>(); var i = 0; val n = src.length
        while (i < n) {
            when {
                src.startsWith("//", i) -> { val j = src.indexOf('\n', i); i = if (j < 0) n else j }
                src.startsWith("/*", i) -> { val j = src.indexOf("*/", i); i = if (j < 0) n else j + 2 }
                src.startsWith("\"\"\"", i) -> { val j = src.indexOf("\"\"\"", i + 3); i = if (j < 0) n else j + 3 }
                src[i] == '\'' -> { var j = i + 1; while (src[j] != '\'') j += if (src[j] == '\\') 2 else 1; i = j + 1 }
                src[i] == '"' -> {
                    var j = i + 1; var arg = 0; val b = StringBuilder()
                    while (src[j] != '"') {
                        if (src[j] == '\\') { b.append(when (src[j + 1]) { 'n' -> '\n'; 't' -> '\t'; else -> src[j + 1] }); j += 2 }
                        else if (src[j] == '$' && src[j + 1] == '{') {
                            var d = 1; var k = j + 2
                            while (d > 0) {
                                when (src[k]) {
                                    '{' -> d++
                                    '}' -> d--
                                    '"' -> { k++; while (src[k] != '"') k += if (src[k] == '\\') 2 else 1 }
                                }
                                k++
                            }
                            b.append("{${arg++}}"); j = k
                        } else if (src[j] == '$' && (src[j + 1].isLetter() || src[j + 1] == '_')) {
                            var k = j + 1; while (src[k].isLetterOrDigit() || src[k] == '_' || src[k] == '.') k++
                            if (src[k - 1] == '.') k--
                            b.append("{${arg++}}"); j = k
                        } else { b.append(src[j]); j++ }
                    }
                    out += b.toString(); i = j + 1
                }
                else -> i++
            }
        }
        return out
    }

    private fun teksLayar(): Map<String, String> {
        val hasil = LinkedHashMap<String, String>()
        akar.walkTopDown().filter { it.extension == "kt" && it.name !in lewatiBerkas }.forEach { f ->
            literal(f.readText()).forEach { s ->
                val t = s.trim()
                if (!Regex("[a-z]").containsMatchIn(t)) return@forEach
                if (Regex("[A-Z0-9_]+").matches(t) || Regex("[a-z_]+").matches(t) || Regex("[a-z]+[A-Z][A-Za-z]*").matches(t)) return@forEach  // kunci internal
                if (Regex("yyyy|MMM|application/|image/|text/|\\.zip|\\.json|\\.csv|\\.db|\\.jpg|content://|https?://|%0\\d|id-ID|SELECT |INSERT |UPDATE |rawatin_|android\\.|tnum").containsMatchIn(t)) return@forEach
                if (Regex("\\{\\d\\}").matches(t)) return@forEach
                hasil.putIfAbsent(s, f.name)
            }
        }
        return hasil
    }

    /** Bagian teks yang masih sama persis setelah diterjemahkan dan mengandung kata (bukan angka/satuan). */
    private fun belumDiterjemahkan(): List<String> {
        val teks = File("src/main/assets/en.json").readText()
        Bahasa.muat(kotlinx.serialization.json.Json.decodeFromString<Map<String, String>>(teks))
        Bahasa.setel(Bahasa.EN)
        val kata = Regex("[A-Za-z]{3,}")
        return teksLayar().filterKeys { it !in bolehUtuh }.mapNotNull { (s, berkas) ->
            val contoh = s.replace(Regex("\\{\\d\\}"), "7")
            val en = Bahasa.tr(contoh)
            val sisa = kata.findAll(contoh).map { it.value }.filter { it !in boleh }.toList()
            val namaDaerah = berkas == "Nopol.kt" && !Regex("timur|barat|dsk").containsMatchIn(s)
            if (en == contoh && sisa.isNotEmpty() && !namaDaerah) "$berkas: $s" else null
        }
    }

    /** Mode Indonesia tidak boleh berisi kalimat Inggris: kata-kata ini tidak boleh ada di teks sumber. */
    @Test fun teksIndonesiaTidakDisisipiInggris() {
        val terlarang = Regex("\\b(free|forever|slay|settings|delete|cancel|save|loading|please|welcome|continue|the|your|and)\\b", RegexOption.IGNORE_CASE)
        val nyelip = teksLayar().filter { (s, _) -> terlarang.containsMatchIn(s) && s !in bolehUtuh }.map { "${it.value}: ${it.key}" }
        assertTrue("Teks sumber (Indonesia) berisi kata Inggris:\n" + nyelip.joinToString("\n"), nyelip.isEmpty())
    }

    @Test fun teksTersimpanHurufKecilIkutDiterjemahkan() {
        val teks = File("src/main/assets/en.json").readText()
        Bahasa.muat(kotlinx.serialization.json.Json.decodeFromString<Map<String, String>>(teks))
        Bahasa.setel(Bahasa.EN)
        val hasil = Bahasa.tr("Dari cek bulanan: tekanan angin & kondisi ban, level / warna oli mesin")
        assertTrue(hasil, hasil.startsWith("From monthly check: ") && !hasil.contains("ban") && !hasil.contains("oli") && !hasil.contains("warna"))
    }

    @Test fun semuaTeksLayarPunyaTerjemahan() {
        val kurang = belumDiterjemahkan()
        File("build").mkdirs()
        File("build/teks-belum-diterjemahkan.txt").writeText(kurang.joinToString("\n"))
        assertTrue("Teks berikut belum ada di assets/en.json:\n" + kurang.joinToString("\n"), kurang.isEmpty())
    }
}
