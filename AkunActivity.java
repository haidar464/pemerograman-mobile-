package com.example.motocare;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AkunActivity extends AppCompatActivity {

    private TextView tvAvatar, tvNama, tvEmail, tvStatMotor, tvStatServis, tvStatBiaya;
    private String namaSekarang = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Util.penggunaAktif(this) < 0) {
            keLogin();
            return;
        }
        setContentView(R.layout.activity_akun);
        Ui.nav(this, 3);

        tvAvatar = findViewById(R.id.tvAvatarBesar);
        tvNama = findViewById(R.id.tvNama);
        tvEmail = findViewById(R.id.tvEmail);
        tvStatMotor = findViewById(R.id.tvStatMotor);
        tvStatServis = findViewById(R.id.tvStatServis);
        tvStatBiaya = findViewById(R.id.tvStatBiaya);

        findViewById(R.id.menuMotor).setOnClickListener(v -> startActivity(new Intent(this, MotorSayaActivity.class)));
        findViewById(R.id.menuNotif).setOnClickListener(v -> startActivity(new Intent(this, NotifikasiActivity.class)));
        findViewById(R.id.menuNama).setOnClickListener(v -> dialogNama());
        findViewById(R.id.menuTentang).setOnClickListener(v -> dialogTentang());
        findViewById(R.id.btnKeluar).setOnClickListener(v -> Dialogs.tampil(this, "Keluar dari akun?",
                "Data Anda tetap tersimpan di perangkat.", null, "KELUAR", () -> {
                    Util.keluar(this);
                    keLogin();
                    return true;
                }));

        Ui.tekan(findViewById(R.id.menuMotor), findViewById(R.id.menuNotif), findViewById(R.id.menuNama),
                findViewById(R.id.menuTentang), findViewById(R.id.btnKeluar));
        Ui.masuk(findViewById(R.id.tvAvatarBesar), findViewById(R.id.barisStat), findViewById(R.id.menuMotor),
                findViewById(R.id.menuNotif), findViewById(R.id.menuNama), findViewById(R.id.menuTentang));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tvNama == null) return;
        muat();
    }

    private void muat() {
        Util.IO.execute(() -> {
            AppDatabase db = AppDatabase.get(this);
            int uid = Util.penggunaAktif(this);
            Pengguna p = db.penggunaDao().byId(uid);
            if (p == null) return;
            int jmlMotor = db.motorDao().semua(uid).size();
            int jmlServis = db.servisDao().jumlahPengguna(uid);
            long total = db.servisDao().totalPengguna(uid);
            runOnUiThread(() -> {
                namaSekarang = p.nama;
                tvAvatar.setText(p.nama.isEmpty() ? "?" : p.nama.substring(0, 1).toUpperCase());
                tvNama.setText(p.nama);
                tvEmail.setText(p.email);
                tvStatMotor.setText(String.valueOf(jmlMotor));
                tvStatServis.setText(String.valueOf(jmlServis));
                tvStatBiaya.setText(Util.singkat(total));
            });
        });
    }

    private void dialogNama() {
        View in = Dialogs.input(this, "Nama", namaSekarang,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText et = Dialogs.isiInput(in);
        Dialogs.tampil(this, "Ubah nama", "Nama yang tampil pada profil kamu.", in, "SIMPAN NAMA", () -> {
            String baru = et.getText().toString().trim();
            if (baru.isEmpty()) {
                Toast.makeText(this, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show();
                return false;
            }
            Util.IO.execute(() -> {
                AppDatabase.get(this).penggunaDao().ubahNama(Util.penggunaAktif(this), baru);
                runOnUiThread(this::muat);
            });
            return true;
        });
    }

    private void dialogTentang() {
        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        TextView nama = new TextView(this);
        nama.setText("MotoCare");
        nama.setTextColor(getResources().getColor(R.color.mc_text));
        nama.setTextSize(20);
        nama.setTypeface(null, android.graphics.Typeface.BOLD);
        isi.addView(nama);
        isi.addView(Dialogs.teks(this, "Rawat motormu, tenang di jalan.", false));
        isi.addView(Dialogs.teks(this,
                "Catat servis, pantau kilometer, dan atur pengingat perawatan dalam satu aplikasi.", true));
        isi.addView(Dialogs.teks(this, "Versi 1.0  \u2022  Perawatan motor pintar", true));
        Dialogs.tampil(this, "Tentang aplikasi", null, isi, null, null);
    }

    private void keLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
