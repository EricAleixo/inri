package com.inri.model;

import java.util.Objects;

import java.time.LocalDate;

public class Perfil {
    private String biografia;
    private String fotoDePerfil;
    private String localizacao;
    private LocalDate dataDeNascimento;

    public Perfil(String biografia, String fotoDePerfil, String localizacao, LocalDate dataDeNascimento) {
        this.biografia = biografia;
        this.fotoDePerfil = fotoDePerfil;
        this.localizacao = localizacao;
        this.dataDeNascimento = dataDeNascimento;
    }

    public String getBiografia() {
        return biografia;
    }

    public void setBiografia(String biografia) {
        this.biografia = biografia;
    }

    public LocalDate getDataDeNascimento() {
        return dataDeNascimento;
    }

    public void setDataDeNascimento(LocalDate dataDeNascimento) {
        this.dataDeNascimento = dataDeNascimento;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao;
    }

    public String getFotoDePerfil() {
        return fotoDePerfil;
    }

    public void setFotoDePerfil(String fotoDePerfil) {
        this.fotoDePerfil = fotoDePerfil;
    }

    @Override
    public int hashCode() {
        return Objects.hash(biografia, fotoDePerfil, localizacao, dataDeNascimento);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Perfil other = (Perfil) obj;
        return Objects.equals(biografia, other.biografia) && Objects.equals(fotoDePerfil, other.fotoDePerfil)
                && Objects.equals(localizacao, other.localizacao)
                && Objects.equals(dataDeNascimento, other.dataDeNascimento);
    }
}
