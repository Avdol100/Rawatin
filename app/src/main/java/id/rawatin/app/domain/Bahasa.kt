package id.rawatin.app.domain

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.concurrent.ConcurrentHashMap

/**
 * Bahasa tampilan: Indonesia (asli di kode) atau Inggris (kamus assets/en.json).
 * Semua teks layar lewat [tr] (komponen Text milik aplikasi memanggilnya), jadi data yang
 * tersimpan tetap berbahasa Indonesia dan cuma tampilannya yang diterjemahkan.
 * Kunci berisi {0},{1} = pola untuk teks yang ada angkanya/namanya, mis. "{0} hari lagi".
 */
object Bahasa {
    const val ID = "id"
    const val EN = "en"

    var inggris by mutableStateOf(false)
        private set

    private var kamus: Map<String, String> = emptyMap()
    private var pola: List<Pair<Regex, String>> = emptyList()
    /** Untuk teks yang ditampilkan HURUF BESAR, mis. judul kelompok "KELISTRIKAN". */
    private var kamusBesar: Map<String, String> = emptyMap()
    private val cache = ConcurrentHashMap<String, String>()
    private val tanda = Regex("\\{\\d+\\}")
    /** "1 items" -> "1 item" (bahasa Indonesia tidak punya bentuk jamak). */
    private val tunggal = Regex("\\b(1) (item|day|task|document|schedule|month|year|problem|report|photo|part)s\\b")

    fun muat(peta: Map<String, String>) {
        val (p, biasa) = peta.entries.partition { tanda.containsMatchIn(it.key) }
        kamus = biasa.associate { it.key to it.value }
        kamusBesar = kamus.entries.associate { it.key.uppercase() to it.value.uppercase() }
        // pola yang teks tetapnya paling panjang dicoba duluan (paling spesifik)
        pola = p.sortedByDescending { it.key.replace(tanda, "").length }
            .filter { it.key.replace(tanda, "").isNotBlank() }
            .map { (k, v) -> Regex(k.split(tanda).joinToString("(.+?)") { Regex.escape(it) }, RegexOption.DOT_MATCHES_ALL) to v }
        cache.clear()
    }

    fun setel(kode: String) {
        inggris = kode == EN
        cache.clear()
    }

    fun tr(s: String): String {
        if (!inggris || s.isBlank()) return s
        return cache.getOrPut(s) { tunggal.replace(terjemah(s, 0), "$1 $2") }
    }

    private fun terjemah(s: String, d: Int): String {
        kamus[s]?.let { return it }
        val t = s.trim()
        if (t.isEmpty()) return s
        if (t != s) kamus[t]?.let { return s.replace(t, it) }
        if (t == t.uppercase()) kamusBesar[t]?.let { return s.replace(t, it) }
        // teks yang disimpan dengan huruf kecil di depan, mis. "ban kurang angin" di catatan kerusakan
        val kap = t.replaceFirstChar { it.uppercase() }
        if (kap != t) kamus[kap]?.let { en -> return s.replace(t, en.replaceFirstChar { it.lowercase() }) }
        if (d > 4) return s
        for ((re, en) in pola) {
            val m = re.matchEntire(s) ?: continue
            var o = en
            m.groupValues.drop(1).forEachIndexed { i, g -> o = o.replace("{$i}", terjemah(g, d + 1)) }
            return o
        }
        // gabungan, mis. "Mobil • Diesel • Matic AT" atau "10.000 km / 6 bulan"
        for (sep in listOf("\n", "  ", " • ", ": ", ", ", " / ", ". ")) {
            if (sep in s) return s.split(sep).joinToString(sep) { terjemah(it, d + 1) }
        }
        return s
    }
}
