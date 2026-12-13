package id.rawatin.app.data

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.DeleteColumn
import androidx.room.migration.AutoMigrationSpec
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Household::class, Location::class, Asset::class, Schedule::class, Task::class,
        MaintenanceLog::class, DamageReport::class, Document::class, MeterReading::class, ChangeLog::class,
    ],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2, spec = AppDatabase.BuangKolomSinkron::class)],
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun households(): HouseholdDao
    abstract fun locations(): LocationDao
    abstract fun assets(): AssetDao
    abstract fun schedules(): ScheduleDao
    abstract fun tasks(): TaskDao
    abstract fun logs(): LogDao
    abstract fun damages(): DamageDao
    abstract fun documents(): DocumentDao
    abstract fun meters(): MeterDao
    abstract fun changes(): ChangeLogDao

    /** v2: kolom "dirty" (sisa rancangan sinkron ke server) dibuang dari semua tabel; isi data tetap. */
    @DeleteColumn.Entries(
        DeleteColumn(tableName = "households", columnName = "dirty"),
        DeleteColumn(tableName = "locations", columnName = "dirty"),
        DeleteColumn(tableName = "assets", columnName = "dirty"),
        DeleteColumn(tableName = "schedules", columnName = "dirty"),
        DeleteColumn(tableName = "tasks", columnName = "dirty"),
        DeleteColumn(tableName = "maintenance_logs", columnName = "dirty"),
        DeleteColumn(tableName = "damage_reports", columnName = "dirty"),
        DeleteColumn(tableName = "documents", columnName = "dirty"),
        DeleteColumn(tableName = "meter_readings", columnName = "dirty"),
        DeleteColumn(tableName = "change_log", columnName = "dirty"),
    )
    class BuangKolomSinkron : AutoMigrationSpec

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "rawatin.db").build()
    }
}
