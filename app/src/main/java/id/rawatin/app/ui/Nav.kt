package id.rawatin.app.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf

sealed interface Layar {
    data object Beranda : Layar
    data object DaftarAset : Layar
    data object DaftarTugas : Layar
    data object Lainnya : Layar
    data class AsetBaru(val kategori: String? = null) : Layar
    data class AsetDetail(val id: String) : Layar
    data class AsetUbah(val id: String) : Layar
    data object Rusak : Layar
    /** Halaman lapor kerusakan. asetId terisi = dibuka dari halaman barang itu (barang tidak perlu dipilih lagi). */
    data class LaporRusak(val asetId: String? = null) : Layar
    data object Dokumen : Layar
    data object Laporan : Layar
    data object Arsip : Layar
    data object Pengaturan : Layar
    data object Bantuan : Layar
    data object Privasi : Layar
}

val tabUtama = listOf(Layar.Beranda, Layar.DaftarAset, Layar.DaftarTugas, Layar.Lainnya)

/** Navigasi ringan tanpa pustaka: tumpukan layar biasa. */
@Stable
class Navigator {
    val tumpukan = mutableStateListOf<Layar>(Layar.Beranda)
    val kini: Layar get() = tumpukan.last()

    fun ke(l: Layar) { tumpukan.add(l) }
    fun tab(l: Layar) { tumpukan.clear(); tumpukan.add(l) }
    fun ganti(l: Layar) { tumpukan.removeAt(tumpukan.lastIndex); tumpukan.add(l) }
    fun kembali(): Boolean {
        if (tumpukan.size <= 1) {
            if (kini != Layar.Beranda) { tab(Layar.Beranda); return true }
            return false
        }
        tumpukan.removeAt(tumpukan.lastIndex); return true
    }
}
