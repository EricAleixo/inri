package com.inri.interfaces;

import java.util.List;

import com.inri.model.GrupoJovem;

public interface SistemaGerenciamentoGrupoI extends SistemaGerenciamentoRegistroI<GrupoJovem> {
    public List<GrupoJovem> procurarPorNome(String nome);
    public void carregarTodos(List<GrupoJovem> grupos);
}
