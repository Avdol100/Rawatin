package id.rawatin.app.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Simpan yang sama untuk semua tabel (tidak ditulis ulang di tiap DAO). */
interface DaoDasar<T : Rekaman<T>> {
    @Upsert suspend fun upsertMentah(x: T)
    @Upsert suspend fun upsertAll(list: List<T>)
}

/** Simpan satu baris dan cap waktu ubahnya. Satu-satunya jalan menyimpan dari kode aplikasi. */
suspend fun <T : Rekaman<T>> DaoDasar<T>.upsert(x: T) = upsertMentah(x.dicap(sekarang()))

@Dao
interface HouseholdDao : DaoDasar<Household> {
    @Query("SELECT * FROM households") suspend fun semua(): List<Household>
    @Query("SELECT * FROM households WHERE deleted = 0 LIMIT 1") fun watch(): Flow<Household?>
    @Query("SELECT * FROM households WHERE deleted = 0 LIMIT 1") suspend fun get(): Household?
}

@Dao
interface LocationDao : DaoDasar<Location> {
    @Query("SELECT * FROM locations") suspend fun semua(): List<Location>
    @Query("SELECT * FROM locations WHERE deleted = 0 ORDER BY name") fun watchAll(): Flow<List<Location>>
    @Query("SELECT * FROM locations WHERE deleted = 0 ORDER BY name") suspend fun all(): List<Location>
}

@Dao
interface AssetDao : DaoDasar<Asset> {
    @Query("SELECT * FROM assets") suspend fun semua(): List<Asset>
    @Query("SELECT * FROM assets WHERE deleted = 0 AND status != 'DILEPAS' ORDER BY name COLLATE NOCASE")
    fun watchActive(): Flow<List<Asset>>
    @Query("SELECT * FROM assets WHERE deleted = 0 AND status = 'DILEPAS' ORDER BY disposedDay DESC")
    fun watchArchived(): Flow<List<Asset>>
    @Query("SELECT * FROM assets WHERE deleted = 0") suspend fun all(): List<Asset>
    @Query("SELECT * FROM assets WHERE id = :id") fun watch(id: String): Flow<Asset?>
    @Query("SELECT * FROM assets WHERE id = :id") suspend fun get(id: String): Asset?
    @Query("SELECT COUNT(*) FROM assets WHERE deleted = 0 AND status != 'DILEPAS'") fun watchCount(): Flow<Int>
}

@Dao
interface ScheduleDao : DaoDasar<Schedule> {
    @Query("SELECT * FROM schedules") suspend fun semua(): List<Schedule>
    @Query("SELECT * FROM schedules WHERE deleted = 0 AND assetId = :assetId ORDER BY title")
    fun watchFor(assetId: String): Flow<List<Schedule>>
    @Query("SELECT * FROM schedules WHERE deleted = 0") suspend fun all(): List<Schedule>
    @Query("SELECT * FROM schedules WHERE id = :id") suspend fun get(id: String): Schedule?
}

@Dao
interface TaskDao : DaoDasar<Task> {
    @Query("SELECT * FROM tasks") suspend fun semua(): List<Task>
    @Query("SELECT * FROM tasks WHERE deleted = 0 AND status = 'TERBUKA' ORDER BY dueDay")
    fun watchOpen(): Flow<List<Task>>
    @Query("SELECT * FROM tasks WHERE deleted = 0 AND status = 'TERBUKA' ORDER BY dueDay")
    suspend fun open(): List<Task>
    @Query("SELECT * FROM tasks WHERE deleted = 0 AND assetId = :assetId ORDER BY dueDay DESC")
    fun watchFor(assetId: String): Flow<List<Task>>
    @Query("SELECT * FROM tasks WHERE id = :id") suspend fun get(id: String): Task?
    @Query("SELECT * FROM tasks WHERE deleted = 0 AND status = 'TERBUKA' AND scheduleId = :scheduleId LIMIT 1")
    suspend fun openForSchedule(scheduleId: String): Task?
}

@Dao
interface LogDao : DaoDasar<MaintenanceLog> {
    @Query("SELECT * FROM maintenance_logs") suspend fun semua(): List<MaintenanceLog>
    @Query("SELECT * FROM maintenance_logs WHERE deleted = 0 AND assetId = :assetId ORDER BY day DESC")
    fun watchFor(assetId: String): Flow<List<MaintenanceLog>>
    @Query("SELECT * FROM maintenance_logs WHERE deleted = 0") fun watchAll(): Flow<List<MaintenanceLog>>
    @Query("SELECT * FROM maintenance_logs WHERE deleted = 0") suspend fun all(): List<MaintenanceLog>
}

@Dao
interface DamageDao : DaoDasar<DamageReport> {
    @Query("SELECT * FROM damage_reports") suspend fun semua(): List<DamageReport>
    @Query("SELECT * FROM damage_reports WHERE deleted = 0 ORDER BY reportedDay DESC") fun watchAll(): Flow<List<DamageReport>>
    @Query("SELECT * FROM damage_reports WHERE deleted = 0") suspend fun all(): List<DamageReport>
    @Query("SELECT * FROM damage_reports WHERE deleted = 0 AND assetId = :assetId ORDER BY reportedDay DESC")
    fun watchFor(assetId: String): Flow<List<DamageReport>>
    @Query("SELECT * FROM damage_reports WHERE id = :id") suspend fun get(id: String): DamageReport?
}

@Dao
interface DocumentDao : DaoDasar<Document> {
    @Query("SELECT * FROM documents") suspend fun semua(): List<Document>
    @Query("SELECT * FROM documents WHERE deleted = 0 AND replacedById IS NULL ORDER BY validUntilDay")
    fun watchCurrent(): Flow<List<Document>>
    @Query("SELECT * FROM documents WHERE deleted = 0 AND replacedById IS NULL") suspend fun current(): List<Document>
    @Query("SELECT * FROM documents WHERE deleted = 0") suspend fun all(): List<Document>
    @Query("SELECT * FROM documents WHERE deleted = 0 AND assetId = :assetId ORDER BY validUntilDay DESC")
    fun watchFor(assetId: String): Flow<List<Document>>
    @Query("SELECT * FROM documents WHERE id = :id") suspend fun get(id: String): Document?
}

@Dao
interface MeterDao : DaoDasar<MeterReading> {
    @Query("SELECT * FROM meter_readings") suspend fun semua(): List<MeterReading>
    @Query("SELECT * FROM meter_readings WHERE deleted = 0 AND assetId = :assetId ORDER BY day DESC, value DESC")
    fun watchFor(assetId: String): Flow<List<MeterReading>>
    @Query("SELECT * FROM meter_readings WHERE deleted = 0 AND assetId = :assetId ORDER BY day DESC, value DESC")
    suspend fun forAsset(assetId: String): List<MeterReading>
    @Query("SELECT * FROM meter_readings WHERE deleted = 0") suspend fun all(): List<MeterReading>
    @Query("SELECT * FROM meter_readings WHERE deleted = 0") fun watchAll(): Flow<List<MeterReading>>
}

@Dao
interface ChangeLogDao : DaoDasar<ChangeLog> {
    @Query("SELECT * FROM change_log") suspend fun semua(): List<ChangeLog>
    @Query("SELECT * FROM change_log WHERE deleted = 0") suspend fun all(): List<ChangeLog>
}
