package com.inri.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GrupoJovem {
    private String id;
    private String nome;
    private String descricao;
    private LocalDate dataCriacao;

    private Coordenador coordenador;
    private List<Jovem> jovens = new ArrayList<>();
    private List<Encontro> encontros = new ArrayList<>();

    public GrupoJovem() {
    }

    public GrupoJovem(String id, String nome, String descricao, LocalDate dataCriacao) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.dataCriacao = dataCriacao;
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

    public void adicionarJovem(Jovem jovem) {
        if (jovem != null && !jovens.contains(jovem)) {
            jovens.add(jovem);
            jovem.setGrupo(this);
        }
    }

    public void removerJovem(Jovem jovem) {
        if (jovem != null && jovens.remove(jovem)) {
            jovem.setGrupo(null);
        }
    }

    public void adicionarEncontro(Encontro encontro) {
        if (encontro != null && !encontros.contains(encontro)) {
            encontros.add(encontro);
            encontro.setGrupo(this);
        }
    }
}
