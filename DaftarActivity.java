package com.example.motocare;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DaftarActivity extends AppCompatActivity {

    private EditText etNama, etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daftar);
        Ui.tekan(findViewById(R.id.btnDaftar));
        etNama = findViewById(R.id.etNama);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        findViewById(R.id.btnDaftar).setOnClickListener(v -> daftar());
        findViewById(R.id.btnMasuk).setOnClickListener(v -> finish());
        Ui.tekan(findViewById(R.id.btnMasuk));
        Ui.masuk(findViewById(R.id.konten));
    }

    private void daftar() {
        String nama = etNama.getText().toString().trim();
        String email = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString();

        String galat = null;
        if (nama.isEmpty()) galat = "Nama wajib diisi";
        else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) galat = "Format email tidak valid";
        else if (password.length() < 6) galat = "Kata sandi minimal 6 karakter";
        if (galat != null) {
            Toast.makeText(this, galat, Toast.LENGTH_SHORT).show();
            return;
        }

        Util.IO.execute(() -> {
            AppDatabase db = AppDatabase.get(this);
            if (db.penggunaDao().byEmail(email) != null) {
                runOnUiThread(() -> Toast.makeText(this, "Email sudah terdaftar", Toast.LENGTH_SHORT).show());
                return;
            }
            Pengguna p = new Pengguna();
            p.nama = nama;
            p.email = email;
            p.passwordHash = Util.buatHash(password);
            p.id = (int) db.penggunaDao().insert(p);
            runOnUiThread(() -> {
                Util.setPenggunaAktif(this, p.id);
                Toast.makeText(this, "Registrasi berhasil", Toast.LENGTH_SHORT).show();
                Intent i = new Intent(this, MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
            });
        });
    }
}
