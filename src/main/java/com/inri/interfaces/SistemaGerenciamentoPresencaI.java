package com.inri.interfaces;

import java.util.List;

import com.inri.model.Presenca;

public interface SistemaGerenciamentoPresencaI extends SistemaGerenciamentoRegistroI<Presenca> {
    public List<Presenca> listarPorStatus(String status);
    public List<Presenca> listarPorEncontro(String idEncontro);
    public List<Presenca> listarPorJovem(String idJovem);
}
