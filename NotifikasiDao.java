package com.example.motocare;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface NotifikasiDao {
    @Insert
    void insert(Notifikasi notifikasi);

    @Query("SELECT n.* FROM notifikasi n "
            + "INNER JOIN jadwal_servis j ON n.jadwalId = j.id "
            + "INNER JOIN motor m ON j.motorId = m.id "
            + "WHERE m.penggunaId = :penggunaId ORDER BY n.waktuKirim DESC")
    List<Notifikasi> daftar(int penggunaId);

    @Query("SELECT COUNT(*) FROM notifikasi n "
            + "INNER JOIN jadwal_servis j ON n.jadwalId = j.id "
            + "INNER JOIN motor m ON j.motorId = m.id "
            + "WHERE m.penggunaId = :penggunaId AND n.status = 'Terkirim'")
    int belumDibaca(int penggunaId);

    @Query("UPDATE notifikasi SET status = 'Dibaca' WHERE status = 'Terkirim' AND jadwalId IN ("
            + "SELECT j.id FROM jadwal_servis j INNER JOIN motor m ON j.motorId = m.id "
            + "WHERE m.penggunaId = :penggunaId)")
    void tandaiDibaca(int penggunaId);
}
