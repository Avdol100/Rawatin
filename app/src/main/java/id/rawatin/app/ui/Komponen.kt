package id.rawatin.app.ui


import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.rawatin.app.domain.Fmt
import id.rawatin.app.ui.theme.LocalGaya
import id.rawatin.app.ui.theme.Warna

/** Bentuk panel futuristik: dua sudut terpotong miring. Dipakai semua kartu & tombol. */
val Bentuk = BentukSiber(potong = 16.dp, bulat = 10.dp)
val BentukKecil = BentukSiber(potong = 10.dp, bulat = 7.dp)

/**
 * Skala ukuran tetap supaya proporsi seragam di semua layar.
 * Jarak: 4/8/12/16/20. Tinggi: chip 36, tombol 48. Kotak ikon: 32 kecil, 40 sedang, 56 besar.
 */
object Ukuran {
    val chip = 36.dp
    val tombol = 48.dp
    val ikonKecil = 32.dp
    val ikonSedang = 40.dp
    val ikonBesar = 56.dp
    val tepi = 16.dp
}

/** Satu tombol aksi di [BarisAksi]. */
data class Aksi(val ikon: ImageVector, val label: String, val warna: Color, val onClick: () -> Unit)

/** Deretan aksi cepat dalam SATU kartu (bukan 4 kotak terpisah), tiap aksi = ikon + label. */
@Composable
fun BarisAksi(aksi: List<Aksi>, modifier: Modifier = Modifier) {
    val g = LocalGaya.current
    Row(modifier.fillMaxWidth().clip(Bentuk).background(g.kartu).padding(6.dp)) {
        aksi.forEach { a ->
            Column(
                Modifier.weight(1f).bisaDitekan(onClick = a.onClick).clip(BentukKecil).padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                KotakIkon(a.ikon, a.warna, Ukuran.ikonSedang)
                Spacer(Modifier.height(6.dp))
                Text(a.label, style = MaterialTheme.typography.labelMedium, color = g.teks, maxLines = 1)
            }
        }
    }
}

/** Teks gelap di atas warna terang, teks putih di atas warna gelap. */
fun teksDi(latar: Color): Color = if (latar.luminance() > 0.45f) Warna.Tinta else Color.White

/**
 * Satu-satunya cara membuat sesuatu bisa ditekan: klik + efek "membal" (sedikit mengecil).
 * Skala lewat graphicsLayer, jadi animasinya tidak memicu susun ulang layar tiap frame.
 * Dipakai kartu, tombol, aksi cepat. Elemen yang tidak bisa ditekan tidak membuat animasi sama sekali.
 */
@Composable
fun Modifier.bisaDitekan(aktif: Boolean = true, onClick: () -> Unit): Modifier {
    val sumber = remember { MutableInteractionSource() }
    val ditekan by sumber.collectIsPressedAsState()
    val s by animateFloatAsState(if (ditekan) 0.96f else 1f, spring(dampingRatio = 0.5f, stiffness = 900f), label = "tekan")
    return this.graphicsLayer { scaleX = s; scaleY = s }.clickable(sumber, null, enabled = aktif, onClick = onClick)
}

/** Kartu dasar: permukaan gelap membulat tanpa garis. `warna` = kartu berwarna penuh (sorotan). */
@Composable
fun KartuBrutal(
    modifier: Modifier = Modifier,
    warna: Color? = null,
    @Suppress("UNUSED_PARAMETER") bayangan: Dp = 0.dp,
    bentuk: BentukSiber = Bentuk,
    onClick: (() -> Unit)? = null,
    padding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val g = LocalGaya.current
    Column(
        modifier
            .then(if (onClick != null) Modifier.bisaDitekan(onClick = onClick) else Modifier)
            .fillMaxWidth()
            .clip(bentuk)
            .background(warna ?: g.kartu)
            .then(
                if (warna == null) Modifier.tepiSiber(g.garis, g.aksen(Warna.Lime).copy(alpha = 0.85f), bentuk.potong, bentuk.bulat)
                else Modifier.kisiSiber(teksDi(warna).copy(alpha = 0.07f), jarak = 22.dp).garisBahaya(teksDi(warna).copy(alpha = 0.5f))
            )
            .padding(padding),
        content = content,
    )
}

@Composable
fun TombolBrutal(
    teks: String,
    modifier: Modifier = Modifier,
    warna: Color = Warna.Lime,
    ikon: ImageVector? = null,
    aktif: Boolean = true,
    onClick: () -> Unit,
) {
    val g = LocalGaya.current
    val w = if (aktif) warna else g.kartu2
    val t = if (aktif) teksDi(w) else g.teksLembut
    Row(
        modifier
            .bisaDitekan(aktif, onClick)
            .fillMaxWidth()
            .heightIn(min = Ukuran.tombol)
            .clip(BentukKecil)
            .background(w)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (ikon != null) Icon(ikon, null, tint = t, modifier = Modifier.padding(end = 8.dp).size(20.dp))
        Text(teks, style = MaterialTheme.typography.labelLarge, color = t, textAlign = TextAlign.Center)
    }
}

