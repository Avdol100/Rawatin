package id.rawatin.app.data

import androidx.room.withTransaction
import id.rawatin.app.domain.Fmt
import id.rawatin.app.domain.Jadwal
import id.rawatin.app.domain.Kategoris
import id.rawatin.app.domain.TemplateJadwal
import id.rawatin.app.domain.JenisDokumen

/**
 * Semua proses bisnis PRD ada di sini, supaya layar hanya memanggil satu pintu.
 * Data tidak pernah dikirim ke mana pun. Cap waktu ubah diisi otomatis oleh DaoDasar.upsert.
 */
class Repo(val db: AppDatabase) {
    private fun onChanged() {}

    private fun hari() = Fmt.hariIni()

    suspend fun household(): Household? = db.households().get()

    suspend fun ubahRumah(r: Household, nama: String, pemilik: String) =
        db.households().upsert(r.copy(name = nama.trim().ifBlank { r.name }, ownerName = pemilik.trim().ifBlank { r.ownerName }))
    private suspend fun hid(): String = household()?.id ?: error("Rumah tangga belum dibuat")
    private suspend fun namaSaya(): String = household()?.ownerName ?: "Saya"

    // ---------- Rumah tangga & lokasi ----------

    suspend fun buatRumahTangga(namaRumah: String, namaPemilik: String, ruangan: List<String>): Household {
        val h = Household(name = namaRumah.ifBlank { "Rumahku" }, ownerName = namaPemilik.ifBlank { "Saya" })
        db.withTransaction {
            db.households().upsert(h)
            val rumah = Location(householdId = h.id, name = h.name)
            db.locations().upsert(rumah)
            ruangan.filter { it.isNotBlank() }.forEach {
                db.locations().upsert(Location(householdId = h.id, name = it.trim(), parentId = rumah.id))
            }
        }
        onChanged()
        return h
    }

    suspend fun tambahLokasi(nama: String, parentId: String?): Location {
        val l = Location(householdId = hid(), name = nama.trim(), parentId = parentId)
        db.locations().upsert(l); onChanged(); return l
    }

    // ---------- Aset (proses 1) ----------

    suspend fun simpanAsetBaru(
        aset: Asset,
        jadwal: List<TemplateJadwal>,
        terakhirServisHari: Long?,
        kmAwal: Long?,
    ) {
        val h = hid()
        val a = aset.copy(householdId = h, picName = aset.picName.ifBlank { namaSaya() })
        val mulai = terakhirServisHari ?: hari()
        db.withTransaction {
            db.assets().upsert(a)
            if (kmAwal != null) db.meters().upsert(MeterReading(householdId = h, assetId = a.id, day = hari(), value = kmAwal))
            jadwal.forEach {
                db.schedules().upsert(
                    Schedule(
                        householdId = h, assetId = a.id, title = it.judul,
                        intervalDays = it.tiapHari, intervalKm = it.tiapKm,
                        lastDoneDay = mulai, lastDoneMeter = if (it.tiapKm != null) kmAwal else null,
                    )
                )
            }
            a.warrantyUntilDay?.let {
                db.documents().upsert(Document(householdId = h, assetId = a.id, type = "Garansi", validFromDay = a.purchaseDay, validUntilDay = it))
            }
        }
        segarkanTugas()
        onChanged()
    }

    suspend fun ubahAset(a: Asset) {
        db.assets().upsert(a); onChanged()
    }

    /** Disimpan: jadwal dijeda. Aktif lagi: jadwal jalan lagi (PRD proses 7). */
    suspend fun ubahStatus(asetId: String, status: String) {
        val a = db.assets().get(asetId) ?: return
        db.withTransaction {
            db.assets().upsert(a.copy(status = status))
            val jeda = status == StatusAset.DISIMPAN
            db.schedules().all().filter { it.assetId == asetId }.forEach {
                db.schedules().upsert(it.copy(paused = jeda))
            }
        }
        segarkanTugas(); onChanged()
    }

    /** Hapus hanya untuk salah input dan aset tanpa riwayat (A-03). */
    suspend fun bisaDihapus(asetId: String): Boolean =
        db.logs().all().none { it.assetId == asetId } && db.damages().all().none { it.assetId == asetId }

    suspend fun hapusAset(asetId: String) {
        val a = db.assets().get(asetId) ?: return
        if (!bisaDihapus(asetId)) error("Aset ini sudah punya riwayat. Lepas aja, jangan dihapus.")
        db.withTransaction {
            db.assets().upsert(a.copy(deleted = true))
            db.schedules().all().filter { it.assetId == asetId }.forEach { db.schedules().upsert(it.copy(deleted = true)) }
            db.tasks().open().filter { it.assetId == asetId }.forEach { db.tasks().upsert(it.copy(deleted = true)) }
            db.documents().all().filter { it.assetId == asetId }.forEach { db.documents().upsert(it.copy(deleted = true)) }
        }
        onChanged()
    }

