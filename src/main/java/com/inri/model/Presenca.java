package com.inri.model;

import java.util.Objects;

import java.time.LocalDate;

public class Presenca {
    private String id;
    private LocalDate dataRegistro;
    private String status;

    private Encontro encontro;
    private Jovem jovem;

    public Presenca() {
    }

    public Presenca(String id, LocalDate dataRegistro, String status,Encontro encontro,Jovem jovem) {
        this.id = id;
        this.dataRegistro = dataRegistro;
        this.status = status;
        this.encontro = encontro;
        this.jovem = jovem;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDate getDataRegistro() {
        return dataRegistro;
    }

    public void setDataRegistro(LocalDate dataRegistro) {
        this.dataRegistro = dataRegistro;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Encontro getEncontro() {
        return encontro;
    }

    public void setEncontro(Encontro encontro) {
        this.encontro = encontro;
    }

    public Jovem getJovem() {
        return jovem;
    }

    public void setJovem(Jovem jovem) {
        this.jovem = jovem;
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
        Presenca other = (Presenca) obj;
        return Objects.equals(id, other.id);
    }
}
