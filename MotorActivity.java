package com.example.motocare;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MotorActivity extends AppCompatActivity {

    private EditText etMerek, etTipe, etPlat, etTahun, etKm, etKmBaru;
    private TextView tvAktif;
    private Button btnUpdateKm, btnHapus;
    private Motor aktif;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_motor);
        Ui.header(this, "Kelola motor");

        etMerek = findViewById(R.id.etMerek);
        etTipe = findViewById(R.id.etTipe);
        etPlat = findViewById(R.id.etPlat);
        etTahun = findViewById(R.id.etTahun);
        etKm = findViewById(R.id.etKm);
        etKmBaru = findViewById(R.id.etKmBaru);
        tvAktif = findViewById(R.id.tvAktif);
        btnUpdateKm = findViewById(R.id.btnUpdateKm);
        btnHapus = findViewById(R.id.btnHapus);

        findViewById(R.id.btnSimpan).setOnClickListener(v -> simpanMotor());
        btnUpdateKm.setOnClickListener(v -> updateKm());
        btnHapus.setOnClickListener(v -> konfirmasiHapus());

        muatAktif();
    }

    private void muatAktif() {
        Util.IO.execute(() -> {
            Motor m = AppDatabase.get(this).motorDao().byId(Util.motorAktif(this));
            runOnUiThread(() -> {
                aktif = m;
                boolean ada = m != null;
                btnUpdateKm.setEnabled(ada);
                btnHapus.setEnabled(ada);
                tvAktif.setText(ada ? m.nama() + "\nKilometer sekarang: " + Util.angka(m.kmSaatIni) + " km"
                        : "Belum ada motor aktif.");
            });
        });
    }

    private void simpanMotor() {
        String merek = etMerek.getText().toString().trim();
        String tipe = etTipe.getText().toString().trim();
        String plat = etPlat.getText().toString().trim().toUpperCase();
        int tahun = Util.toInt(etTahun);
        int km = Util.toInt(etKm);
        if (merek.isEmpty() || tipe.isEmpty() || plat.isEmpty() || tahun < 1980 || km < 0) {
            Toast.makeText(this, "Lengkapi semua data dengan benar", Toast.LENGTH_SHORT).show();
            return;
        }
        Util.IO.execute(() -> {
            AppDatabase db = AppDatabase.get(this);
            Motor m = new Motor();
            m.penggunaId = Util.penggunaAktif(this);
            m.merek = merek;
            m.tipe = tipe;
            m.platNomor = plat;
            m.tahun = tahun;
            m.kmSaatIni = km;
            m.id = (int) db.motorDao().insert(m);
            db.jadwalDao().insertAll(Util.jadwalDefault(m.id, m.kmSaatIni));
            Util.setMotorAktif(this, m.id);
            runOnUiThread(() -> {
                Toast.makeText(this, "Motor disimpan", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    private void updateKm() {
        int baru = Util.toInt(etKmBaru);
        if (aktif == null || baru < 0) {
            Toast.makeText(this, "Isi kilometer dengan benar", Toast.LENGTH_SHORT).show();
            return;
        }
        if (baru < aktif.kmSaatIni) {
            Toast.makeText(this, "Kilometer baru tidak boleh lebih kecil", Toast.LENGTH_SHORT).show();
            return;
        }
        aktif.kmSaatIni = baru;
        Util.IO.execute(() -> {
            AppDatabase.get(this).motorDao().update(aktif);
            runOnUiThread(() -> {
                Toast.makeText(this, "Kilometer diperbarui", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    private void konfirmasiHapus() {
        if (aktif == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Hapus motor?")
                .setMessage(aktif.nama() + " beserta seluruh riwayat dan jadwalnya akan dihapus.")
                .setPositiveButton("Hapus", (d, w) -> Util.IO.execute(() -> {
                    AppDatabase.get(this).motorDao().delete(aktif);
                    Util.setMotorAktif(this, -1);
                    runOnUiThread(this::finish);
                }))
                .setNegativeButton("Batal", null)
                .show();
    }
}
