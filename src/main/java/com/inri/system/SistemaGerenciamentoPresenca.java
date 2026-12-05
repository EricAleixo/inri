package com.inri.system;

import java.util.ArrayList;
import java.util.List;

import com.inri.exceptions.RegistroJaExistenteException;
import com.inri.exceptions.RegistroNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoEncontroI;
import com.inri.interfaces.SistemaGerenciamentoPresencaI;
import com.inri.model.Encontro;
import com.inri.model.Presenca;

public class SistemaGerenciamentoPresenca implements SistemaGerenciamentoPresencaI {

    private final SistemaGerenciamentoEncontroI encontros;
    private Runnable aoAlterar = () -> { };

    public SistemaGerenciamentoPresenca(SistemaGerenciamentoEncontroI encontros) {
        this.encontros = encontros;
    }

    public void setAoAlterar(Runnable aoAlterar) {
        this.aoAlterar = aoAlterar;
    }

    @Override
    public Presenca cadastrar(Presenca presenca) throws RegistroJaExistenteException {
        if (presenca.getEncontro() == null || presenca.getJovem() == null) {
            throw new IllegalArgumentException("A presença precisa de um encontro e de um jovem.");
        }
        for (Presenca p : listarTodos()) {
            if (p.getId().equals(presenca.getId())) {
                throw new RegistroJaExistenteException("Já existe presença com o id: " + presenca.getId());
            }
            if (p.getEncontro() == presenca.getEncontro() && p.getJovem() == presenca.getJovem()) {
                throw new RegistroJaExistenteException(
                        presenca.getJovem().getNome() + " já tem presença registrada nesse encontro.");
            }
        }
        presenca.getEncontro().getPresencas().add(presenca);
        presenca.getJovem().getPresencas().add(presenca);
        aoAlterar.run();
        return presenca;
    }

    @Override
    public Presenca atualizar(String id, Presenca dados) throws RegistroNaoEncontradoException {
        Presenca atual = procurar(id);
        atual.setDataRegistro(dados.getDataRegistro());
        atual.setStatus(dados.getStatus());
        aoAlterar.run();
        return atual;
    }

    @Override
    public Presenca remover(String id) throws RegistroNaoEncontradoException {
        Presenca atual = procurar(id);
        atual.getEncontro().getPresencas().remove(atual);
        atual.getJovem().getPresencas().remove(atual);
        aoAlterar.run();
        return atual;
    }

    @Override
    public Presenca procurar(String id) throws RegistroNaoEncontradoException {
        for (Presenca p : listarTodos()) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        throw new RegistroNaoEncontradoException("Presença de id: " + id + " não encontrada!");
    }

    @Override
    public List<Presenca> listarTodos() {
        List<Presenca> todas = new ArrayList<>();
        for (Encontro e : encontros.listarTodos()) {
            todas.addAll(e.getPresencas());
        }
        return todas;
    }

    @Override
    public List<Presenca> listarPorStatus(String status) {
        List<Presenca> resultado = new ArrayList<>();
        for (Presenca p : listarTodos()) {
            if (p.getStatus() != null && p.getStatus().equalsIgnoreCase(status)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    @Override
    public List<Presenca> listarPorEncontro(String idEncontro) {
        List<Presenca> resultado = new ArrayList<>();
        for (Presenca p : listarTodos()) {
            if (p.getEncontro().getId().equals(idEncontro)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    @Override
    public List<Presenca> listarPorJovem(String idJovem) {
        List<Presenca> resultado = new ArrayList<>();
        for (Presenca p : listarTodos()) {
            if (p.getJovem().getId().equals(idJovem)) {
                resultado.add(p);
            }
        }
        return resultado;
    }
}
