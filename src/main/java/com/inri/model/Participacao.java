package com.inri.model;

import java.util.Objects;

import java.time.LocalDate;

public class Participacao {
    private String id;
    private LocalDate dataInscricao;
    private String status;

    private Jovem jovem;
    private Evento evento;

    public Participacao() {
    }

    public Participacao(String id, LocalDate dataInscricao, String status,Jovem jovem,Evento evento) {
        this.id = id;
        this.dataInscricao = dataInscricao;
        this.status = status;
        this.jovem = jovem;
        this.evento = evento;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDate getDataInscricao() {
        return dataInscricao;
    }

    public void setDataInscricao(LocalDate dataInscricao) {
        this.dataInscricao = dataInscricao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Jovem getJovem() {
        return jovem;
    }

    public void setJovem(Jovem jovem) {
        this.jovem = jovem;
    }

    public Evento getEvento() {
        return evento;
    }

    public void setEvento(Evento evento) {
        this.evento = evento;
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
        Participacao other = (Participacao) obj;
        return Objects.equals(id, other.id);
    }
}
