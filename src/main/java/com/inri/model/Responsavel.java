package com.inri.model;

import java.util.ArrayList;
import java.util.List;

public class Responsavel extends Usuario {

    private String parentesco;
    private List<Jovem> jovens = new ArrayList<>();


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
