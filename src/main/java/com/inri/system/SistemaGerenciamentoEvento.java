package com.inri.system;

import java.util.ArrayList;
import java.util.List;

import com.inri.interfaces.SistemaGerenciamentoEventoI;
import com.inri.model.Evento;
import com.inri.model.Participacao;

public class SistemaGerenciamentoEvento extends SistemaGerenciamentoRegistro<Evento>
        implements SistemaGerenciamentoEventoI {

    @Override
    protected String idDe(Evento e) {
        return e.getId();
    }

    @Override
    protected String nomeDoTipo() {
        return "Evento";
    }

    @Override
    protected void copiar(Evento atual, Evento novo) {
        atual.setNome(novo.getNome());
        atual.setDescricao(novo.getDescricao());
        atual.setData(novo.getData());
        atual.setLocal(novo.getLocal());
        atual.setTipo(novo.getTipo());
    }

    @Override
    protected void aoRemover(Evento e) {
        if (e.getParticipacoes() != null) {
            for (Participacao p : e.getParticipacoes()) {
                if (p.getJovem() != null && p.getJovem().getParticipacoes() != null) {
                    p.getJovem().getParticipacoes().remove(p);
                }
            }
        }
    }

    @Override
    public List<Evento> procurarPorNome(String nome) {
        List<Evento> resultado = new ArrayList<>();
        for (Evento e : registros) {
            if (contem(e.getNome(), nome)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    @Override
    public List<Evento> procurarPorLocal(String local) {
        List<Evento> resultado = new ArrayList<>();
        for (Evento e : registros) {
            if (contem(e.getLocal(), local)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    @Override
    public List<Evento> listarPorTipo(String tipo) {
        List<Evento> resultado = new ArrayList<>();
        for (Evento e : registros) {
            if (e.getTipo() != null && e.getTipo().equalsIgnoreCase(tipo)) {
                resultado.add(e);
            }
        }
        return resultado;
    }
}
