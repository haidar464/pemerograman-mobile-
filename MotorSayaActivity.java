package com.example.motocare;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class MotorSayaActivity extends AppCompatActivity {

    private TextView tvNama, tvDetail, tvKm, tvKondisi;
    private View kartuKondisi, btnCatat, btnRiwayat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_motor_saya);
        tvNama = findViewById(R.id.tvNama);
        tvDetail = findViewById(R.id.tvDetail);
        tvKm = findViewById(R.id.tvKm);
        tvKondisi = findViewById(R.id.tvKondisi);
        kartuKondisi = findViewById(R.id.kartuKondisi);
        btnCatat = findViewById(R.id.btnCatat);
        btnRiwayat = findViewById(R.id.btnRiwayat);
        View btnKelola = findViewById(R.id.btnKelola);
        View btnKembali = findViewById(R.id.btnKembali);

        btnCatat.setOnClickListener(v -> startActivity(new Intent(this, ServisActivity.class)));
        btnRiwayat.setOnClickListener(v -> startActivity(new Intent(this, RiwayatActivity.class)));
        btnKelola.setOnClickListener(v -> startActivity(new Intent(this, MotorActivity.class)));
        btnKembali.setOnClickListener(v -> finish());
        Ui.tekan(btnCatat, btnRiwayat, btnKelola, btnKembali);
        Ui.masuk(findViewById(R.id.kartuMotor), kartuKondisi, btnCatat, btnRiwayat, btnKelola, btnKembali);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Util.IO.execute(() -> {
            AppDatabase db = AppDatabase.get(this);
            Motor m = db.motorDao().byId(Util.motorAktif(this));
            List<JadwalServis> jadwal = m == null ? null : db.jadwalDao().byMotor(m.id);
            runOnUiThread(() -> tampil(m, jadwal));
        });
    }

    private void tampil(Motor m, List<JadwalServis> jadwal) {
        boolean ada = m != null;
        kartuKondisi.setVisibility(ada ? View.VISIBLE : View.GONE);
        btnCatat.setVisibility(ada ? View.VISIBLE : View.GONE);
        btnRiwayat.setVisibility(ada ? View.VISIBLE : View.GONE);
        if (!ada) {
            tvNama.setText("Belum ada motor");
            tvDetail.setText("Tekan Kelola data motor untuk menambah.");
            tvKm.setText("-");
            return;
        }
        tvNama.setText(m.merek + " " + m.tipe);
        tvDetail.setText(m.platNomor + "  \u2022  " + m.tahun);
        tvKm.setText(Util.angka(m.kmSaatIni) + " km");
        int nilai = Util.kondisi(jadwal, m.kmSaatIni);
        String label = nilai >= 70 ? "Kondisi baik" : nilai >= 40 ? "Perlu perhatian" : "Segera servis";
        tvKondisi.setText(nilai + "%  \u2022  " + label);
        tvKondisi.setTextColor(Util.warnaStatus(nilai));
    }
}
