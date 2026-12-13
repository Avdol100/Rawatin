package id.rawatin.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

fun idBaru(): String = UUID.randomUUID().toString()
fun sekarang(): Long = System.currentTimeMillis()

/**
 * Sifat bersama semua tabel: punya cap waktu ubah yang diisi otomatis saat disimpan
 * (lihat DaoDasar.upsert). Data tetap tidak bisa diubah (immutable): cap baru = salinan baru.
 */
interface Rekaman<T> {
    val updatedAt: Long
    fun dicap(waktu: Long): T
}

/**
 * Semua tabel punya: id teks (UUID), updatedAt (kapan terakhir diubah, diisi otomatis
 * oleh [DaoDasar.upsert]) dan deleted (hapus lunak, supaya riwayat lama tetap utuh).
 * Tanggal disimpan sebagai epochDay (Long, hari sejak 1970-01-01) supaya
 * hitungan jatuh tempo tidak terganggu zona waktu.
 */

@Serializable
@Entity(tableName = "households")
data class Household(
    @PrimaryKey val id: String = idBaru(),
    val name: String,
    val ownerName: String,
    val deleteRequestedAt: Long? = null,
    override val updatedAt: Long = sekarang(),
    val deleted: Boolean = false,
) : Rekaman<Household> {
    override fun dicap(waktu: Long) = copy(updatedAt = waktu)
}

@Serializable
@Entity(tableName = "locations", indices = [Index("householdId")])
data class Location(
    @PrimaryKey val id: String = idBaru(),
    val householdId: String,
    val name: String,
    val parentId: String? = null,
    override val updatedAt: Long = sekarang(),
    val deleted: Boolean = false,
) : Rekaman<Location> {
    override fun dicap(waktu: Long) = copy(updatedAt = waktu)
}

object StatusAset {
    const val AKTIF = "AKTIF"
    const val DIPERBAIKI = "DIPERBAIKI"
    const val DISIMPAN = "DISIMPAN"
    const val DIPINJAMKAN = "DIPINJAMKAN"
    const val DILEPAS = "DILEPAS"
}

@Serializable
@Entity(tableName = "assets", indices = [Index("householdId"), Index("locationId")])
data class Asset(
    @PrimaryKey val id: String = idBaru(),
    val householdId: String,
    val name: String,
    val categoryKey: String,
    val brand: String = "",
    val model: String = "",
    val serial: String = "",
    val locationId: String? = null,
    val picName: String = "",
    val purchaseDay: Long? = null,
    val purchasePrice: Long? = null,
    val store: String = "",
    val warrantyUntilDay: Long? = null,
    val condition: String = "Baik",
    val status: String = StatusAset.AKTIF,
    val notes: String = "",
    /** Isian khusus kategori, JSON objek sederhana: {"Nomor polisi":"B 1234 XX"} */
    val extraJson: String = "{}",
    val photoPath: String? = null,
    val disposedDay: Long? = null,
    val disposeReason: String? = null,
    val salePrice: Long? = null,
    val createdAt: Long = sekarang(),
    override val updatedAt: Long = sekarang(),
    val deleted: Boolean = false,
) : Rekaman<Asset> {
    override fun dicap(waktu: Long) = copy(updatedAt = waktu)
}

@Serializable
@Entity(tableName = "schedules", indices = [Index("assetId")])
data class Schedule(
    @PrimaryKey val id: String = idBaru(),
    val householdId: String,
    val assetId: String,
    val title: String,
    val intervalDays: Int? = null,
    val intervalKm: Int? = null,
    val lastDoneDay: Long,
    val lastDoneMeter: Long? = null,
    val paused: Boolean = false,
    override val updatedAt: Long = sekarang(),
    val deleted: Boolean = false,
) : Rekaman<Schedule> {
    override fun dicap(waktu: Long) = copy(updatedAt = waktu)
}

object StatusTugas {
    const val TERBUKA = "TERBUKA"
    const val SELESAI = "SELESAI"
    const val DILEWATI = "DILEWATI"
}

