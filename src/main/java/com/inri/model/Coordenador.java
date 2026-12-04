package com.inri.model;

import java.util.ArrayList;
import java.util.List;

public class Coordenador extends Usuario {

    private List<GrupoJovem> grupos;
    private List<Encontro> encontros;

    public Coordenador() {
    }

    public Coordenador(String id, String nome, String telefone, String email,
                       List<GrupoJovem> grupos,List<Encontro> encontros) {
        super(id, nome, email, telefone, null, null);
        this.grupos = new ArrayList<>();
        this.encontros = new ArrayList<>();
    }

    public List<GrupoJovem> getGrupos() {
        return grupos;
    }

    public void setGrupos(List<GrupoJovem> grupos) {
        this.grupos = grupos;
    }

    public List<Encontro> getEncontros() {
        return encontros;
    }

    public void setEncontros(List<Encontro> encontros) {
        this.encontros = encontros;
    }
}