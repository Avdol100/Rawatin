package id.rawatin.app

import android.app.Application
import android.content.Context
import id.rawatin.app.data.AppDatabase
import id.rawatin.app.data.Repo
import id.rawatin.app.domain.Bahasa
import id.rawatin.app.notif.Notif
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Rawatin jalan 100% di HP: tidak ada server, tidak ada akun, tidak ada izin internet.
 * Semua data ada di basis data lokal (Room) dan folder foto aplikasi.
 */
class RawatinApp : Application() {

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val db: AppDatabase by lazy { AppDatabase.build(this) }
    val repo: Repo by lazy { Repo(db) }

    val prefs by lazy { getSharedPreferences("rawatin", Context.MODE_PRIVATE) }

    override fun onCreate() {
        super.onCreate()
        // Kamus Inggris (teks asli di kode = Indonesia)
        runCatching {
            val json = assets.open("en.json").bufferedReader().use { it.readText() }
            Bahasa.muat(kotlinx.serialization.json.Json.decodeFromString<Map<String, String>>(json))
        }
        Bahasa.setel(prefs.getString("bahasa", Bahasa.ID) ?: Bahasa.ID)
        Notif.siapkanKanal(this)
        Notif.jadwalkanHarian(this)
        appScope.launch { runCatching { repo.segarkanTugas() } }
    }
}
