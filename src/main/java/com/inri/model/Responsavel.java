package com.inri.model;

import java.util.ArrayList;
import java.util.List;

public class Responsavel extends Usuario {

    private String parentesco;
    private List<Jovem> jovens;

    public Responsavel(String parentesco, List<Jovem> jovens) {
        this.parentesco = parentesco;
        this.jovens = jovens;
    }

    public Responsavel(String id, String nome, String email, String telefone, String senha, Perfil perfil, String parentesco, List<Jovem> jovens) {
        super(id, nome, email, telefone, senha, perfil);
        this.parentesco = parentesco;
        this.jovens = jovens;
    }

    public String getParentesco() {
        return parentesco;
    }

    public void setParentesco(String parentesco) {
        this.parentesco = parentesco;
    }

    public List<Jovem> getJovens() {
        return jovens;
    }

    public void setJovens(List<Jovem> jovens) {
        this.jovens = jovens;
    }
}
