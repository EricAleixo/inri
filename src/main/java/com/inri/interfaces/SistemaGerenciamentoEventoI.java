package com.inri.interfaces;

import java.util.List;

import com.inri.model.Evento;

public interface SistemaGerenciamentoEventoI extends SistemaGerenciamentoRegistroI<Evento> {
    public List<Evento> procurarPorNome(String nome);
    public List<Evento> procurarPorLocal(String local);
    public List<Evento> listarPorTipo(String tipo);
    public void carregarTodos(List<Evento> eventos);
}
