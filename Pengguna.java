package com.example.motocare;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "pengguna", indices = @Index(value = "email", unique = true))
public class Pengguna {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String nama;
    public String email;
    public String passwordHash;
}
