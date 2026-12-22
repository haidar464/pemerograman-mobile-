package com.example.motocare;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.Calendar;

public class ServisActivity extends AppCompatActivity {

    private TextView tvMotor, tvTanggal;
    private EditText etKm, etBiaya, etCatatan;
    private long tanggal = System.currentTimeMillis();
    private String jenis = Util.JENIS[0];
    private Motor motor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_servis);
        Ui.header(this, "Catat servis");

        tvMotor = findViewById(R.id.tvMotor);
        tvTanggal = findViewById(R.id.tvTanggal);
        etKm = findViewById(R.id.etKm);
        etBiaya = findViewById(R.id.etBiaya);
        etCatatan = findViewById(R.id.etCatatan);

        ChipGroup grup = findViewById(R.id.chipJenis);
        LayoutInflater inf = LayoutInflater.from(this);
        for (int i = 0; i < Util.JENIS.length; i++) {
            Chip c = (Chip) inf.inflate(R.layout.item_chip, grup, false);
            final String nama = Util.JENIS[i];
            c.setText(nama);
            c.setChecked(i == 0);
            c.setOnClickListener(v -> jenis = nama);
            grup.addView(c);
        }

        tvTanggal.setText(Util.tanggal(tanggal));
        findViewById(R.id.btnTanggal).setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(tanggal);
            new DatePickerDialog(this, (view, y, m, d) -> {
                Calendar x = Calendar.getInstance();
                x.set(y, m, d, 12, 0, 0);
                tanggal = x.getTimeInMillis();
                tvTanggal.setText(Util.tanggal(tanggal));
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });
        findViewById(R.id.btnSimpan).setOnClickListener(v -> simpan());
        Ui.tekan(findViewById(R.id.btnTanggal), findViewById(R.id.btnSimpan));

        Util.IO.execute(() -> {
            Motor m = AppDatabase.get(this).motorDao().byId(Util.motorAktif(this));
            runOnUiThread(() -> {
                motor = m;
                if (m != null) {
                    tvMotor.setText(m.nama());
                    etKm.setText(String.valueOf(m.kmSaatIni));
                }
            });
        });
    }

    private void simpan() {
        if (motor == null) {
            Toast.makeText(this, "Pilih atau tambah motor dulu", Toast.LENGTH_SHORT).show();
            return;
        }
        int km = Util.toInt(etKm);
        long biaya = etBiaya.getText().toString().trim().isEmpty() ? 0 : Util.toLong(etBiaya);
        if (km < 0 || biaya < 0) {
            Toast.makeText(this, "Kilometer dan biaya harus berupa angka", Toast.LENGTH_SHORT).show();
            return;
        }
        String jenisDipilih = jenis;
        String catatan = etCatatan.getText().toString().trim();
        long tgl = tanggal;

        Util.IO.execute(() -> {
            AppDatabase db = AppDatabase.get(this);
            RiwayatServis r = new RiwayatServis();
            r.motorId = motor.id;
            r.tanggal = tgl;
            r.kmServis = km;
            r.jenisServis = jenisDipilih;
            r.biaya = biaya;
            r.catatan = catatan;
            db.servisDao().insert(r);

            Motor m = db.motorDao().byId(motor.id);
            if (m != null && km > m.kmSaatIni) {
                m.kmSaatIni = km;
                db.motorDao().update(m);
            }
            JadwalServis j = db.jadwalDao().cari(motor.id, jenisDipilih);
            if (j != null) {
                j.kmBerikutnya = km + j.intervalKm;
                j.tglBerikutnya = Util.tambahBulan(tgl, j.intervalBulan);
                db.jadwalDao().update(j);
            }
            runOnUiThread(() -> {
                android.widget.LinearLayout isi = new android.widget.LinearLayout(this);
                isi.setOrientation(android.widget.LinearLayout.VERTICAL);
                isi.addView(Dialogs.teks(this, "Catatan perawatan berhasil disimpan.", false));
                isi.addView(Dialogs.teks(this,
                        "Jadwal servis berikutnya akan mengikuti interval pengingat yang kamu atur.", true));
                Dialogs.tampil(this, "Servis tersimpan", null, isi, "LIHAT RIWAYAT", () -> {
                    startActivity(new Intent(this, RiwayatActivity.class));
                    return true;
                }).setOnDismissListener(x -> finish());
            });
        });
    }
}
