package com.inri.Model;

import java.time.LocalDate;

public class Participacao {
    private String id;
    private LocalDate dataInscricao;
    private String status;

    public Participacao() {
    }

    public Participacao(String id, LocalDate dataInscricao, String status) {
        this.id = id;
        this.dataInscricao = dataInscricao;
        this.status = status;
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
}
