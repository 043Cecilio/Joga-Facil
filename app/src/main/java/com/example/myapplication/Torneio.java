package com.example.myapplication;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;
import java.time.LocalDate;

@Entity(tableName = "torneios",
        foreignKeys = @ForeignKey(entity = Modalidade.class,
                parentColumns = "id",
                childColumns = "modalidadeId",
                onDelete = ForeignKey.CASCADE))
public class Torneio {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String nome;
    private String categoria;
    private String faseGrupos;
    private LocalDate dataInicio;
    private int modalidadeId;

    public Torneio(String nome, String categoria, String faseGrupos, LocalDate dataInicio, int modalidadeId) {
        this.nome = nome;
        this.categoria = categoria;
        this.faseGrupos = faseGrupos;
        this.dataInicio = dataInicio;
        this.modalidadeId = modalidadeId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getFaseGrupos() { return faseGrupos; }
    public void setFaseGrupos(String faseGrupos) { this.faseGrupos = faseGrupos; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public int getModalidadeId() { return modalidadeId; }
    public void setModalidadeId(int modalidadeId) { this.modalidadeId = modalidadeId; }
}