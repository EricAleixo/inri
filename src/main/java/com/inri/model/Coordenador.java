package com.inri.model;

import java.util.ArrayList;
import java.util.List;

public class Coordenador extends Usuario {

    private List<GrupoJovem> grupos;
    private List<Encontro> encontros;

    public Coordenador(List<GrupoJovem> grupos, List<Encontro> encontros) {
        this.grupos = new ArrayList<>();
        this.encontros = new ArrayList<>();
    }

    public Coordenador(String id, String nome, String email, String telefone, String senha, Perfil perfil, List<GrupoJovem> grupos, List<Encontro> encontros) {
        super(id, nome, email, telefone, senha, perfil);
        this.grupos = grupos;
        this.encontros = encontros;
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
