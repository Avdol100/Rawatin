package id.rawatin.app.notif

import id.rawatin.app.domain.Bahasa
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import id.rawatin.app.MainActivity
import id.rawatin.app.R
import id.rawatin.app.RawatinApp
import id.rawatin.app.data.StatusAset
import id.rawatin.app.domain.Fmt
import id.rawatin.app.domain.Kategoris
import id.rawatin.app.domain.Pengingat
import id.rawatin.app.domain.Rutin
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object Notif {
    const val KANAL = "pengingat"
    private const val ID_HARIAN = 7

    /** Dipanggil saat aplikasi mulai DAN saat bahasa diganti, supaya nama kanal di pengaturan HP ikut bahasa aplikasi. */
    fun siapkanKanal(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(KANAL, Bahasa.tr("Pengingat perawatan"), NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = Bahasa.tr("Servis, pajak, garansi, dan tugas perawatan yang jatuh tempo")
            }
        )
    }

    fun boleh(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun tampil(context: Context, judul: String, isi: String, id: Int = ID_HARIAN) {
        if (!boleh(context)) return
        val buka = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val n = NotificationCompat.Builder(context, KANAL)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(Bahasa.tr(judul))
            .setContentText(Bahasa.tr(isi.lineSequence().firstOrNull().orEmpty()))
            .setStyle(NotificationCompat.BigTextStyle().bigText(isi.lines().joinToString("\n") { Bahasa.tr(it) }))
            .setColor(0xFFC6FF3D.toInt())
            .setContentIntent(buka)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, n)
        } catch (_: SecurityException) { }
    }

    /** Pekerja harian pukul 07.00 waktu HP (PRD: pengingat pagi, bukan tengah malam). */
    fun jadwalkanHarian(context: Context) {
        val kini = LocalDateTime.now()
        var target = kini.toLocalDate().atTime(LocalTime.of(7, 0))
        if (!target.isAfter(kini)) target = target.plusDays(1)
        val tunda = Duration.between(kini, target).toMinutes()
        val req = PeriodicWorkRequestBuilder<PekerjaPengingat>(24, TimeUnit.HOURS)
            .setInitialDelay(tunda, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork("pengingat-harian", ExistingPeriodicWorkPolicy.UPDATE, req)
    }
}

/** Hitung semua pengingat hari ini dan kirim SATU pemberitahuan gabungan. */
class PekerjaPengingat(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as RawatinApp
        val prefs = app.getSharedPreferences("pengingat", Context.MODE_PRIVATE)
        val today = Fmt.hariIni()
        if (prefs.getLong("terakhir", -1) == today) return Result.success()

        val db = app.db
        app.repo.segarkanTugas()
        val aset = db.assets().all().associateBy { it.id }
        val tugas = db.tasks().open().mapNotNull { t ->
            val a = aset[t.assetId] ?: return@mapNotNull null
            Pengingat.TugasIn(t.id, t.title, a.name, t.dueDay, a.status)
        }
        val dok = db.documents().current().mapNotNull { d ->
            val a = aset[d.assetId] ?: return@mapNotNull null
            Pengingat.DokumenIn(d.id, d.type, a.name, d.validUntilDay, a.status)
        }
        val cekSemua = db.logs().all().filter { it.work == Rutin.JUDUL_CEK }.groupBy { it.assetId }.mapValues { (_, l) -> l.maxOf { it.day } }
        val meter = aset.values.filter { Kategoris.cari(it.categoryKey).pakaiKm && it.status != StatusAset.DILEPAS }.map { a ->
            Pengingat.MeterIn(
                a.id, a.name, db.meters().forAsset(a.id).firstOrNull()?.day, a.status,
                didaftar = Fmt.hariDari(a.createdAt),
                cekTerakhir = cekSemua[a.id],
            )
        }
        val butir = Pengingat.hariIni(today, tugas, dok, meter)
        Pengingat.ringkas(butir)?.let { (judul, isi) -> Notif.tampil(app, judul, isi) }
        prefs.edit().putLong("terakhir", today).apply()
        return Result.success()
    }
}
