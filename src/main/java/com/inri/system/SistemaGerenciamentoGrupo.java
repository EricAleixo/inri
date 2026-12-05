package com.inri.system;

import java.util.ArrayList;
import java.util.List;

import com.inri.interfaces.SistemaGerenciamentoGrupoI;
import com.inri.model.Coordenador;
import com.inri.model.Encontro;
import com.inri.model.GrupoJovem;
import com.inri.model.Jovem;

public class SistemaGerenciamentoGrupo extends SistemaGerenciamentoRegistro<GrupoJovem>
        implements SistemaGerenciamentoGrupoI {

    @Override
    protected String idDe(GrupoJovem g) {
        return g.getId();
    }

    @Override
    protected String nomeDoTipo() {
        return "Grupo";
    }

    @Override
    protected void copiar(GrupoJovem atual, GrupoJovem novo) {
        atual.setNome(novo.getNome());
        atual.setDescricao(novo.getDescricao());
        atual.setDataCriacao(novo.getDataCriacao());
        trocarCoordenador(atual, novo.getCoordenador());
        sincronizarJovens(atual, novo.getJovens());
    }

    @Override
    protected void aoCadastrar(GrupoJovem g) {
        Coordenador c = g.getCoordenador();
        if (c != null && c.getGrupos() != null && !c.getGrupos().contains(g)) {
            c.getGrupos().add(g);
        }
        sincronizarJovens(g, g.getJovens());
    }

    @Override
    protected void aoRemover(GrupoJovem g) {
        trocarCoordenador(g, null);
        sincronizarJovens(g, null);
        if (g.getEncontros() != null) {
            for (Encontro e : g.getEncontros()) {
                e.setGrupo(null);
            }
        }
    }

    @Override
    public List<GrupoJovem> procurarPorNome(String nome) {
        List<GrupoJovem> resultado = new ArrayList<>();
        for (GrupoJovem g : registros) {
            if (contem(g.getNome(), nome)) {
                resultado.add(g);
            }
        }
        return resultado;
    }

    private void trocarCoordenador(GrupoJovem g, Coordenador novo) {
        Coordenador antigo = g.getCoordenador();
        if (antigo == novo) {
            return;
        }
        if (antigo != null && antigo.getGrupos() != null) {
            antigo.getGrupos().remove(g);
        }
        g.setCoordenador(novo);
        if (novo != null && novo.getGrupos() != null && !novo.getGrupos().contains(g)) {
            novo.getGrupos().add(g);
        }
    }

    private void sincronizarJovens(GrupoJovem g, List<Jovem> novos) {
        List<Jovem> alvo = new ArrayList<>(novos == null ? List.of() : novos);
        if (g.getJovens() != null) {
            for (Jovem j : new ArrayList<>(g.getJovens())) {
                if (!alvo.contains(j)) {
                    j.setGrupo(null);
                }
            }
        }
        for (Jovem j : alvo) {
            GrupoJovem antigo = j.getGrupo();
            if (antigo != null && antigo != g && antigo.getJovens() != null) {
                antigo.getJovens().remove(j);
            }
            j.setGrupo(g);
        }
        g.setJovens(alvo);
    }
}
