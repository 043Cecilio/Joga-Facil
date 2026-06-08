package com.example.myapplication;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ModalidadeDao {
    @Insert void insert(Modalidade modalidade);
    @Update void update(Modalidade modalidade);
    @Delete void delete(Modalidade modalidade);
    @Query("SELECT * FROM modalidades ORDER BY nome ASC") List<Modalidade> getAll();
    @Query("SELECT nome FROM modalidades WHERE id = :id") String getNomePorId(int id);
}