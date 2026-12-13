package id.rawatin.app.ui


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import id.rawatin.app.ui.theme.Warna

/** Ikon tiap kategori barang. */
fun ikonKategori(key: String): ImageVector = when (key) {
    "GAWAI" -> Icons.Rounded.Laptop
    "MOTOR" -> Icons.Rounded.TwoWheeler
    "MOBIL" -> Icons.Rounded.DirectionsCar
    "SEPEDA" -> Icons.Rounded.PedalBike
    "RUMAH" -> Icons.Rounded.Home
    "ISI_RUMAH" -> Icons.Rounded.Chair
    "HOBI" -> Icons.Rounded.Handyman
    else -> Icons.Rounded.Inventory2
}

/** Warna aksen tiap kategori. */
fun warnaKategoriIkon(key: String): Color = when (key) {
    "GAWAI" -> Warna.Biru
    "MOTOR" -> Warna.Samudra
    "MOBIL" -> Warna.Oranye
    "SEPEDA" -> Warna.Mint
    "RUMAH" -> Warna.Lime
    "ISI_RUMAH" -> Warna.Kuning
    "HOBI" -> Warna.Pasir
    else -> Warna.Biru
}