    // ---------- Jadwal & tugas (proses 2-3) ----------

    suspend fun simpanJadwal(s: Schedule) {
        db.schedules().upsert(s.copy(householdId = hid()))
        segarkanTugas(); onChanged()
    }

    suspend fun hapusJadwal(s: Schedule) {
        db.withTransaction {
            db.schedules().upsert(s.copy(deleted = true))
            db.tasks().openForSchedule(s.id)?.let { db.tasks().upsert(it.copy(deleted = true)) }
        }
        onChanged()
    }

    suspend fun jatuhTempo(s: Schedule): Long? {
        val bacaan = db.meters().forAsset(s.assetId).map { Jadwal.Pembacaan(it.day, it.value) }
        return Jadwal.jatuhTempo(s.lastDoneDay, s.lastDoneMeter, s.intervalDays, s.intervalKm, bacaan, hari())
    }

    /** Buat tugas untuk jadwal yang jatuh temponya tinggal 7 hari; satu jadwal satu tugas terbuka (A-06, A-07). */
    suspend fun segarkanTugas() {
        val today = hari()
        val aset = db.assets().all().associateBy { it.id }
        db.withTransaction {
            for (s in db.schedules().all()) {
                if (s.paused) continue
                val a = aset[s.assetId] ?: continue
                if (a.status == StatusAset.DILEPAS || a.status == StatusAset.DISIMPAN) continue
                val due = jatuhTempo(s)
                val buka = db.tasks().openForSchedule(s.id)
                if (buka == null && Jadwal.perluBuatTugas(due, today)) {
                    db.tasks().upsert(Task(householdId = s.householdId, assetId = s.assetId, scheduleId = s.id, title = s.title, dueDay = due!!))
                } else if (buka != null && due != null && buka.snoozeCount == 0 && s.intervalKm != null && due != buka.dueDay) {
                    // Taksiran berbasis km bergeser mengikuti pemakaian terbaru.
                    db.tasks().upsert(buka.copy(dueDay = due))
                }
            }
        }
    }

    suspend fun tugasSekali(asetId: String, judul: String, dueDay: Long) {
        db.tasks().upsert(Task(householdId = hid(), assetId = asetId, title = judul, dueDay = dueDay)); onChanged()
    }

    /** Selesaikan tugas: catat perawatan, tutup tugas, hitung jatuh tempo berikutnya dari pekerjaan ini (A-04). */
    suspend fun selesaikanTugas(task: Task, log: MaintenanceLog) {
        val h = hid()
        db.withTransaction {
            val l = log.copy(householdId = h, assetId = task.assetId, taskId = task.id)
            db.logs().upsert(l)
            db.tasks().upsert(task.copy(status = StatusTugas.SELESAI, closedDay = l.day))
            l.meter?.let { catatMeterDalam(task.assetId, it, l.day, false) }
            task.scheduleId?.let { sid ->
                db.schedules().get(sid)?.let { s ->
                    val meter = l.meter ?: db.meters().forAsset(task.assetId).firstOrNull()?.value
                    db.schedules().upsert(s.copy(lastDoneDay = l.day, lastDoneMeter = if (s.intervalKm != null) meter else s.lastDoneMeter))
                }
            }
            task.damageId?.let { did ->
                db.damages().get(did)?.let { d ->
                    db.damages().upsert(d.copy(status = StatusRusak.SELESAI, cost = l.cost, action = l.work, closedDay = l.day))
                }
                db.assets().get(task.assetId)?.let { a ->
                    if (a.status == StatusAset.DIPERBAIKI) db.assets().upsert(a.copy(status = StatusAset.AKTIF))
                }
            }
        }
        segarkanTugas(); onChanged()
    }

    /** Tunda wajib dengan tanggal baru (A-08). */
    suspend fun tundaTugas(task: Task, hariBaru: Long) {
        require(hariBaru > hari()) { "Tanggal baru harus setelah hari ini" }
        db.tasks().upsert(task.copy(dueDay = hariBaru, snoozeCount = task.snoozeCount + 1)); onChanged()
    }

