package com.inri.model;

import java.util.ArrayList;
import java.util.List;

public class Responsavel extends Usuario {

    private String parentesco;
    private List<Jovem> jovens;


    public Responsavel() {
    }

    public Responsavel(String id, String nome, String telefone, String parentesco,List<Jovem> jovens) {
        super(id, nome, null, telefone, null, null);
        this.parentesco = parentesco;
        this.jovens = new ArrayList<>();
    }

    public String getParentesco() {
        return parentesco;
    }

    public void setParentesco(String parentesco) {
        this.parentesco = parentesco;
    }

}
