package com.example.motocare;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/** Kumpulan helper tampilan: animasi tekan, animasi masuk, header, navigasi bawah, odometer. */
public final class Ui {
    private Ui() {
    }

    public static void tekan(View... views) {
        for (View v : views) {
            v.setOnTouchListener((x, e) -> {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        x.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        x.animate().scaleX(1f).scaleY(1f).setDuration(140).start();
                        break;
                    default:
                        break;
                }
                return false;
            });
        }
    }

    public static void masuk(View... views) {
        for (int i = 0; i < views.length; i++) {
            View v = views[i];
            float dp = v.getResources().getDisplayMetrics().density;
            v.setAlpha(0f);
            v.setTranslationY(28 * dp);
            v.animate().alpha(1f).translationY(0f).setStartDelay(i * 70L).setDuration(380)
                    .setInterpolator(new DecelerateInterpolator()).start();
        }
    }

    public static void header(Activity a, String judul) {
        ((TextView) a.findViewById(R.id.tvJudul)).setText(judul);
        View back = a.findViewById(R.id.btnBack);
        back.setOnClickListener(v -> a.finish());
        tekan(back);
    }

    /** aktif: 0 Beranda, 1 Riwayat, 2 Pengingat, 3 Akun. */
    public static void nav(Activity a, int aktif) {
        int[] ids = {R.id.navBeranda, R.id.navRiwayat, R.id.navPengingat, R.id.navAkun};
        Class<?>[] tujuan = {MainActivity.class, RiwayatActivity.class,
                PengingatActivity.class, AkunActivity.class};
        for (int i = 0; i < ids.length; i++) {
            LinearLayout item = a.findViewById(ids[i]);
            ImageView ic = (ImageView) item.getChildAt(0);
            TextView tv = (TextView) item.getChildAt(1);
            boolean on = i == aktif;
            int warna = on ? 0xFFE53935 : 0xFF9AA3B2;
            ic.setColorFilter(warna);
            tv.setTextColor(warna);
            tv.setTypeface(null, on ? Typeface.BOLD : Typeface.NORMAL);
            final int idx = i;
            item.setOnClickListener(v -> {
                if (idx == aktif) return;
                Intent in = new Intent(a, tujuan[idx]);
                in.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                if (idx == 0) in.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                a.startActivity(in);
                if (aktif != 0) a.finish();
            });
        }
    }

    /** Menampilkan kilometer seperti odometer motor: 6 digit dalam kotak gelap. */
    public static void odometer(Context c, LinearLayout box, int km) {
        box.removeAllViews();
        float d = c.getResources().getDisplayMetrics().density;
        String digit = String.format(Locale.US, "%06d", Math.min(Math.max(km, 0), 999999));
        for (int i = 0; i < digit.length(); i++) {
            TextView t = new TextView(c);
            t.setText(String.valueOf(digit.charAt(i)));
            t.setTextSize(18);
            t.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            t.setTextColor(0xFFF2F4F8);
            t.setGravity(Gravity.CENTER);
            t.setBackgroundResource(R.drawable.bg_odo);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams((int) (26 * d), (int) (34 * d));
            lp.setMarginEnd((int) (4 * d));
            box.addView(t, lp);
        }
        TextView satuan = new TextView(c);
        satuan.setText("KM");
        satuan.setTextSize(12);
        satuan.setTypeface(null, Typeface.BOLD);
        satuan.setTextColor(0xFFE53935);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMarginStart((int) (6 * d));
        box.addView(satuan, lp);
    }
}
