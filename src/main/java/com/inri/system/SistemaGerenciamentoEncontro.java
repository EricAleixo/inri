package com.inri.system;

import java.util.ArrayList;
import java.util.List;

import com.inri.interfaces.SistemaGerenciamentoEncontroI;
import com.inri.model.Coordenador;
import com.inri.model.Encontro;
import com.inri.model.GrupoJovem;
import com.inri.model.Presenca;

public class SistemaGerenciamentoEncontro extends SistemaGerenciamentoRegistro<Encontro>
        implements SistemaGerenciamentoEncontroI {

    @Override
    protected String idDe(Encontro e) {
        return e.getId();
    }

    @Override
    protected String nomeDoTipo() {
        return "Encontro";
    }

    @Override
    protected void copiar(Encontro atual, Encontro novo) {
        atual.setTema(novo.getTema());
        atual.setData(novo.getData());
        atual.setHorario(novo.getHorario());
        atual.setLocal(novo.getLocal());
        atual.setDescricao(novo.getDescricao());
        trocarGrupo(atual, novo.getGrupo());
        trocarCoordenador(atual, novo.getCoordenador());
    }

    @Override
    protected void aoCadastrar(Encontro e) {
        if (e.getGrupo() != null && e.getGrupo().getEncontros() != null && !e.getGrupo().getEncontros().contains(e)) {
            e.getGrupo().getEncontros().add(e);
        }
        if (e.getCoordenador() != null && e.getCoordenador().getEncontros() != null
                && !e.getCoordenador().getEncontros().contains(e)) {
            e.getCoordenador().getEncontros().add(e);
        }
    }

    @Override
    protected void aoRemover(Encontro e) {
        trocarGrupo(e, null);
        trocarCoordenador(e, null);
        if (e.getPresencas() != null) {
            for (Presenca p : e.getPresencas()) {
                if (p.getJovem() != null && p.getJovem().getPresencas() != null) {
                    p.getJovem().getPresencas().remove(p);
                }
            }
        }
    }

    @Override
    public List<Encontro> procurarPorTema(String tema) {
        List<Encontro> resultado = new ArrayList<>();
        for (Encontro e : registros) {
            if (contem(e.getTema(), tema)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    @Override
    public List<Encontro> procurarPorLocal(String local) {
        List<Encontro> resultado = new ArrayList<>();
        for (Encontro e : registros) {
            if (contem(e.getLocal(), local)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    @Override
    public List<Encontro> listarPorGrupo(String idGrupo) {
        List<Encontro> resultado = new ArrayList<>();
        for (Encontro e : registros) {
            if (e.getGrupo() != null && e.getGrupo().getId().equals(idGrupo)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    private void trocarGrupo(Encontro e, GrupoJovem novo) {
        GrupoJovem antigo = e.getGrupo();
        if (antigo == novo) {
            return;
        }
        if (antigo != null && antigo.getEncontros() != null) {
            antigo.getEncontros().remove(e);
        }
        e.setGrupo(novo);
        if (novo != null && novo.getEncontros() != null && !novo.getEncontros().contains(e)) {
            novo.getEncontros().add(e);
        }
    }

    private void trocarCoordenador(Encontro e, Coordenador novo) {
        Coordenador antigo = e.getCoordenador();
        if (antigo == novo) {
            return;
        }
        if (antigo != null && antigo.getEncontros() != null) {
            antigo.getEncontros().remove(e);
        }
        e.setCoordenador(novo);
        if (novo != null && novo.getEncontros() != null && !novo.getEncontros().contains(e)) {
            novo.getEncontros().add(e);
        }
    }
}
