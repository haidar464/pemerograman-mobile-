package com.example.motocare;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "notifikasi",
        foreignKeys = @ForeignKey(entity = JadwalServis.class, parentColumns = "id",
                childColumns = "jadwalId", onDelete = ForeignKey.CASCADE),
        indices = @Index("jadwalId"))
public class Notifikasi {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int jadwalId;
    public String pesan;
    public long waktuKirim;
    public String status; // "Terkirim" atau "Dibaca"
}
