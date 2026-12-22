package com.example.motocare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        findViewById(R.id.btnMasuk).setOnClickListener(v -> masuk());
        findViewById(R.id.btnDaftar).setOnClickListener(v ->
                startActivity(new Intent(this, DaftarActivity.class)));
        Ui.tekan(findViewById(R.id.btnMasuk), findViewById(R.id.btnDaftar));
        Ui.masuk(findViewById(R.id.logo), findViewById(R.id.tvJudulApp),
                findViewById(R.id.tvTagline), findViewById(R.id.kartuForm));
    }

    private void masuk() {
        String email = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString();
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Isi email dan kata sandi", Toast.LENGTH_SHORT).show();
            return;
        }
        Util.IO.execute(() -> {
            Pengguna p = AppDatabase.get(this).penggunaDao().byEmail(email);
            boolean ok = p != null && Util.cekPassword(password, p.passwordHash);
            runOnUiThread(() -> {
                if (!ok) {
                    Toast.makeText(this, "Email atau kata sandi salah", Toast.LENGTH_SHORT).show();
                    return;
                }
                Util.setPenggunaAktif(this, p.id);
                Intent i = new Intent(this, MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
            });
        });
    }
}
