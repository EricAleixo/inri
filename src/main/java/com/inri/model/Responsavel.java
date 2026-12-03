package com.inri.model;

public class Responsavel extends Usuario {

    private String parentesco;

    public Responsavel() {
    }

    public Responsavel(String id, String nome, String telefone, String parentesco) {
        super(id, nome, null, telefone, null, null);
        this.parentesco = parentesco;
    }

    public String getParentesco() {
        return parentesco;
    }

    public void setParentesco(String parentesco) {
        this.parentesco = parentesco;
    }
}
