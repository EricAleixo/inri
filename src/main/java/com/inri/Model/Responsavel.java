package com.inri.Model;

public class Responsavel {
    private String id;
    private String nome;
    private String telefone;
    private String parentesco;

    public Responsavel() {
    }

    public Responsavel(String id, String nome, String telefone, String parentesco) {
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
        this.parentesco = parentesco;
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

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getParentesco() {
        return parentesco;
    }

    public void setParentesco(String parentesco) {
        this.parentesco = parentesco;
    }
}
