package com.inri.interfaces;

import java.util.List;

import com.inri.model.Participacao;

public interface SistemaGerenciamentoParticipacaoI extends SistemaGerenciamentoRegistroI<Participacao> {
    public List<Participacao> listarPorStatus(String status);
    public List<Participacao> listarPorEvento(String idEvento);
    public List<Participacao> listarPorJovem(String idJovem);
}
