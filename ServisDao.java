package com.example.motocare;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ServisDao {
    @Insert
    void insert(RiwayatServis servis);

    @Delete
    void delete(RiwayatServis servis);

    @Query("SELECT * FROM riwayat_servis WHERE motorId = :motorId ORDER BY tanggal DESC")
    List<RiwayatServis> riwayat(int motorId);

    @Query("SELECT COALESCE(SUM(biaya), 0) FROM riwayat_servis WHERE motorId = :motorId")
    long totalBiaya(int motorId);

    @Query("SELECT COUNT(*) FROM riwayat_servis r INNER JOIN motor m ON r.motorId = m.id "
            + "WHERE m.penggunaId = :uid")
    int jumlahPengguna(int uid);

    @Query("SELECT COALESCE(SUM(r.biaya), 0) FROM riwayat_servis r INNER JOIN motor m "
            + "ON r.motorId = m.id WHERE m.penggunaId = :uid")
    long totalPengguna(int uid);
}
