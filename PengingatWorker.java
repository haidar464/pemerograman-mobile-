package com.example.motocare;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * PengingatWorker.java
 * FUNGSI: Tugas latar belakang (Background Worker) menggunakan Android WorkManager.
 * Berjalan secara berkala (periodic) untuk memeriksa apakah ada jadwal servis motor
 * yang sudah jatuh tempo atau mendekati batas kilometer, lalu otomatis mengirimkan notifikasi.
 */
public class PengingatWorker extends Worker {

    public PengingatWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context ctx = getApplicationContext();
        AppDatabase db = AppDatabase.get(ctx);
        SharedPreferences log = ctx.getSharedPreferences("notif_log", Context.MODE_PRIVATE);
        String hariIni = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());

        // Melakukan iterasi pada semua jadwal servis aktif di database
        for (JadwalServis j : db.jadwalDao().semuaAktif()) {
            Motor m = db.motorDao().byId(j.motorId);
            // Jika motor tidak ditemukan atau belum jatuh tempo, lewati
            if (m == null || !Util.jatuhTempo(j, m.kmSaatIni)) continue;

            // Mencegah pengiriman notifikasi berulang di hari yang sama untuk jadwal yang sama
            String kunci = "j" + j.id;
            if (hariIni.equals(log.getString(kunci, ""))) continue;
            log.edit().putString(kunci, hariIni).apply();

            // Menghitung sisa kilometer menuju servis
            long sisaKm = j.kmBerikutnya - m.kmSaatIni;
            String isi = m.nama() + ": " + j.jenisServis
                    + (sisaKm > 0 ? " sekitar " + Util.angka(sisaKm) + " km lagi"
                    : " sudah melewati batas kilometer")
                    + ", jadwal " + Util.tanggal(j.tglBerikutnya) + ".";

            // Simpan data notifikasi ke database lokal
            Notifikasi n = new Notifikasi();
            n.jadwalId = j.id;
            n.pesan = isi;
            n.waktuKirim = System.currentTimeMillis();
            n.status = "Terkirim";
            db.notifikasiDao().insert(n);

            // Tampilkan Push Notification ke perangkat pengguna melalui NotifHelper
            NotifHelper.tampil(ctx, j.id, "Waktunya servis", isi);
        }
        return Result.success(); // Menandakan bahwa worker berhasil menyelesaikan tugasnya
    }
}
