package com.inri.system;

import java.util.ArrayList;
import java.util.List;

import com.inri.exceptions.RegistroJaExistenteException;
import com.inri.exceptions.RegistroNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoEventoI;
import com.inri.interfaces.SistemaGerenciamentoParticipacaoI;
import com.inri.model.Evento;
import com.inri.model.Participacao;

public class SistemaGerenciamentoParticipacao implements SistemaGerenciamentoParticipacaoI {

    private final SistemaGerenciamentoEventoI eventos;
    private Runnable aoAlterar = () -> { };

    public SistemaGerenciamentoParticipacao(SistemaGerenciamentoEventoI eventos) {
        this.eventos = eventos;
    }

    public void setAoAlterar(Runnable aoAlterar) {
        this.aoAlterar = aoAlterar;
    }

    @Override
    public Participacao cadastrar(Participacao participacao) throws RegistroJaExistenteException {
        if (participacao.getEvento() == null || participacao.getJovem() == null) {
            throw new IllegalArgumentException("A participação precisa de um evento e de um jovem.");
        }
        for (Participacao p : listarTodos()) {
            if (p.getId().equals(participacao.getId())) {
                throw new RegistroJaExistenteException("Já existe participação com o id: " + participacao.getId());
            }
            if (p.getEvento() == participacao.getEvento() && p.getJovem() == participacao.getJovem()) {
                throw new RegistroJaExistenteException(
                        participacao.getJovem().getNome() + " já está inscrito nesse evento.");
            }
        }
        participacao.getEvento().getParticipacoes().add(participacao);
        participacao.getJovem().getParticipacoes().add(participacao);
        aoAlterar.run();
        return participacao;
    }

    @Override
    public Participacao atualizar(String id, Participacao dados) throws RegistroNaoEncontradoException {
        Participacao atual = procurar(id);
        atual.setDataInscricao(dados.getDataInscricao());
        atual.setStatus(dados.getStatus());
        aoAlterar.run();
        return atual;
    }

    @Override
    public Participacao remover(String id) throws RegistroNaoEncontradoException {
        Participacao atual = procurar(id);
        atual.getEvento().getParticipacoes().remove(atual);
        atual.getJovem().getParticipacoes().remove(atual);
        aoAlterar.run();
        return atual;
    }

    @Override
    public Participacao procurar(String id) throws RegistroNaoEncontradoException {
        for (Participacao p : listarTodos()) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        throw new RegistroNaoEncontradoException("Participação de id: " + id + " não encontrada!");
    }

    @Override
    public List<Participacao> listarTodos() {
        List<Participacao> todas = new ArrayList<>();
        for (Evento e : eventos.listarTodos()) {
            todas.addAll(e.getParticipacoes());
        }
        return todas;
    }

    @Override
    public List<Participacao> listarPorStatus(String status) {
        List<Participacao> resultado = new ArrayList<>();
        for (Participacao p : listarTodos()) {
            if (p.getStatus() != null && p.getStatus().equalsIgnoreCase(status)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    @Override
    public List<Participacao> listarPorEvento(String idEvento) {
        List<Participacao> resultado = new ArrayList<>();
        for (Participacao p : listarTodos()) {
            if (p.getEvento().getId().equals(idEvento)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    @Override
    public List<Participacao> listarPorJovem(String idJovem) {
        List<Participacao> resultado = new ArrayList<>();
        for (Participacao p : listarTodos()) {
            if (p.getJovem().getId().equals(idJovem)) {
                resultado.add(p);
            }
        }
        return resultado;
    }
}
