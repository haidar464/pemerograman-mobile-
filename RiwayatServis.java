package com.example.motocare;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "riwayat_servis",
        foreignKeys = @ForeignKey(entity = Motor.class, parentColumns = "id",
                childColumns = "motorId", onDelete = ForeignKey.CASCADE),
        indices = @Index("motorId"))
public class RiwayatServis {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int motorId;
    public long tanggal;
    public int kmServis;
    public String jenisServis;
    public long biaya;
    public String catatan;
}
