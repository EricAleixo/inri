package com.inri.model;

import java.util.Objects;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Encontro {
    private String id;
    private String tema;
    private LocalDate data;
    private String horario;
    private String local;
    private String descricao;

    private GrupoJovem grupo;
    private Coordenador coordenador;
    private List<Presenca> presencas;

    public Encontro() {
    }

    public Encontro(String id, String tema, LocalDate data, String horario, String local,
                    String descricao,GrupoJovem grupo,Coordenador coordenador,List<Presenca> presencas) {
        this.id = id;
        this.tema = tema;
        this.data = data;
        this.horario = horario;
        this.local = local;
        this.descricao = descricao;
        this.grupo = grupo;
        this.coordenador = coordenador;
        this.presencas = new ArrayList<>();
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

    public GrupoJovem getGrupo() {
        return grupo;
    }

    public void setGrupo(GrupoJovem grupo) {
        this.grupo = grupo;
    }

    public Coordenador getCoordenador() {
        return coordenador;
    }

    public void setCoordenador(Coordenador coordenador) {
        this.coordenador = coordenador;
    }

    public List<Presenca> getPresencas() {
        return presencas;
    }

    public void setPresencas(List<Presenca> presencas) {
        this.presencas = presencas;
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
        Encontro other = (Encontro) obj;
        return Objects.equals(id, other.id);
    }
}
