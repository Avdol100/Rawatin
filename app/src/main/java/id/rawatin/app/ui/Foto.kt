package id.rawatin.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Foto diperkecil di HP sebelum disimpan (sisi terpanjang 1600 px, JPEG 80):
 * hemat memori, hemat kuota saat nanti diunggah.
 */
object Foto {
    private const val SISI = 1600

    fun folder(context: Context) = File(context.filesDir, "foto").apply { mkdirs() }

    fun fileKamera(context: Context): File = File(folder(context), "kamera_${UUID.randomUUID()}.jpg")

    suspend fun simpan(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val cr = context.contentResolver
            val ukuran = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, ukuran) }
            var skala = 1
            while (maxOf(ukuran.outWidth, ukuran.outHeight) / (skala * 2) >= SISI) skala *= 2
            val bmp = cr.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = skala })
            } ?: return@runCatching null
            val putar = cr.openInputStream(uri)?.use {
                when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
            val besar = maxOf(bmp.width, bmp.height)
            val f = if (besar > SISI) SISI.toFloat() / besar else 1f
            val m = Matrix().apply { postScale(f, f); postRotate(putar) }
            val hasil = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
            val out = File(folder(context), "${UUID.randomUUID()}.jpg")
            out.outputStream().use { hasil.compress(Bitmap.CompressFormat.JPEG, 80, it) }
            if (hasil != bmp) bmp.recycle()
            hasil.recycle()
            out.absolutePath
        }.getOrNull()
    }

    fun gambarKecil(path: String, sisi: Int = 600): ImageBitmap? = runCatching {
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, o)
        var s = 1
        while (maxOf(o.outWidth, o.outHeight) / (s * 2) >= sisi) s *= 2
        BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = s })?.asImageBitmap()
    }.getOrNull()
}

@Composable
fun ingatGambar(path: String?, sisi: Int = 600): ImageBitmap? {
    var img by remember(path) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(path) {
        img = path?.let { withContext(Dispatchers.IO) { Foto.gambarKecil(it, sisi) } }
    }
    return img
}
