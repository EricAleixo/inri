package com.inri.model;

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
}
