package id.rawatin.app.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import id.rawatin.app.ui.Foto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Cadangan lengkap tanpa server: semua data + foto dalam satu file .zip yang disimpan
 * sendiri oleh pengguna (memori HP, flashdisk, kirim ke diri sendiri, dll).
 * File yang sama bisa dipulihkan di HP baru.
 */
object Cadangan {
    const val VERSI = 1
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Serializable
    data class Isi(
        val versi: Int = VERSI,
        val dibuat: Long = System.currentTimeMillis(),
        val rumah: List<Household> = emptyList(),
        val lokasi: List<Location> = emptyList(),
        val barang: List<Asset> = emptyList(),
        val jadwal: List<Schedule> = emptyList(),
        val tugas: List<Task> = emptyList(),
        val perawatan: List<MaintenanceLog> = emptyList(),
        val rusak: List<DamageReport> = emptyList(),
        val dokumen: List<Document> = emptyList(),
        val meter: List<MeterReading> = emptyList(),
        val jejak: List<ChangeLog> = emptyList(),
    )

    fun namaFile() = "rawatin-cadangan-${java.time.LocalDate.now()}.zip"

    /** Tulis cadangan ke tempat yang dipilih pengguna. Mengembalikan jumlah barang. */
    suspend fun tulis(context: Context, db: AppDatabase, tujuan: Uri): Int = withContext(Dispatchers.IO) {
        val isi = Isi(
            rumah = db.households().semua(), lokasi = db.locations().semua(), barang = db.assets().semua(),
            jadwal = db.schedules().semua(), tugas = db.tasks().semua(), perawatan = db.logs().semua(),
            rusak = db.damages().semua(), dokumen = db.documents().semua(), meter = db.meters().semua(),
            jejak = db.changes().semua(),
        )
        val out = context.contentResolver.openOutputStream(tujuan, "wt") ?: error("Tempat simpan nggak bisa dibuka")
        ZipOutputStream(out.buffered()).use { z ->
            z.putNextEntry(ZipEntry("rawatin.json")); z.write(json.encodeToString(Isi.serializer(), isi).toByteArray()); z.closeEntry()
            Foto.folder(context).listFiles()?.forEach { f ->
                z.putNextEntry(ZipEntry("foto/${f.name}")); f.inputStream().use { it.copyTo(z) }; z.closeEntry()
            }
        }
        isi.barang.count { !it.deleted }
    }

    /** Ganti semua data di HP ini dengan isi file cadangan. Mengembalikan jumlah barang. */
    suspend fun pulihkan(context: Context, db: AppDatabase, sumber: Uri): Int = withContext(Dispatchers.IO) {
        val sementara = File(context.cacheDir, "pulihkan").apply { deleteRecursively(); mkdirs() }
        var teks: String? = null
        val input = context.contentResolver.openInputStream(sumber) ?: error("File nggak bisa dibuka")
        ZipInputStream(input.buffered()).use { z ->
            while (true) {
                val e = z.nextEntry ?: break
                val nama = e.name
                when {
                    nama == "rawatin.json" -> teks = z.readBytes().decodeToString()
                    nama.startsWith("foto/") && !e.isDirectory -> {
                        val dasar = File(nama).name
                        if (dasar.isNotBlank() && !dasar.contains("..")) File(sementara, dasar).outputStream().use { z.copyTo(it) }
                    }
                }
            }
        }
        val isi = json.decodeFromString(Isi.serializer(), teks ?: error("Ini bukan file cadangan Rawatin"))
        if (isi.versi > VERSI) error("File cadangan ini dari versi Rawatin yang lebih baru")

        // Foto disimpan dengan alamat lengkap; arahkan ulang ke folder foto HP ini.
        val folder = Foto.folder(context)
        fun alamat(p: String?) = p?.let { File(folder, File(it).name).absolutePath }

        db.withTransaction {
            db.clearAllTables()
            db.households().upsertAll(isi.rumah)
            db.locations().upsertAll(isi.lokasi)
            db.assets().upsertAll(isi.barang.map { it.copy(photoPath = alamat(it.photoPath)) })
            db.schedules().upsertAll(isi.jadwal)
            db.tasks().upsertAll(isi.tugas)
            db.logs().upsertAll(isi.perawatan.map { it.copy(photoPath = alamat(it.photoPath)) })
            db.damages().upsertAll(isi.rusak.map { it.copy(photoPath = alamat(it.photoPath)) })
            db.documents().upsertAll(isi.dokumen.map { it.copy(photoPath = alamat(it.photoPath)) })
            db.meters().upsertAll(isi.meter)
            db.changes().upsertAll(isi.jejak)
        }
        folder.listFiles()?.forEach { it.delete() }
        sementara.listFiles()?.forEach { it.copyTo(File(folder, it.name), overwrite = true) }
        sementara.deleteRecursively()
        isi.barang.count { !it.deleted }
    }
}
