package com.example.motocare;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class RiwayatActivity extends AppCompatActivity {

    private TextView tvTotal, tvJumlah, tvKosong;
    private LinearLayout wadah;
    private List<RiwayatServis> data = new ArrayList<>();
    private String filter = null; // null = semua

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_riwayat);
        Ui.nav(this, 1);
        tvTotal = findViewById(R.id.tvTotal);
        tvJumlah = findViewById(R.id.tvJumlah);
        tvKosong = findViewById(R.id.tvKosong);
        wadah = findViewById(R.id.wadah);

        ChipGroup grup = findViewById(R.id.chipFilter);
        LayoutInflater inf = LayoutInflater.from(this);
        String[] label = new String[Util.JENIS.length + 1];
        label[0] = "Semua";
        System.arraycopy(Util.JENIS, 0, label, 1, Util.JENIS.length);
        for (int i = 0; i < label.length; i++) {
            Chip c = (Chip) inf.inflate(R.layout.item_chip, grup, false);
            c.setText(label[i]);
            c.setChecked(i == 0);
            final String nilai = i == 0 ? null : label[i];
            c.setOnClickListener(v -> {
                filter = nilai;
                tampil();
            });
            grup.addView(c);
        }
        Ui.masuk(findViewById(R.id.kartuTotal));
        muat();
    }

    private void muat() {
        Util.IO.execute(() -> {
            AppDatabase db = AppDatabase.get(this);
            int id = Util.motorAktif(this);
            List<RiwayatServis> hasil = db.servisDao().riwayat(id);
            long total = db.servisDao().totalBiaya(id);
            runOnUiThread(() -> {
                data = hasil;
                tvTotal.setText(Util.rupiah(total));
                tvJumlah.setText(hasil.size() + " servis");
                tampil();
            });
        });
    }

    private void tampil() {
        wadah.removeAllViews();
        LayoutInflater inf = LayoutInflater.from(this);
        List<View> kartuBaru = new ArrayList<>();
        for (RiwayatServis r : data) {
            if (filter != null && !filter.equals(r.jenisServis)) continue;
            int warna = Util.warnaJenis(r.jenisServis);
            View v = inf.inflate(R.layout.item_riwayat, wadah, false);
            v.findViewById(R.id.bar).setBackgroundColor(warna);
            ImageView ic = v.findViewById(R.id.ivIkon);
            ic.setImageResource(Util.ikon(r.jenisServis));
            ic.setColorFilter(warna);
            ((TextView) v.findViewById(R.id.tvJenis)).setText(r.jenisServis);
            ((TextView) v.findViewById(R.id.tvInfo)).setText(
                    Util.tanggal(r.tanggal) + "  \u2022  Km " + Util.angka(r.kmServis));
            ((TextView) v.findViewById(R.id.tvBiaya)).setText(Util.rupiah(r.biaya));
            TextView cat = v.findViewById(R.id.tvCatatan);
            if (r.catatan != null && !r.catatan.isEmpty()) {
                cat.setText(r.catatan);
                cat.setVisibility(View.VISIBLE);
            }
            v.setOnLongClickListener(x -> {
                new AlertDialog.Builder(this)
                        .setTitle("Hapus riwayat?")
                        .setMessage(Util.tanggal(r.tanggal) + " - " + r.jenisServis)
                        .setPositiveButton("Hapus", (d, w) -> Util.IO.execute(() -> {
                            AppDatabase.get(this).servisDao().delete(r);
                            runOnUiThread(this::muat);
                        }))
                        .setNegativeButton("Batal", null)
                        .show();
                return true;
            });
            Ui.tekan(v);
            wadah.addView(v);
            kartuBaru.add(v);
        }
        tvKosong.setVisibility(kartuBaru.isEmpty() ? View.VISIBLE : View.GONE);
        Ui.masuk(kartuBaru.toArray(new View[0]));
    }
}
