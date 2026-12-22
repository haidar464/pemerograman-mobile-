package com.example.motocare;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;

import com.google.android.material.textfield.TextInputLayout;

/** Dialog bergaya kartu gelap dengan tombol tutup (X) dan tombol aksi gradasi. */
public final class Dialogs {
    private Dialogs() {
    }

    public interface Aksi {
        /** Mengembalikan true bila dialog boleh ditutup. */
        boolean jalan();
    }

    public static AlertDialog tampil(Activity a, String judul, String sub, View isi,
                                     String teksAksi, Aksi aksi) {
        View v = LayoutInflater.from(a).inflate(R.layout.dialog_mc, null);
        ((TextView) v.findViewById(R.id.tvJudulDialog)).setText(judul);
        TextView tvSub = v.findViewById(R.id.tvSubDialog);
        if (sub != null) {
            tvSub.setText(sub);
            tvSub.setVisibility(View.VISIBLE);
        }
        LinearLayout wadah = v.findViewById(R.id.isi);
        if (isi != null) wadah.addView(isi);

        AlertDialog d = new AlertDialog.Builder(a).setView(v).create();
        AppCompatButton btn = v.findViewById(R.id.btnAksi);
        if (teksAksi == null) {
            btn.setVisibility(View.GONE);
        } else {
            btn.setText(teksAksi);
            btn.setOnClickListener(x -> {
                if (aksi == null || aksi.jalan()) d.dismiss();
            });
        }
        v.findViewById(R.id.btnTutup).setOnClickListener(x -> d.dismiss());
        d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        d.show();
        d.getWindow().setLayout((int) (a.getResources().getDisplayMetrics().widthPixels * 0.92f),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        return d;
    }

    public static TextView teks(Activity a, String isi, boolean kecil) {
        TextView t = new TextView(a);
        t.setText(isi);
        t.setTextColor(a.getResources().getColor(R.color.mc_text2));
        t.setTextSize(kecil ? 12 : 13);
        t.setPadding(0, Util.dp(a, 6), 0, 0);
        return t;
    }

    public static View input(Activity a, String label, String nilai, int inputType) {
        View v = LayoutInflater.from(a).inflate(R.layout.view_input_dialog, null);
        ((TextInputLayout) v).setHint(label);
        EditText et = v.findViewById(R.id.etDialog);
        et.setInputType(inputType);
        et.setText(nilai);
        return v;
    }

    public static EditText isiInput(View input) {
        return input.findViewById(R.id.etDialog);
    }

    public static View info(Activity a, String judul, String isi, String link, Runnable klik) {
        View v = LayoutInflater.from(a).inflate(R.layout.item_info_dialog, null);
        ((TextView) v.findViewById(R.id.tvInfoJudul)).setText(judul);
        ((TextView) v.findViewById(R.id.tvInfoIsi)).setText(isi);
        ((TextView) v.findViewById(R.id.tvInfoLink)).setText(link);
        v.setOnClickListener(x -> klik.run());
        Ui.tekan(v);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Util.dp(a, 10);
        v.setLayoutParams(lp);
        return v;
    }
}
