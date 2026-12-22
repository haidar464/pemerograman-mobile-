package com.example.motocare;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * MotorDao.java
 * FUNGSI: Data Access Object (DAO) untuk tabel 'motor' di Room Database.
 * Berisi metode SQL untuk melakukan operasi CRUD (Create, Read, Update, Delete)
 * terhadap data kendaraan milik pengguna.
 */
@Dao
public interface MotorDao {

    // Menambahkan data motor baru ke database
    @Insert
    long insert(Motor motor);

    // Memperbarui data motor yang sudah ada
    @Update
    void update(Motor motor);

    // Menghapus data motor dari database
    @Delete
    void delete(Motor motor);

    // Mengambil daftar seluruh motor berdasarkan ID pengguna yang sedang login
    @Query("SELECT * FROM motor WHERE penggunaId = :penggunaId ORDER BY id")
    List<Motor> semua(int penggunaId);

    // Mencari detail motor spesifik berdasarkan ID motor
    @Query("SELECT * FROM motor WHERE id = :id")
    Motor byId(int id);
}
