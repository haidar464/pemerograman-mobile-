package com.example.motocare;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private TextView tvSapaan, tvAvatar, tvNamaMotor, tvPlat, tvTahun, tvBadge, tvJadwalJudul;
    private View kartuHero, kartuKosong, barisTile;
    private GaugeView gauge;
    private LinearLayout odometer, wadah;
    private List<Motor> daftarMotor = new ArrayList<>();
    private List<JadwalServis> jadwalAktif = new ArrayList<>();
    private Motor motorAktif;
    private boolean heroSudahMuncul = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Util.penggunaAktif(this) < 0) {
            keLogin();
            return;
        }
        setContentView(R.layout.activity_main);

        tvSapaan = findViewById(R.id.tvSapaan);
        tvAvatar = findViewById(R.id.tvAvatar);
        tvNamaMotor = findViewById(R.id.tvNamaMotor);
        tvPlat = findViewById(R.id.tvPlat);
        tvTahun = findViewById(R.id.tvTahun);
        tvBadge = findViewById(R.id.tvBadge);
        tvJadwalJudul = findViewById(R.id.tvJadwalJudul);
        kartuHero = findViewById(R.id.kartuHero);
        kartuKosong = findViewById(R.id.kartuKosong);
        barisTile = findViewById(R.id.barisTile);
        gauge = findViewById(R.id.gauge);
        odometer = findViewById(R.id.odometer);
        wadah = findViewById(R.id.wadah);

        Ui.nav(this, 0);
        View tileServis = findViewById(R.id.tileServis);
        View tileKm = findViewById(R.id.tileKm);
        View tileNotif = findViewById(R.id.tileNotif);
        View tileMotor = findViewById(R.id.tileMotor);
        View btnTambah = findViewById(R.id.btnTambahPertama);
        Ui.tekan(kartuHero, tileServis, tileKm, tileNotif, tileMotor, btnTambah, tvAvatar);

        tileServis.setOnClickListener(v -> startActivity(new Intent(this, ServisActivity.class)));
        tileKm.setOnClickListener(v -> dialogKm());
        tileNotif.setOnClickListener(v -> dialogNotif());
        tileMotor.setOnClickListener(v -> startActivity(new Intent(this, MotorSayaActivity.class)));
        btnTambah.setOnClickListener(v -> startActivity(new Intent(this, MotorActivity.class)));
        tvAvatar.setOnClickListener(v -> startActivity(new Intent(this, AkunActivity.class)));
        kartuHero.setOnClickListener(v -> pilihMotor());

        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        WorkManager.getInstance(this).enqueueUniquePeriodicWork("pengingat_berkala",
                ExistingPeriodicWorkPolicy.KEEP,
                new PeriodicWorkRequest.Builder(PengingatWorker.class, 12, TimeUnit.HOURS).build());
    }

    private void keLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Util.penggunaAktif(this) < 0 || tvSapaan == null) return;
        muat();
        WorkManager.getInstance(this).enqueue(OneTimeWorkRequest.from(PengingatWorker.class));
    }

    private void muat() {
        Util.IO.execute(() -> {
            AppDatabase db = AppDatabase.get(this);
            int uid = Util.penggunaAktif(this);
            Pengguna pengguna = db.penggunaDao().byId(uid);
            if (pengguna == null) {
                Util.keluar(this);
                runOnUiThread(this::keLogin);
                return;
            }
            List<Motor> semua = db.motorDao().semua(uid);
            Motor aktif = null;
            int idAktif = Util.motorAktif(this);
            for (Motor m : semua) {
                if (m.id == idAktif) aktif = m;
            }
            if (aktif == null && !semua.isEmpty()) {
                aktif = semua.get(0);
                Util.setMotorAktif(this, aktif.id);
            }
            List<JadwalServis> jadwal = aktif == null ? new ArrayList<>()
                    : db.jadwalDao().byMotor(aktif.id);
            int baru = db.notifikasiDao().belumDibaca(uid);
            final Motor hasil = aktif;
            runOnUiThread(() -> tampil(pengguna.nama, semua, hasil, jadwal, baru));
        });
    }

    private void tampil(String nama, List<Motor> semua, Motor aktif,
                        List<JadwalServis> jadwal, int notifBaru) {
        daftarMotor = semua;
        motorAktif = aktif;
        jadwalAktif = jadwal;
        tvSapaan.setText("Halo, " + nama);
        tvAvatar.setText(nama.isEmpty() ? "?" : nama.substring(0, 1).toUpperCase());
        tvBadge.setVisibility(notifBaru > 0 ? View.VISIBLE : View.GONE);
        tvBadge.setText(String.valueOf(Math.min(notifBaru, 9)));

        boolean ada = aktif != null;
        kartuKosong.setVisibility(ada ? View.GONE : View.VISIBLE);
        kartuHero.setVisibility(ada ? View.VISIBLE : View.GONE);
        barisTile.setVisibility(ada ? View.VISIBLE : View.GONE);
        tvJadwalJudul.setVisibility(ada ? View.VISIBLE : View.GONE);
        wadah.removeAllViews();
        if (!ada) return;

        tvNamaMotor.setText(aktif.merek + " " + aktif.tipe);
        tvPlat.setText(aktif.platNomor);
        tvTahun.setText(String.valueOf(aktif.tahun));
        Ui.odometer(this, odometer, aktif.kmSaatIni);
        gauge.setNilai(Util.kondisi(jadwal, aktif.kmSaatIni));
        if (!heroSudahMuncul) {
            heroSudahMuncul = true;
            Ui.masuk(kartuHero, barisTile);
        }

        LayoutInflater inf = LayoutInflater.from(this);
        List<View> kartuBaru = new ArrayList<>();
        for (JadwalServis j : jadwal) {
            if (!j.aktif) continue;
            int persen = Util.persenSisa(j, aktif.kmSaatIni);
            int warna = Util.warnaStatus(persen);
            boolean due = Util.jatuhTempo(j, aktif.kmSaatIni);
            long sisaKm = j.kmBerikutnya - aktif.kmSaatIni;
            long sisaHari = Util.sisaHari(j.tglBerikutnya);
            String km = sisaKm >= 0 ? "Sisa " + Util.angka(sisaKm) + " km"
                    : "Lewat " + Util.angka(-sisaKm) + " km";
            String hari = sisaHari >= 0 ? sisaHari + " hari lagi" : "terlambat " + (-sisaHari) + " hari";

            View v = inf.inflate(R.layout.item_kartu_jadwal, wadah, false);
            ImageView ic = v.findViewById(R.id.ivIkon);
            ic.setImageResource(Util.ikon(j.jenisServis));
            ic.setColorFilter(warna);
            ((TextView) v.findViewById(R.id.tvJudul)).setText(j.jenisServis);
            ((TextView) v.findViewById(R.id.tvSub)).setText(km + "  \u2022  " + hari);
            v.findViewById(R.id.tvSegera).setVisibility(due ? View.VISIBLE : View.GONE);
            if (due) v.setBackgroundResource(R.drawable.bg_card_warn);
            ProgressBar pb = v.findViewById(R.id.progress);
            pb.setProgressTintList(ColorStateList.valueOf(warna));
            ObjectAnimator.ofInt(pb, "progress", 0, persen).setDuration(800).start();
            v.setOnClickListener(x -> startActivity(new Intent(this, ServisActivity.class)));
            Ui.tekan(v);
            wadah.addView(v);
            kartuBaru.add(v);
        }
        Ui.masuk(kartuBaru.toArray(new View[0]));
    }

    private void dialogKm() {
        if (motorAktif == null) return;
        View in = Dialogs.input(this, "Kilometer saat ini", String.valueOf(motorAktif.kmSaatIni),
                InputType.TYPE_CLASS_NUMBER);
        EditText et = Dialogs.isiInput(in);
        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.addView(in);
        isi.addView(Dialogs.teks(this, "Catat angka pada odometer setelah berkendara.", true));
        Dialogs.tampil(this, "Update km", "Perbarui odometer motormu.", isi, "SIMPAN KILOMETER", () -> {
            int baru = Util.toInt(et);
            if (baru < motorAktif.kmSaatIni) {
                Toast.makeText(this, "Kilometer tidak boleh lebih kecil", Toast.LENGTH_SHORT).show();
                return false;
            }
            motorAktif.kmSaatIni = baru;
            Util.IO.execute(() -> {
                AppDatabase.get(this).motorDao().update(motorAktif);
                runOnUiThread(this::muat);
            });
            return true;
        });
    }

    private void dialogNotif() {
        final AlertDialog[] dlg = new AlertDialog[1];
        Runnable tutup = () -> {
            if (dlg[0] != null) dlg[0].dismiss();
        };
        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        int n = 0;
        if (motorAktif != null) {
            for (JadwalServis j : jadwalAktif) {
                if (n >= 2) break;
                if (!Util.jatuhTempo(j, motorAktif.kmSaatIni)) continue;
                long sisaKm = j.kmBerikutnya - motorAktif.kmSaatIni;
                long sisaHari = Util.sisaHari(j.tglBerikutnya);
                String nama = j.jenisServis.substring(0, 1).toLowerCase() + j.jenisServis.substring(1);
                String isiTeks = (sisaKm >= 0 ? "Sisa " + Util.angka(sisaKm) + " km"
                        : "Lewat " + Util.angka(-sisaKm) + " km") + " atau "
                        + (sisaHari >= 0 ? sisaHari + " hari lagi." : "terlambat " + (-sisaHari) + " hari.");
                isi.addView(Dialogs.info(this, "Saatnya " + nama, isiTeks,
                        "Ketuk untuk mencatat servis \u2192", () -> {
                            tutup.run();
                            startActivity(new Intent(this, ServisActivity.class));
                        }));
                n++;
            }
        }
        isi.addView(Dialogs.info(this, "Pengingat perawatan aktif",
                "Oli mesin, kampas rem, dan rantai / CVT.",
                "Atur jadwal sesuai kebutuhanmu \u2192", () -> {
                    tutup.run();
                    startActivity(new Intent(this, PengingatActivity.class));
                }));
        dlg[0] = Dialogs.tampil(this, "Notifikasi", null, isi, "ATUR PENGINGAT", () -> {
            startActivity(new Intent(this, PengingatActivity.class));
            return true;
        });
        Util.IO.execute(() -> {
            AppDatabase.get(this).notifikasiDao().tandaiDibaca(Util.penggunaAktif(this));
            runOnUiThread(() -> tvBadge.setVisibility(View.GONE));
        });
    }

    private void pilihMotor() {
        String[] nama = new String[daftarMotor.size() + 1];
        for (int i = 0; i < daftarMotor.size(); i++) nama[i] = daftarMotor.get(i).nama();
        nama[nama.length - 1] = "+ Tambah motor baru";
        new AlertDialog.Builder(this)
                .setTitle("Pilih motor")
                .setItems(nama, (d, which) -> {
                    if (which == daftarMotor.size()) {
                        startActivity(new Intent(this, MotorActivity.class));
                    } else {
                        Util.setMotorAktif(this, daftarMotor.get(which).id);
                        muat();
                    }
                })
                .show();
    }
}
