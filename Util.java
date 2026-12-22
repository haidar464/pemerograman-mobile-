package com.example.motocare;

import android.content.Context;
import android.widget.EditText;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class Util {
    private Util() {
    }

    public static final ExecutorService IO = Executors.newSingleThreadExecutor();

    public static final String[] JENIS = {"Ganti oli mesin", "Ganti kampas rem",
            "Servis rantai / CVT", "Ganti busi", "Ganti ban"};
    public static final int[] INTERVAL_KM = {2000, 8000, 10000, 12000, 25000};
    public static final int[] INTERVAL_BULAN = {2, 8, 12, 12, 24};

    private static final String PREF = "motocare";
    private static final String KEY_MOTOR = "motor_aktif";
    private static final String KEY_PENGGUNA = "pengguna_aktif";
    private static final Locale ID = new Locale("id", "ID");

    public static int motorAktif(Context c) {
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt(KEY_MOTOR, -1);
    }

    public static void setMotorAktif(Context c, int id) {
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putInt(KEY_MOTOR, id).apply();
    }

    public static int penggunaAktif(Context c) {
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt(KEY_PENGGUNA, -1);
    }

    public static void setPenggunaAktif(Context c, int id) {
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
                .putInt(KEY_PENGGUNA, id).putInt(KEY_MOTOR, -1).apply();
    }

    public static void keluar(Context c) {
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
                .putInt(KEY_PENGGUNA, -1).putInt(KEY_MOTOR, -1).apply();
    }

    private static String sha256(String teks) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(teks.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : h) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Hasil berformat "salt$hash" supaya kata sandi tidak disimpan sebagai teks asli. */
    public static String buatHash(String password) {
        byte[] s = new byte[8];
        new SecureRandom().nextBytes(s);
        StringBuilder salt = new StringBuilder();
        for (byte b : s) salt.append(String.format("%02x", b));
        return salt + "$" + sha256(salt + password);
    }

    public static boolean cekPassword(String password, String tersimpan) {
        String[] bagian = tersimpan.split("\\$");
        return bagian.length == 2 && sha256(bagian[0] + password).equals(bagian[1]);
    }

    public static String tanggalJam(long ms) {
        return new SimpleDateFormat("dd MMM yyyy HH:mm", ID).format(new Date(ms));
    }

    public static String tanggal(long ms) {
        return new SimpleDateFormat("dd MMM yyyy", ID).format(new Date(ms));
    }

    public static String rupiah(long v) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(ID);
        nf.setMaximumFractionDigits(0);
        return nf.format(v);
    }

    public static String angka(long v) {
        return NumberFormat.getInstance(ID).format(v);
    }

    public static long tambahBulan(long ms, int bulan) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(ms);
        c.add(Calendar.MONTH, bulan);
        return c.getTimeInMillis();
    }

    public static long sisaHari(long tglMs) {
        double selisih = tglMs - System.currentTimeMillis();
        return (long) Math.ceil(selisih / 86400000.0);
    }

    public static boolean jatuhTempo(JadwalServis j, int kmSaatIni) {
        return j.aktif && (kmSaatIni >= j.kmBerikutnya - 200 || sisaHari(j.tglBerikutnya) <= 7);
    }

    public static List<JadwalServis> jadwalDefault(int motorId, int kmSaatIni) {
        List<JadwalServis> hasil = new ArrayList<>();
        for (int i = 0; i < JENIS.length; i++) {
            JadwalServis j = new JadwalServis();
            j.motorId = motorId;
            j.jenisServis = JENIS[i];
            j.intervalKm = INTERVAL_KM[i];
            j.intervalBulan = INTERVAL_BULAN[i];
            j.kmBerikutnya = kmSaatIni + INTERVAL_KM[i];
            j.tglBerikutnya = tambahBulan(System.currentTimeMillis(), INTERVAL_BULAN[i]);
            j.aktif = true;
            hasil.add(j);
        }
        return hasil;
    }

    public static int toInt(EditText e) {
        try {
            return Integer.parseInt(e.getText().toString().trim());
        } catch (Exception ex) {
            return -1;
        }
    }

    public static long toLong(EditText e) {
        try {
            return Long.parseLong(e.getText().toString().trim());
        } catch (Exception ex) {
            return -1;
        }
    }

    public static int dp(Context c, int v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static final int[] WARNA_JENIS = {0xFFE53935, 0xFFFFB300, 0xFF2ECC71, 0xFF42A5F5, 0xFFAB47BC};
    private static final int[] IKON_JENIS = {R.drawable.ic_drop, R.drawable.ic_disc,
            R.drawable.ic_belt, R.drawable.ic_bolt, R.drawable.ic_tire};

    private static int indeksJenis(String jenis) {
        for (int i = 0; i < JENIS.length; i++) if (JENIS[i].equals(jenis)) return i;
        return -1;
    }

    public static int ikon(String jenis) {
        int i = indeksJenis(jenis);
        return i < 0 ? R.drawable.ic_motor : IKON_JENIS[i];
    }

    public static int warnaJenis(String jenis) {
        int i = indeksJenis(jenis);
        return i < 0 ? 0xFF9AA3B2 : WARNA_JENIS[i];
    }

    /** Persentase sisa umur komponen (0-100), diambil dari yang paling sedikit antara km dan waktu. */
    public static int persenSisa(JadwalServis j, int kmSaatIni) {
        int pKm = j.intervalKm > 0 ? (int) ((j.kmBerikutnya - kmSaatIni) * 100L / j.intervalKm) : 100;
        long totalHari = Math.max(1, j.intervalBulan * 30L);
        int pHari = (int) (sisaHari(j.tglBerikutnya) * 100L / totalHari);
        return Math.max(0, Math.min(100, Math.min(pKm, pHari)));
    }

    public static int warnaStatus(int persen) {
        if (persen >= 50) return 0xFF2ECC71;
        if (persen >= 20) return 0xFFFFB300;
        return 0xFFE53935;
    }

    /** Skor kondisi motor: persen sisa paling kecil dari semua komponen yang aktif. */
    public static int kondisi(List<JadwalServis> daftar, int kmSaatIni) {
        int hasil = 100;
        for (JadwalServis j : daftar) {
            if (j.aktif) hasil = Math.min(hasil, persenSisa(j, kmSaatIni));
        }
        return hasil;
    }

    public static String singkat(long v) {
        if (v >= 1000000) return String.format(Locale.US, "%.1fjt", v / 1000000.0);
        if (v >= 1000) return (v / 1000) + "rb";
        return String.valueOf(v);
    }
}
