package com.example.motocare;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "jadwal_servis",
        foreignKeys = @ForeignKey(entity = Motor.class, parentColumns = "id",
                childColumns = "motorId", onDelete = ForeignKey.CASCADE),
        indices = @Index("motorId"))
public class JadwalServis {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int motorId;
    public String jenisServis;
    public int intervalKm;
    public int intervalBulan;
    public int kmBerikutnya;
    public long tglBerikutnya;
    public boolean aktif;
}
