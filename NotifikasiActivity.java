package com.example.motocare;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class NotifikasiActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifikasi);
        Ui.header(this, "Notifikasi");
        TextView tvKosong = findViewById(R.id.tvKosong);
        LinearLayout wadah = findViewById(R.id.wadah);

        Util.IO.execute(() -> {
            AppDatabase db = AppDatabase.get(this);
            int uid = Util.penggunaAktif(this);
            List<Notifikasi> hasil = db.notifikasiDao().daftar(uid);
            db.notifikasiDao().tandaiDibaca(uid);
            runOnUiThread(() -> {
                tvKosong.setVisibility(hasil.isEmpty() ? View.VISIBLE : View.GONE);
                LayoutInflater inf = LayoutInflater.from(this);
                List<View> kartu = new ArrayList<>();
                for (Notifikasi n : hasil) {
                    View v = inf.inflate(R.layout.item_notif, wadah, false);
                    ((TextView) v.findViewById(R.id.tvPesan)).setText(n.pesan);
                    ((TextView) v.findViewById(R.id.tvWaktu)).setText(Util.tanggalJam(n.waktuKirim));
                    v.findViewById(R.id.dot).setVisibility("Terkirim".equals(n.status) ? View.VISIBLE : View.INVISIBLE);
                    wadah.addView(v);
                    kartu.add(v);
                }
                Ui.masuk(kartu.toArray(new View[0]));
            });
        });
    }
}
