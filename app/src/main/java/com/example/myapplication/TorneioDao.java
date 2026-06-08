package com.example.myapplication;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface TorneioDao {
    @Insert void insert(Torneio torneio);
    @Update void update(Torneio torneio);
    @Delete void delete(Torneio torneio);
    @Query("SELECT * FROM torneios ORDER BY nome ASC") List<Torneio> getAll();
}