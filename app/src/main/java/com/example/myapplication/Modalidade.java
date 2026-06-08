package com.example.myapplication;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "modalidades")
public class Modalidade {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String nome;

    public Modalidade(String nome) {
        this.nome = nome;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    @Override
    public String toString() {
        return this.nome;
    }
}