package com.example.motocare;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "motor",
        foreignKeys = @ForeignKey(entity = Pengguna.class, parentColumns = "id",
                childColumns = "penggunaId", onDelete = ForeignKey.CASCADE),
        indices = @Index("penggunaId"))
public class Motor {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int penggunaId;
    public String merek;
    public String tipe;
    public String platNomor;
    public int tahun;
    public int kmSaatIni;

    public String nama() {
        return merek + " " + tipe + " (" + platNomor + ")";
    }
}
