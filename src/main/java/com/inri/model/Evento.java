package com.inri.model;

import java.util.Objects;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Evento {
    private String id;
    private String nome;
    private String descricao;
    private LocalDate data;
    private String local;
    private String tipo;

    private List<Participacao> participacoes;

    public Evento() {
    }

    public Evento(String id, String nome, String descricao, LocalDate data, String local,
                  String tipo,List<Participacao> participacoes) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.data = data;
        this.local = local;
        this.tipo = tipo;
        this.participacoes = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public List<Participacao> getParticipacoes() {
        return participacoes;
    }

    public void setParticipacoes(List<Participacao> participacoes) {
        this.participacoes = participacoes;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Evento other = (Evento) obj;
        return Objects.equals(id, other.id);
    }
}
