package id.rawatin.app.domain

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object Fmt {
    private val id = Locale.forLanguageTag("id-ID")
    /** Bahasa tanggal ikut pilihan bahasa aplikasi; angka & rupiah tetap format Indonesia. */
    fun lokal(): Locale = if (Bahasa.inggris) Locale.UK else id
    // Dibuat sekali per bahasa lalu dipakai ulang (DateTimeFormatter aman dipakai bersama).
    private val tglId = DateTimeFormatter.ofPattern("d MMM yyyy", id)
    private val tglEn = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.UK)
    private val pendekId = DateTimeFormatter.ofPattern("d MMM", id)
    private val pendekEn = DateTimeFormatter.ofPattern("d MMM", Locale.UK)
    private val tgl get() = if (Bahasa.inggris) tglEn else tglId
    private val tglPendek get() = if (Bahasa.inggris) pendekEn else pendekId
    // NumberFormat tidak aman dipakai bersama antar-thread, jadi satu per thread.
    private val angkaFmt = ThreadLocal.withInitial { NumberFormat.getNumberInstance(id) }

    fun hariIni(): Long = LocalDate.now().toEpochDay()
    /** Waktu (milidetik) ke epochDay zona HP. */
    fun hariDari(millis: Long): Long =
        java.time.Instant.ofEpochMilli(millis).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay()

    fun tanggal(day: Long?): String = day?.let { LocalDate.ofEpochDay(it).format(tgl) } ?: "-"
    fun tanggalPendek(day: Long): String = LocalDate.ofEpochDay(day).format(tglPendek)

    fun rupiah(n: Long?): String {
        if (n == null) return "-"
        return "Rp" + angkaFmt.get()!!.format(n)
    }

    fun angka(n: Long?): String = n?.let { angkaFmt.get()!!.format(it) } ?: "-"

    /** "3 hari lagi", "hari ini", "telat 2 hari" */
    fun relatif(due: Long, today: Long = hariIni()): String {
        val s = due - today
        return when {
            s == 0L -> "hari ini"
            s == 1L -> "besok"
            s >= 365 -> "${s / 365} thn lagi"
            s >= 60 -> "${s / 30} bln lagi"
            s > 1 -> "$s hari lagi"
            s == -1L -> "telat 1 hari"
            else -> "telat ${-s} hari"
        }
    }

    /** Ambil angka dari teks bebas: "Rp 150.000" → 150000. */
    fun parseAngka(s: String): Long? = s.filter { it.isDigit() }.takeIf { it.isNotEmpty() }?.toLongOrNull()

    /** Teks "dd/mm/yyyy" atau "yyyy-mm-dd" → epochDay. */
    fun parseTanggal(s: String): Long? {
        val t = s.trim()
        if (t.isEmpty()) return null
        return runCatching {
            if (t.contains('-')) LocalDate.parse(t).toEpochDay()
            else {
                val p = t.split('/', '.', ' ').filter { it.isNotBlank() }.map { it.toInt() }
                LocalDate.of(p[2], p[1], p[0]).toEpochDay()
            }
        }.getOrNull()
    }

    fun isian(day: Long?): String = day?.let {
        val d = LocalDate.ofEpochDay(it)
        "%02d/%02d/%04d".format(d.dayOfMonth, d.monthValue, d.year)
    } ?: ""
}