    /** Lewati wajib dengan alasan; tetap tercatat, dan siklus berikutnya dihitung dari tanggal jatuh tempo (A-08). */
    suspend fun lewatiTugas(task: Task, alasan: String) {
        require(alasan.isNotBlank()) { "Alasannya diisi dulu ya" }
        db.withTransaction {
            db.tasks().upsert(task.copy(status = StatusTugas.DILEWATI, skipReason = alasan, closedDay = hari()))
            task.scheduleId?.let { sid ->
                db.schedules().get(sid)?.let { s ->
                    val meter = db.meters().forAsset(task.assetId).firstOrNull()?.value
                    // Siklus berikutnya dihitung dari tanggal jatuh tempo; kalau itu pun sudah lewat,
                    // lompat per interval sampai siklus yang belum lewat, supaya tidak langsung telat lagi.
                    var dasar = maxOf(task.dueDay, s.lastDoneDay)
                    val n = s.intervalDays
                    if (n != null && n > 0) while (dasar + n <= hari()) dasar += n
                    db.schedules().upsert(s.copy(lastDoneDay = dasar, lastDoneMeter = if (s.intervalKm != null) meter else s.lastDoneMeter))
                }
            }
        }
        segarkanTugas(); onChanged()
    }

    // ---------- Catatan perawatan ----------

    suspend fun catatPerawatan(log: MaintenanceLog) {
        require(log.day <= hari()) { "Catatan nggak boleh bertanggal di masa depan" }
        db.withTransaction {
            db.logs().upsert(log.copy(householdId = hid()))
            log.meter?.let { catatMeterDalam(log.assetId, it, log.day, false) }
        }
        segarkanTugas(); onChanged()
    }

    /** Koreksi catatan; perubahan tanggal dan biaya dicatat siapa dan kapan (A-11). */
    suspend fun koreksiCatatan(lama: MaintenanceLog, baru: MaintenanceLog) {
        require(baru.day <= hari()) { "Catatan nggak boleh bertanggal di masa depan" }
        val h = hid(); val siapa = namaSaya()
        db.withTransaction {
            if (lama.day != baru.day) db.changes().upsert(ChangeLog(householdId = h, entity = "maintenance_logs", entityId = lama.id, field = "day", oldValue = Fmt.tanggal(lama.day), newValue = Fmt.tanggal(baru.day), byName = siapa))
            if (lama.cost != baru.cost) db.changes().upsert(ChangeLog(householdId = h, entity = "maintenance_logs", entityId = lama.id, field = "cost", oldValue = lama.cost.toString(), newValue = baru.cost.toString(), byName = siapa))
            db.logs().upsert(baru)
        }
        onChanged()
    }

    // ---------- Meter (proses 6) ----------

    private suspend fun catatMeterDalam(asetId: String, nilai: Long, day: Long, ganti: Boolean) {
        val terakhir = db.meters().forAsset(asetId).firstOrNull()?.value
        require(Jadwal.meterSah(nilai, terakhir, ganti)) { "Kilometer nggak boleh lebih kecil dari sebelumnya (${Fmt.angka(terakhir)})" }
        db.meters().upsert(MeterReading(householdId = hid(), assetId = asetId, day = day, value = nilai, meterReplaced = ganti))
    }

    suspend fun catatMeter(asetId: String, nilai: Long, gantiMeter: Boolean = false) {
        db.withTransaction { catatMeterDalam(asetId, nilai, hari(), gantiMeter) }
        segarkanTugas(); onChanged()
    }

    // ---------- Kerusakan (proses 4) ----------

    suspend fun laporRusak(d: DamageReport) {
        db.damages().upsert(d.copy(householdId = hid(), reportedDay = hari())); onChanged()
    }

    suspend fun ubahRusak(d: DamageReport, statusBaru: String) {
        db.withTransaction {
            db.damages().upsert(d.copy(status = statusBaru))
            val a = db.assets().get(d.assetId)
            if (a != null && statusBaru == StatusRusak.DIKERJAKAN && a.status == StatusAset.AKTIF) {
                db.assets().upsert(a.copy(status = StatusAset.DIPERBAIKI))
            }
        }
        onChanged()
    }

