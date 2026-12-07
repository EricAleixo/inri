package com.inri.model;

import java.util.Objects;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GrupoJovem {
    private String id;
    private String nome;
    private String descricao;
    private LocalDate dataCriacao;

    private Coordenador coordenador;
    private List<Jovem> jovens;
    private List<Encontro> encontros;

    public GrupoJovem() {
    }

    public GrupoJovem(String id, String nome, String descricao, LocalDate dataCriacao,
                      Coordenador coordenador,List<Jovem> jovens,List<Encontro> encontros) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.dataCriacao = dataCriacao;
        this.coordenador = coordenador;
        this.jovens = new ArrayList<>();
        this.encontros = new ArrayList<>();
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

    public LocalDate getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDate dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public Coordenador getCoordenador() {
        return coordenador;
    }

    public void setCoordenador(Coordenador coordenador) {
        this.coordenador = coordenador;
    }

    public List<Jovem> getJovens() {
        return jovens;
    }

    public void setJovens(List<Jovem> jovens) {
        this.jovens = jovens;
    }

    public List<Encontro> getEncontros() {
        return encontros;
    }

    public void setEncontros(List<Encontro> encontros) {
        this.encontros = encontros;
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
        GrupoJovem other = (GrupoJovem) obj;
        return Objects.equals(id, other.id);
    }
}