@Composable
fun TombolGaris(teks: String, modifier: Modifier = Modifier, ikon: ImageVector? = null, onClick: () -> Unit) {
    val g = LocalGaya.current
    Row(
        modifier
            .bisaDitekan(onClick = onClick)
            .heightIn(min = Ukuran.tombol)
            .clip(BentukKecil)
            .background(g.kartu2)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (ikon != null) Icon(ikon, null, tint = g.aksen(Warna.Lime), modifier = Modifier.padding(end = 8.dp).size(18.dp))
        Text(teks, style = MaterialTheme.typography.labelLarge, color = g.teks, textAlign = TextAlign.Center)
    }
}

@Composable
fun Chip(teks: String, terpilih: Boolean, warna: Color = Warna.Lime, ikon: ImageVector? = null, jumlah: Int? = null, onClick: () -> Unit) {
    val g = LocalGaya.current
    val latar = if (terpilih) warna else g.kartu
    val t = if (terpilih) teksDi(warna) else g.teks
    Row(
        Modifier
            .clip(CircleShape)
            .background(latar)
            .then(if (terpilih) Modifier else Modifier.border(1.dp, g.garis, CircleShape))
            .clickable(onClick = onClick)
            .height(Ukuran.chip)
            .padding(start = 14.dp, end = if (jumlah != null && jumlah > 0) 7.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (ikon != null) Icon(ikon, null, tint = if (terpilih) t else g.aksen(warna), modifier = Modifier.padding(end = 6.dp).size(16.dp))
        Text(teks, style = MaterialTheme.typography.labelMedium, color = t, maxLines = 1)
        if (jumlah != null && jumlah > 0) {
            // Lingkaran angka (badge) biar jelas itu jumlah, bukan bagian nama.
            val bg = if (terpilih) Warna.Tinta else g.aksen(warna)
            Box(
                Modifier.padding(start = 8.dp).defaultMinSize(minWidth = 22.dp, minHeight = 22.dp).clip(CircleShape).background(bg)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(if (jumlah > 99) "99+" else "$jumlah", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = teksDi(bg), maxLines = 1)
            }
        }
    }
}

/** Label kecil berbentuk pil (dulu stiker miring). */
@Composable
fun Stiker(teks: String, warna: Color, modifier: Modifier = Modifier, @Suppress("UNUSED_PARAMETER") miring: Float = 0f) {
    Box(
        modifier
            .clip(CircleShape)
            .background(warna)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) { Text(teks, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = teksDi(warna), maxLines = 1) }
}

/** Ikon garis berwarna di kotak transparan sewarna. */
@Composable
fun KotakIkon(ikon: ImageVector, warna: Color, ukuran: Dp = Ukuran.ikonSedang) {
    val g = LocalGaya.current
    Box(
        Modifier.size(ukuran).clip(RoundedCornerShape(ukuran * 0.3f)).background(warna.copy(alpha = if (g.gelap) 0.14f else 0.18f)),
        contentAlignment = Alignment.Center,
    ) { Icon(ikon, null, tint = g.aksen(warna), modifier = Modifier.size(ukuran * 0.52f)) }
}

@Composable
fun Judul(teks: String, modifier: Modifier = Modifier, sub: String? = null) {
    val g = LocalGaya.current
    Column(modifier) {
        Text(teks, style = MaterialTheme.typography.headlineMedium, color = g.teks)
        Box(Modifier.padding(top = 4.dp, bottom = 4.dp).size(120.dp, 10.dp).garisJudul(g.aksen(Warna.Lime), g.aksen(Warna.Lime).copy(alpha = 0.5f)))
        if (sub != null) Text(sub, style = MaterialTheme.typography.bodyMedium, color = g.teksLembut)
    }
}

@Composable
fun SubJudul(teks: String, modifier: Modifier = Modifier, aksi: String? = null, onAksi: () -> Unit = {}) {
    val g = LocalGaya.current
    Row(modifier.fillMaxWidth().padding(top = 20.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(4.dp, 18.dp).background(g.aksen(Warna.Lime)))
        Spacer(Modifier.width(8.dp))
        Text(teks, style = MaterialTheme.typography.titleLarge, color = g.teks)
        Box(Modifier.weight(1f).padding(start = 12.dp).height(12.dp).garisJudul(g.aksen(Warna.Lime), g.garis))
        if (aksi != null) Text(
            aksi, style = MaterialTheme.typography.labelLarge, color = g.aksen(Warna.Lime),
            modifier = Modifier.clip(BentukKecil).clickable(onClick = onAksi).padding(6.dp),
        )
    }
}

@Composable
private fun warnaIsian() = LocalGaya.current.let { g ->
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = g.aksen(Warna.Lime), unfocusedBorderColor = g.garis,
        focusedLabelColor = g.aksen(Warna.Lime), unfocusedLabelColor = g.teksLembut, cursorColor = g.aksen(Warna.Lime),
        focusedContainerColor = g.kartu, unfocusedContainerColor = g.kartu,
        focusedTextColor = g.teks, unfocusedTextColor = g.teks,
    )
}

