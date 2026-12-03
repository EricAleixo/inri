package com.inri.model;

import java.time.LocalDate;

public class Jovem extends Usuario {

    private LocalDate dataNascimento;
    private String endereco;
    private String situacao;

    public Jovem() {
    }

    public Jovem(String id, String nome, LocalDate dataNascimento, String telefone, String email, String endereco, String situacao) {
        super(id, nome, email, telefone, null, null);
        this.dataNascimento = dataNascimento;
        this.endereco = endereco;
        this.situacao = situacao;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getSituacao() {
        return situacao;
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }
}
