package com.inri.interfaces;

import java.util.List;

import com.inri.model.Encontro;

public interface SistemaGerenciamentoEncontroI extends SistemaGerenciamentoRegistroI<Encontro> {
    public List<Encontro> procurarPorTema(String tema);
    public List<Encontro> procurarPorLocal(String local);
    public List<Encontro> listarPorGrupo(String idGrupo);
    public void carregarTodos(List<Encontro> encontros);
}
