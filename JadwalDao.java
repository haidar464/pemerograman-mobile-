package com.example.motocare;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface JadwalDao {
    @Insert
    void insertAll(List<JadwalServis> daftar);

    @Update
    void update(JadwalServis jadwal);

    @Query("SELECT * FROM jadwal_servis WHERE motorId = :motorId ORDER BY id")
    List<JadwalServis> byMotor(int motorId);

    @Query("SELECT * FROM jadwal_servis WHERE motorId = :motorId AND jenisServis = :jenis LIMIT 1")
    JadwalServis cari(int motorId, String jenis);

    @Query("SELECT * FROM jadwal_servis WHERE aktif = 1")
    List<JadwalServis> semuaAktif();
}
