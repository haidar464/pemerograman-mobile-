package com.example.motocare;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * AppDatabase.java
 * FUNGSI: Kelas pusat basis data Room (SQLite ORM) untuk aplikasi MotoCare.
 * Mengelola pembuatan tabel (Entities) dan menyediakan akses ke DAO (Data Access Object)
 * untuk operasi CRUD (Create, Read, Update, Delete) secara lokal di perangkat.
 */
@Database(entities = {Pengguna.class, Motor.class, RiwayatServis.class,
        JadwalServis.class, Notifikasi.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    // Menyediakan DAO untuk tabel Pengguna
    public abstract PenggunaDao penggunaDao();

    // Menyediakan DAO untuk tabel Motor
    public abstract MotorDao motorDao();

    // Menyediakan DAO untuk tabel Riwayat Servis
    public abstract ServisDao servisDao();

    // Menyediakan DAO untuk tabel Jadwal Servis
    public abstract JadwalDao jadwalDao();

    // Menyediakan DAO untuk tabel Notifikasi
    public abstract NotifikasiDao notifikasiDao();

    // Instance Singleton untuk memastikan hanya ada 1 koneksi database aktif
    private static volatile AppDatabase instance;

    /**
     * Mengambil instance tunggal (Singleton) dari AppDatabase.
     * Jika instance belum ada, buat database baru bernama "motocare.db".
     */
    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "motocare.db")
                            .fallbackToDestructiveMigration() // Reset database jika terjadi perubahan versi
                            .build();
                }
            }
        }
        return instance;
    }
}