@Composable
fun Isian(
    label: String,
    nilai: String,
    onUbah: (String) -> Unit,
    modifier: Modifier = Modifier,
    angka: Boolean = false,
    baris: Int = 1,
    petunjuk: String? = null,
    galat: String? = null,
) {
    val g = LocalGaya.current
    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        label = { Text(label) },
        placeholder = petunjuk?.let { { Text(it, color = g.teksLembut) } },
        modifier = modifier.fillMaxWidth().padding(vertical = 6.dp),
        singleLine = baris == 1,
        minLines = baris,
        isError = galat != null,
        supportingText = galat?.let { { Text(it) } },
        shape = BentukKecil,
        keyboardOptions = if (angka) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
        colors = warnaIsian(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsianTanggal(label: String, hari: Long?, onUbah: (Long?) -> Unit, modifier: Modifier = Modifier, bolehKosong: Boolean = true) {
    val g = LocalGaya.current
    var buka by remember { mutableStateOf(false) }
    Box(modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        OutlinedTextField(
            value = hari?.let { Fmt.tanggal(it) } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text("Pilih tanggal", color = g.teksLembut) },
            trailingIcon = { Icon(Icons.Rounded.CalendarMonth, null, tint = g.teksLembut) },
            modifier = Modifier.fillMaxWidth(),
            shape = BentukKecil,
            colors = warnaIsian(),
        )
        Box(Modifier.matchParentSize().clip(BentukKecil).clickable { buka = true })
    }
    if (buka) {
        val st = rememberDatePickerState(initialSelectedDateMillis = (hari ?: Fmt.hariIni()) * 86_400_000L)
        val warnaDialog = DatePickerDefaults.colors(containerColor = g.kartu)
        DatePickerDialog(
            onDismissRequest = { buka = false },
            colors = warnaDialog,
            confirmButton = {
                TextButton(onClick = {
                    onUbah(st.selectedDateMillis?.let { Math.floorDiv(it, 86_400_000L) }); buka = false
                }) { Text("Oke") }
            },
            dismissButton = {
                Row {
                    if (bolehKosong) TextButton(onClick = { onUbah(null); buka = false }) { Text("Kosongin") }
                    TextButton(onClick = { buka = false }) { Text("Batal") }
                }
            },
        ) { DatePicker(st, colors = warnaDialog) }
    }
}

@Composable
fun BarisInfo(label: String, nilai: String) {
    val g = LocalGaya.current
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = g.teksLembut, modifier = Modifier.width(130.dp))
        Text(nilai, style = MaterialTheme.typography.bodyMedium, color = g.teks, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
    }
}

@Composable
fun Kosong(ikon: ImageVector, judul: String, sub: String, modifier: Modifier = Modifier, aksi: String? = null, onAksi: () -> Unit = {}) {
    val g = LocalGaya.current
    Column(modifier.fillMaxWidth().padding(vertical = 20.dp, horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(Ukuran.ikonBesar * 1.9f).cincinHud(g.aksen(Warna.Lime).copy(alpha = 0.7f), g.aksen(Warna.Biru).copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center,
        ) { KotakIkon(ikon, Warna.Lime, Ukuran.ikonBesar) }
        Spacer(Modifier.height(8.dp))
        Text(judul, style = MaterialTheme.typography.titleLarge, color = g.teks, textAlign = TextAlign.Center)
        Text(sub, style = MaterialTheme.typography.bodyMedium, color = g.teksLembut, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
        if (aksi != null) {
            Spacer(Modifier.height(10.dp))
            TombolBrutal(aksi, Modifier.width(200.dp), onClick = onAksi)
        }
    }
}

/** Pil status kecil: latar transparan sewarna + teks berwarna. Warna putih/abu = pil netral. */
@Composable
fun Lencana(teks: String, warna: Color, ikon: ImageVector? = null) {
    val g = LocalGaya.current
    val netral = warna == Color.White || warna == Color.LightGray
    val latar = if (netral) (if (warna == Color.White) Color.White.copy(alpha = 0.85f) else g.kartu2) else warna.copy(alpha = if (g.gelap) 0.16f else 0.2f)
    val t = if (netral) (if (warna == Color.White) Warna.Tinta else g.teksLembut) else g.aksen(warna)
    Row(Modifier.clip(CircleShape).background(latar).padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (ikon != null) Icon(ikon, null, tint = t, modifier = Modifier.padding(end = 4.dp).size(13.dp))
        Text(teks, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = t, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Warna sesuai seberapa mendesak. */
fun warnaDue(sisa: Long): Color = when {
    sisa < 0 -> Warna.Merah
    sisa == 0L -> Warna.Oranye
    sisa <= 7 -> Warna.Kuning
    else -> Warna.Mint
}

@Composable
fun BarisTombol(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), content = content)
}
