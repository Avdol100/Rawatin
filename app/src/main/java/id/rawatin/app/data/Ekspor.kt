package id.rawatin.app.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import id.rawatin.app.domain.Fmt
import id.rawatin.app.domain.Kategoris
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Ekspor semua data (F: ekspor data) jadi ZIP berisi CSV + foto, lalu dibagikan. */
object Ekspor {

    private fun sel(v: Any?): String {
        val s = v?.toString() ?: ""
        return if (s.any { it == ',' || it == '"' || it == '\n' }) "\"" + s.replace("\"", "\"\"") + "\"" else s
    }

    private fun csv(header: List<String>, rows: List<List<Any?>>): String =
        buildString {
            append('﻿') // biar Excel baca UTF-8
            append(header.joinToString(",")).append("\r\n")
            rows.forEach { append(it.joinToString(",", transform = ::sel)).append("\r\n") }
        }

    suspend fun buat(context: Context, db: AppDatabase, denganFoto: Boolean): File = withContext(Dispatchers.IO) {
        val aset = db.assets().all()
        val nama = aset.associate { it.id to it.name }
        val lokasi = db.locations().all().associate { it.id to it.name }
        val tgl = { d: Long? -> d?.let { LocalDate.ofEpochDay(it).toString() } ?: "" }
        val berkas = linkedMapOf<String, String>()
        berkas["barang.csv"] = csv(
            listOf("id", "nama", "kategori", "merek", "model", "nomor_seri", "lokasi", "penanggung_jawab", "tanggal_beli", "harga_beli", "toko", "garansi_sampai", "kondisi", "status", "catatan", "data_khusus", "dilepas_tanggal", "alasan_dilepas", "harga_jual"),
            aset.map { listOf(it.id, it.name, Kategoris.cari(it.categoryKey).nama, it.brand, it.model, it.serial, lokasi[it.locationId], it.picName, tgl(it.purchaseDay), it.purchasePrice, it.store, tgl(it.warrantyUntilDay), it.condition, it.status, it.notes, it.extraJson, tgl(it.disposedDay), it.disposeReason, it.salePrice) },
        )
        berkas["perawatan.csv"] = csv(
            listOf("tanggal", "barang", "pekerjaan", "biaya", "bengkel", "kilometer", "suku_cadang", "garansi_perbaikan", "catatan"),
            db.logs().all().sortedBy { it.day }.map { listOf(tgl(it.day), nama[it.assetId], it.work, it.cost, it.vendor, it.meter, it.parts, tgl(it.repairWarrantyUntilDay), it.notes) },
        )
        berkas["jadwal.csv"] = csv(
            listOf("barang", "perawatan", "tiap_hari", "tiap_km", "terakhir", "km_terakhir", "dijeda"),
            db.schedules().all().map { listOf(nama[it.assetId], it.title, it.intervalDays, it.intervalKm, tgl(it.lastDoneDay), it.lastDoneMeter, it.paused) },
        )
        berkas["dokumen.csv"] = csv(
            listOf("barang", "jenis", "nomor", "berlaku_dari", "berlaku_sampai", "biaya", "status"),
            db.documents().all().map { listOf(nama[it.assetId], it.type, it.number, tgl(it.validFromDay), tgl(it.validUntilDay), it.cost, if (it.replacedById == null) "berlaku" else "riwayat") },
        )
        berkas["kerusakan.csv"] = csv(
            listOf("dilaporkan", "barang", "gejala", "urgensi", "status", "penyebab", "tindakan", "perkiraan", "biaya", "ditutup"),
            db.damages().all().map { listOf(tgl(it.reportedDay), nama[it.assetId], it.symptom, it.urgency, it.status, it.cause, it.action, it.estimate, it.cost, tgl(it.closedDay)) },
        )
        berkas["kilometer.csv"] = csv(
            listOf("tanggal", "barang", "nilai", "ganti_odometer"),
            db.meters().all().sortedBy { it.day }.map { listOf(tgl(it.day), nama[it.assetId], it.value, it.meterReplaced) },
        )
        berkas["jejak_perubahan.csv"] = csv(
            listOf("waktu", "data", "id", "kolom", "lama", "baru", "oleh"),
            db.changes().all().map { listOf(java.time.Instant.ofEpochMilli(it.updatedAt).toString(), it.entity, it.entityId, it.field, it.oldValue, it.newValue, it.byName) },
        )
        berkas["BACA_SAYA.txt"] = id.rawatin.app.domain.Bahasa.tr("Ekspor Rawatin ${Fmt.tanggal(Fmt.hariIni())}\nBuka file .csv pakai Excel / Google Sheets.\nFoto ada di folder foto/ (kalau ikut diekspor).\n")

        val keluar = File(context.cacheDir, "ekspor").apply { deleteRecursively(); mkdirs() }
        val zip = File(keluar, "rawatin-ekspor-${LocalDate.now()}.zip")
        ZipOutputStream(zip.outputStream().buffered()).use { z ->
            berkas.forEach { (n, isi) -> z.putNextEntry(ZipEntry(n)); z.write(isi.toByteArray()); z.closeEntry() }
            if (denganFoto) {
                val foto = File(context.filesDir, "foto")
                foto.listFiles()?.forEach { f ->
                    z.putNextEntry(ZipEntry("foto/${f.name}")); f.inputStream().use { it.copyTo(z) }; z.closeEntry()
                }
            }
        }
        zip
    }

    fun bagikan(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
        val i = Intent(Intent.ACTION_SEND).apply {
            type = "application/zip"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(i, id.rawatin.app.domain.Bahasa.tr("Simpan / kirim ekspor")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
