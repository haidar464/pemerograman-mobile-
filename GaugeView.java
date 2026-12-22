package com.example.motocare;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/**
 * GaugeView.java
 * FUNGSI: Custom View untuk merender grafik Speedometer / Meteran Lingkaran (Gauge).
 * Digunakan pada Dashboard (MainActivity) untuk menampilkan kondisi atau kesehatan motor
 * secara visual dalam bentuk busur 270 derajat dengan animasi halus.
 */
public class GaugeView extends View {

    // Objek Paint untuk menggambar elemen visual (jalur, busur, tanda centang, teks, titik)
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tick = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sub = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private float nilai = 0f;
    private final float d; // Kepadatan layar (density) untuk skala pixel yang konsisten

    public GaugeView(Context c) {
        this(c, null);
    }

    public GaugeView(Context c, AttributeSet a) {
        super(c, a);
        d = getResources().getDisplayMetrics().density;

        // Konfigurasi gaya garis latar belakang gauge
        track.setStyle(Paint.Style.STROKE);
        track.setStrokeWidth(16 * d);
        track.setStrokeCap(Paint.Cap.ROUND);
        track.setColor(0xFF2A2F3A);

        // Konfigurasi gaya busur progress gauge
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeWidth(16 * d);
        arc.setStrokeCap(Paint.Cap.ROUND);

        // Konfigurasi tanda garis kecil (ticks) pada meteran
        tick.setStrokeWidth(2 * d);

        // Konfigurasi teks persentase utama di tengah
        txt.setColor(0xFFF2F4F8);
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTextSize(36 * d);
        txt.setFakeBoldText(true);

        // Konfigurasi teks label sub ("KONDISI MOTOR")
        sub.setColor(0xFF9AA3B2);
        sub.setTextAlign(Paint.Align.CENTER);
        sub.setTextSize(10 * d);
        sub.setLetterSpacing(0.15f);

        dot.setColor(0xFFFFFFFF);
    }

    /**
     * Mengatur nilai target gauge dengan animasi perubahan angka yang halus (Smooth Animation).
     */
    public void setNilai(float target) {
        ValueAnimator an = ValueAnimator.ofFloat(nilai, target);
        an.setDuration(900); // Durasi animasi dalam milidetik
        an.setInterpolator(new DecelerateInterpolator());
        an.addUpdateListener(a -> {
            nilai = (float) a.getAnimatedValue();
            invalidate(); // Meminta view untuk digambar ulang (redraw)
        });
        an.start();
    }

    /**
     * Proses menggambar (rendering) komponen visual menggunakan Canvas.
     */
    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float r = Math.min(w, h) / 2f - 20 * d;
        float cx = w / 2f, cy = h / 2f;
        oval.set(cx - r, cy - r, cx + r, cy + r);

        // Menggambar busur track latar belakang (270 derajat, mulai dari sudut 135 derajat)
        c.drawArc(oval, 135, 270, false, track);

        // Menggambar garis-garis skala (ticks) di sekeliling busur
        for (int i = 0; i <= 30; i++) {
            double a = Math.toRadians(135 + 270 * i / 30.0);
            float r0 = r - 18 * d, r1 = r - (i % 5 == 0 ? 26 : 22) * d;
            tick.setColor(i % 5 == 0 ? 0xFF9AA3B2 : 0xFF2A2F3A);
            c.drawLine((float) (cx + r0 * Math.cos(a)), (float) (cy + r0 * Math.sin(a)),
                    (float) (cx + r1 * Math.cos(a)), (float) (cy + r1 * Math.sin(a)), tick);
        }

        // Menghitung besar sudut busur progress berdasarkan nilai persentase (0 - 100)
        float sweep = 270f * nilai / 100f;
        arc.setColor(Util.warnaStatus(Math.round(nilai))); // Warna berubah sesuai status kesehatan motor
        if (sweep > 0.5f) c.drawArc(oval, 135, sweep, false, arc);

        // Menggambar titik putih di ujung busur progress
        double ea = Math.toRadians(135 + sweep);
        c.drawCircle((float) (cx + r * Math.cos(ea)), (float) (cy + r * Math.sin(ea)), 5 * d, dot);

        // Menampilkan teks angka persentase dan label di tengah gauge
        c.drawText(Math.round(nilai) + "%", cx, cy + 12 * d, txt);
        c.drawText("KONDISI MOTOR", cx, cy + 36 * d, sub);
    }
}
