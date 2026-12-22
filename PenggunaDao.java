package com.example.motocare;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface PenggunaDao {
    @Insert
    long insert(Pengguna pengguna);

    @Query("SELECT * FROM pengguna WHERE email = :email LIMIT 1")
    Pengguna byEmail(String email);

    @Query("SELECT * FROM pengguna WHERE id = :id")
    Pengguna byId(int id);

    @Query("UPDATE pengguna SET nama = :nama WHERE id = :id")
    void ubahNama(int id, String nama);
}