@Serializable
@Entity(tableName = "tasks", indices = [Index("assetId"), Index("scheduleId")])
data class Task(
    @PrimaryKey val id: String = idBaru(),
    val householdId: String,
    val assetId: String,
    val scheduleId: String? = null,
    val damageId: String? = null,
    val title: String,
    val dueDay: Long,
    val status: String = StatusTugas.TERBUKA,
    val snoozeCount: Int = 0,
    val skipReason: String? = null,
    val closedDay: Long? = null,
    override val updatedAt: Long = sekarang(),
    val deleted: Boolean = false,
) : Rekaman<Task> {
    override fun dicap(waktu: Long) = copy(updatedAt = waktu)
}

@Serializable
@Entity(tableName = "maintenance_logs", indices = [Index("assetId")])
data class MaintenanceLog(
    @PrimaryKey val id: String = idBaru(),
    val householdId: String,
    val assetId: String,
    val taskId: String? = null,
    val day: Long,
    val work: String,
    val cost: Long = 0,
    val vendor: String = "",
    val meter: Long? = null,
    val parts: String = "",
    val repairWarrantyUntilDay: Long? = null,
    val notes: String = "",
    val photoPath: String? = null,
    override val updatedAt: Long = sekarang(),
    val deleted: Boolean = false,
) : Rekaman<MaintenanceLog> {
    override fun dicap(waktu: Long) = copy(updatedAt = waktu)
}

object StatusRusak {
    const val DILAPORKAN = "DILAPORKAN"
    const val DINILAI = "DINILAI"
    const val DIKERJAKAN = "DIKERJAKAN"
    const val SELESAI = "SELESAI"
    const val DIKLAIM = "DIKLAIM"
    const val TIDAK_DIPERBAIKI = "TIDAK_DIPERBAIKI"
    val tertutup = setOf(SELESAI, DIKLAIM, TIDAK_DIPERBAIKI)
}

@Serializable
@Entity(tableName = "damage_reports", indices = [Index("assetId")])
data class DamageReport(
    @PrimaryKey val id: String = idBaru(),
    val householdId: String,
    val assetId: String,
    val symptom: String,
    val urgency: String = "Sedang",
    val status: String = StatusRusak.DILAPORKAN,
    val estimate: Long? = null,
    val cause: String = "",
    val action: String = "",
    val cost: Long? = null,
    val reportedDay: Long,
    val closedDay: Long? = null,
    val photoPath: String? = null,
    override val updatedAt: Long = sekarang(),
    val deleted: Boolean = false,
) : Rekaman<DamageReport> {
    override fun dicap(waktu: Long) = copy(updatedAt = waktu)
}

@Serializable
@Entity(tableName = "documents", indices = [Index("assetId")])
data class Document(
    @PrimaryKey val id: String = idBaru(),
    val householdId: String,
    val assetId: String,
    val type: String,
    val number: String = "",
    val validFromDay: Long? = null,
    val validUntilDay: Long,
    val cost: Long? = null,
    val photoPath: String? = null,
    /** Diisi saat diperpanjang: id dokumen penggantinya. Data lama tidak ditimpa (A-17). */
    val replacedById: String? = null,
    override val updatedAt: Long = sekarang(),
    val deleted: Boolean = false,
) : Rekaman<Document> {
    override fun dicap(waktu: Long) = copy(updatedAt = waktu)
}

@Serializable
@Entity(tableName = "meter_readings", indices = [Index("assetId")])
data class MeterReading(
    @PrimaryKey val id: String = idBaru(),
    val householdId: String,
    val assetId: String,
    val day: Long,
    val value: Long,
    val meterReplaced: Boolean = false,
    override val updatedAt: Long = sekarang(),
    val deleted: Boolean = false,
) : Rekaman<MeterReading> {
    override fun dicap(waktu: Long) = copy(updatedAt = waktu)
}

@Serializable
@Entity(tableName = "change_log")
data class ChangeLog(
    @PrimaryKey val id: String = idBaru(),
    val householdId: String,
    val entity: String,
    val entityId: String,
    val field: String,
    val oldValue: String?,
    val newValue: String?,
    val byName: String,
    override val updatedAt: Long = sekarang(),
    val deleted: Boolean = false,
) : Rekaman<ChangeLog> {
    override fun dicap(waktu: Long) = copy(updatedAt = waktu)
}
