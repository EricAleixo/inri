package com.inri.Model;

import java.time.LocalDate;

public class Encontro {
    private String id;
    private String tema;
    private LocalDate data;
    private String horario;
    private String local;
    private String descricao;

    public Encontro() {
    }

    public Encontro(String id, String tema, LocalDate data, String horario, String local, String descricao) {
        this.id = id;
        this.tema = tema;
        this.data = data;
        this.horario = horario;
        this.local = local;
        this.descricao = descricao;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTema() {
        return tema;
    }

    public void setTema(String tema) {
        this.tema = tema;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}
