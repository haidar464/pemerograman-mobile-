package com.example.motocare;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import java.util.ArrayList;
import java.util.List;

public class PengingatActivity extends AppCompatActivity {

    private LinearLayout wadah;
    private final List<JadwalServis> daftar = new ArrayList<>();
    private final List<View> baris = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pengingat);
        Ui.nav(this, 2);
        wadah = findViewById(R.id.wadah);
        findViewById(R.id.btnSimpan).setOnClickListener(v -> simpan());
        Ui.tekan(findViewById(R.id.btnSimpan));

        Util.IO.execute(() -> {
            List<JadwalServis> hasil = AppDatabase.get(this).jadwalDao().byMotor(Util.motorAktif(this));
            runOnUiThread(() -> {
                LayoutInflater inf = LayoutInflater.from(this);
                for (JadwalServis j : hasil) {
                    View v = inf.inflate(R.layout.item_pengingat, wadah, false);
                    ImageView ic = v.findViewById(R.id.ivIkon);
                    ic.setImageResource(Util.ikon(j.jenisServis));
                    ic.setColorFilter(Util.warnaJenis(j.jenisServis));
                    ((TextView) v.findViewById(R.id.tvJenis)).setText(j.jenisServis);
                    ((EditText) v.findViewById(R.id.etIntervalKm)).setText(String.valueOf(j.intervalKm));
                    ((EditText) v.findViewById(R.id.etIntervalBulan)).setText(String.valueOf(j.intervalBulan));
                    ((SwitchCompat) v.findViewById(R.id.swAktif)).setChecked(j.aktif);
                    wadah.addView(v);
                    daftar.add(j);
                    baris.add(v);
                }
                Ui.masuk(baris.toArray(new View[0]));
            });
        });
    }

    private void simpan() {
        for (View v : baris) {
            int km = Util.toInt(v.findViewById(R.id.etIntervalKm));
            int bulan = Util.toInt(v.findViewById(R.id.etIntervalBulan));
            if (km <= 0 || bulan <= 0) {
                Toast.makeText(this, "Interval harus berupa angka lebih dari 0", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        for (int i = 0; i < daftar.size(); i++) {
            JadwalServis j = daftar.get(i);
            View v = baris.get(i);
            int km = Util.toInt(v.findViewById(R.id.etIntervalKm));
            int bulan = Util.toInt(v.findViewById(R.id.etIntervalBulan));
            j.kmBerikutnya = j.kmBerikutnya - j.intervalKm + km;
            j.tglBerikutnya = Util.tambahBulan(j.tglBerikutnya, bulan - j.intervalBulan);
            j.intervalKm = km;
            j.intervalBulan = bulan;
            j.aktif = ((SwitchCompat) v.findViewById(R.id.swAktif)).isChecked();
        }
        Util.IO.execute(() -> {
            for (JadwalServis j : daftar) AppDatabase.get(this).jadwalDao().update(j);
            runOnUiThread(() -> {
                LinearLayout isi = new LinearLayout(this);
                isi.setOrientation(LinearLayout.VERTICAL);
                isi.addView(Dialogs.teks(this, "Jadwal perawatanmu sudah diperbarui.", false));
                isi.addView(Dialogs.teks(this,
                        "Pengingat yang aktif siap menemani perjalananmu.", true));
                Dialogs.tampil(this, "Pengaturan tersimpan", null, isi, "SELESAI", () -> true)
                        .setOnDismissListener(x -> finish());
            });
        });
    }
}
