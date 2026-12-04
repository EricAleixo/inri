package com.inri.model;

import java.util.ArrayList;
import java.util.List;

public class Coordenador extends Usuario {

    private List<GrupoJovem> grupos = new ArrayList<>();
    private List<Encontro> encontros = new ArrayList<>();

    public Coordenador() {
    }

    public Coordenador(String id, String nome, String telefone, String email) {
        super(id, nome, email, telefone, null, null);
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

    public void adicionarGrupo(GrupoJovem grupo) {
        if (grupo != null && !grupos.contains(grupo)) {
            grupos.add(grupo);
            grupo.setCoordenador(this);
        }
    }

    public void adicionarEncontro(Encontro encontro) {
        if (encontro != null && !encontros.contains(encontro)) {
            encontros.add(encontro);
            encontro.setCoordenador(this);
        }
    }
}