package id.rawatin.app

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import id.rawatin.app.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.rawatin.app.notif.Notif
import id.rawatin.app.ui.Bentuk
import id.rawatin.app.ui.BentukKecil
import id.rawatin.app.ui.kisiSiber
import id.rawatin.app.ui.tepiSiber
import id.rawatin.app.ui.Layar
import id.rawatin.app.ui.Navigator
import id.rawatin.app.ui.layar.LayarArsip
import id.rawatin.app.ui.layar.LayarAsetDetail
import id.rawatin.app.ui.layar.LayarAsetForm
import id.rawatin.app.ui.layar.LayarBantuan
import id.rawatin.app.ui.layar.LayarBeranda
import id.rawatin.app.ui.layar.LayarDaftarAset
import id.rawatin.app.ui.layar.LayarDaftarTugas
import id.rawatin.app.ui.layar.LayarDokumen
import id.rawatin.app.ui.layar.LayarLainnya
import id.rawatin.app.ui.layar.LayarLaporan
import id.rawatin.app.ui.layar.LayarPanduan
import id.rawatin.app.ui.layar.LayarPengaturan
import id.rawatin.app.ui.layar.LayarPrivasi
import id.rawatin.app.ui.layar.LayarRumahBaru
import id.rawatin.app.ui.layar.LayarRusak
import id.rawatin.app.ui.tabUtama
import id.rawatin.app.ui.theme.LocalGaya
import id.rawatin.app.ui.theme.RawatinTheme
import id.rawatin.app.ui.theme.Warna

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as RawatinApp
        setContent {
            var tema by remember { mutableStateOf(app.prefs.getString("tema", "gelap") ?: "gelap") }
            RawatinTheme(tema) {
                Akar(app, onTema = { tema = it; app.prefs.edit().putString("tema", it).apply() })
            }
        }
    }
}

@Composable
private fun Akar(app: RawatinApp, onTema: (String) -> Unit) {
    var panduanBeres by remember { mutableStateOf(app.prefs.getBoolean("panduan", false)) }
    val rumah by app.db.households().watch().collectAsState(initial = null)
    var cekRumah by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { app.db.households().get(); cekRumah = true }

    when {
        !panduanBeres -> LayarPanduan { app.prefs.edit().putBoolean("panduan", true).apply(); panduanBeres = true }
        !cekRumah -> Box(Modifier.fillMaxSize().background(LocalGaya.current.latar))
        rumah == null -> LayarRumahBaru(app) {}
        else -> Utama(app, onTema, onKeluar = {})
    }
}

@Composable
private fun Utama(app: RawatinApp, onTema: (String) -> Unit, onKeluar: () -> Unit) {
    val nav = remember { Navigator() }
    val g = LocalGaya.current

    // Izin pemberitahuan (Android 13+), diminta sekali saat pertama masuk.
    val izin = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 && !Notif.boleh(app) && !app.prefs.getBoolean("izinDiminta", false)) {
            app.prefs.edit().putBoolean("izinDiminta", true).apply()
            izin.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    BackHandler(enabled = nav.tumpukan.size > 1 || nav.kini != Layar.Beranda) { nav.kembali() }

    // Latar futuristik: kisi halus + pendar neon dari pojok atas.
    Column(Modifier.fillMaxSize().background(g.latar).kisiSiber(g.garis.copy(alpha = if (g.gelap) 0.28f else 0.32f), pendar = if (g.gelap) Warna.Lime.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.9f))) {
        Box(Modifier.weight(1f)) {
            AnimatedContent(nav.kini, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "layar") { l ->
                when (l) {
                    Layar.Beranda -> LayarBeranda(app, nav)
                    Layar.DaftarAset -> LayarDaftarAset(app, nav)
                    Layar.DaftarTugas -> LayarDaftarTugas(app, nav)
                    Layar.Lainnya -> LayarLainnya(app, nav)
                    is Layar.AsetBaru -> LayarAsetForm(app, nav, null, l.kategori)
                    is Layar.AsetUbah -> LayarAsetForm(app, nav, l.id, null)
                    is Layar.AsetDetail -> LayarAsetDetail(app, nav, l.id)
                    Layar.Rusak -> LayarRusak(app, nav)
                    is Layar.LaporRusak -> id.rawatin.app.ui.LayarLaporRusak(app, nav, l.asetId)
                    Layar.Dokumen -> LayarDokumen(app, nav)
                    Layar.Laporan -> LayarLaporan(app, nav)
                    Layar.Arsip -> LayarArsip(app, nav)
                    Layar.Pengaturan -> LayarPengaturan(app, nav, onTema, onKeluar)
                    Layar.Bantuan -> LayarBantuan(nav)
                    Layar.Privasi -> LayarPrivasi(nav)
                }
            }
        }
        if (nav.kini in tabUtama) BilahBawah(nav)
    }
}

@Composable
private fun BilahBawah(nav: Navigator) {
    val g = LocalGaya.current
    val item = listOf(
        Triple(Layar.Beranda, Icons.Rounded.Home, "Beranda"),
        Triple(Layar.DaftarAset, Icons.Rounded.Inventory2, "Barang"),
        Triple(Layar.DaftarTugas, Icons.Rounded.TaskAlt, "Tugas"),
        Triple(Layar.Lainnya, Icons.Rounded.GridView, "Lainnya"),
    )
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .clip(Bentuk)
            .background(if (g.gelap) Warna.MalamKartu else Color.White)
            .tepiSiber(g.garis, Color.Transparent, Bentuk.potong, Bentuk.bulat)
            .padding(6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        item.forEach { (l, ikon, label) ->
            val aktif = nav.kini == l
            Column(
                Modifier
                    .weight(1f)
                    .clip(BentukKecil)
                    .background(if (aktif) Warna.Lime.copy(alpha = if (g.gelap) 0.14f else 1f) else Color.Transparent)
                    .then(if (aktif) Modifier.tepiSiber(Color.Transparent, g.neon(Warna.Lime), BentukKecil.potong, BentukKecil.bulat) else Modifier)
                    .clickable { nav.tab(l) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val w = if (aktif) g.aksen(Warna.Lime) else g.teksLembut
                androidx.compose.material3.Icon(ikon, null, tint = w, modifier = Modifier.size(24.dp))
                Text(label, style = MaterialTheme.typography.labelMedium, color = w)
            }
        }
    }
}