    /** Tutup laporan dengan satu hasil (A-15); aset kembali Aktif (A-14). */
    suspend fun tutupRusak(d: DamageReport, hasil: String, penyebab: String, tindakan: String, biaya: Long?, vendor: String, garansiPerbaikanHari: Long?) {
        require(hasil in StatusRusak.tertutup)
        val h = hid()
        db.withTransaction {
            db.damages().upsert(d.copy(status = hasil, cause = penyebab, action = tindakan, cost = biaya, closedDay = hari()))
            if (hasil != StatusRusak.TIDAK_DIPERBAIKI) {
                db.logs().upsert(
                    MaintenanceLog(
                        householdId = h, assetId = d.assetId, day = hari(),
                        work = if (hasil == StatusRusak.DIKLAIM) "Klaim garansi: ${d.symptom}" else "Perbaikan: ${d.symptom}",
                        cost = biaya ?: 0, vendor = vendor, notes = listOf(penyebab, tindakan).filter { it.isNotBlank() }.joinToString(" — "),
                        repairWarrantyUntilDay = garansiPerbaikanHari,
                    )
                )
            }
            db.assets().get(d.assetId)?.let { a ->
                if (a.status == StatusAset.DIPERBAIKI) db.assets().upsert(a.copy(status = StatusAset.AKTIF))
            }
        }
        onChanged()
    }

    // ---------- Dokumen (proses 5) ----------

    suspend fun simpanDokumen(d: Document) {
        db.documents().upsert(d.copy(householdId = hid())); onChanged()
    }

    /**
     * Pajak tahunan & STNK 5 tahunan dari formulir kendaraan: perbarui dokumen yang masih berlaku
     * kalau sudah ada (jenis sama), kalau belum ada buat baru. Nomor dokumen = nopol.
     */
    suspend fun simpanDokumenKendaraan(asetId: String, nopol: String, pajakSampai: Long?, biayaPajak: Long?, stnkSampai: Long?) {
        val h = hid()
        val ada = db.documents().all().filter { it.assetId == asetId && !it.deleted && it.replacedById == null }
        db.withTransaction {
            listOf(JenisDokumen.PAJAK to pajakSampai, JenisDokumen.STNK to stnkSampai).forEach { (jenis, sampai) ->
                if (sampai == null) return@forEach
                val lama = ada.firstOrNull { it.type == jenis }
                val biaya = if (jenis == JenisDokumen.PAJAK) biayaPajak else null
                val d = lama?.copy(validUntilDay = sampai, number = nopol.ifBlank { lama.number }, cost = biaya ?: lama.cost)
                    ?: Document(householdId = h, assetId = asetId, type = jenis, number = nopol, validUntilDay = sampai, cost = biaya)
                db.documents().upsert(d)
            }
        }
        onChanged()
    }

    /** Perpanjang: dokumen baru, yang lama tetap di riwayat (A-17). */
    suspend fun perpanjang(lama: Document, berlakuSampai: Long, biaya: Long?, nomor: String) {
        val baru = Document(householdId = hid(), assetId = lama.assetId, type = lama.type, number = nomor.ifBlank { lama.number }, validFromDay = hari(), validUntilDay = berlakuSampai, cost = biaya)
        db.withTransaction {
            db.documents().upsert(baru)
            db.documents().upsert(lama.copy(replacedById = baru.id))
            if (biaya != null && biaya > 0) {
                db.logs().upsert(MaintenanceLog(householdId = baru.householdId, assetId = lama.assetId, day = hari(), work = "Perpanjang ${lama.type}", cost = biaya))
            }
        }
        onChanged()
    }

    // ---------- Pelepasan (proses 9) ----------

    suspend fun lepasAset(asetId: String, alasan: String, day: Long, hargaJual: Long?) {
        val a = db.assets().get(asetId) ?: return
        db.withTransaction {
            db.assets().upsert(a.copy(status = StatusAset.DILEPAS, disposeReason = alasan, disposedDay = day, salePrice = hargaJual))
            db.tasks().open().filter { it.assetId == asetId }.forEach {
                db.tasks().upsert(it.copy(status = StatusTugas.DILEWATI, skipReason = "Aset dilepas", closedDay = hari()))
            }
            db.schedules().all().filter { it.assetId == asetId }.forEach {
                db.schedules().upsert(it.copy(paused = true))
            }
        }
        onChanged()
    }

    // ---------- Ringkasan ----------

    suspend fun totalBiaya(asetId: String): Long = db.logs().all().filter { it.assetId == asetId }.sumOf { it.cost }

    /** Untuk keputusan perbaiki atau ganti (PRD proses 4). */
    suspend fun persenBiayaDariHarga(asetId: String): Int? {
        val a = db.assets().get(asetId) ?: return null
        val harga = a.purchasePrice ?: return null
        if (harga <= 0) return null
        return ((totalBiaya(asetId) * 100) / harga).toInt()
    }

    fun kategoriDari(a: Asset) = Kategoris.cari(a.categoryKey)

    /** Hapus semua data di HP. */
    suspend fun hapusSemuaLokal() {
        // clearAllTables tidak boleh di thread utama (bikin aplikasi tertutup).
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { db.clearAllTables() }
        onChanged()
    }
}
