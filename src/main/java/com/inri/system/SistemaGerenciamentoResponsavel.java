package com.inri.system;

import com.inri.exceptions.UsuarioJaExistenteException;
import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoResponsavelI;
import com.inri.model.Responsavel;

import java.util.ArrayList;
import java.util.List;
public class SistemaGerenciamentoResponsavel implements SistemaGerenciamentoResponsavelI {

    private List<Responsavel> responsaveis;

    public SistemaGerenciamentoResponsavel() {
        this.responsaveis = new ArrayList<>();
    }

    @Override
    public Responsavel cadastrar(Responsavel responsavel) throws UsuarioJaExistenteException {
        for (Responsavel r : responsaveis) {
            if (r.getId().equals(responsavel.getId())) {
                throw new UsuarioJaExistenteException("Já existe um responsável com o id: " + responsavel.getId());
            }
        }
        responsaveis.add(responsavel);
        return responsavel;
    }

    @Override
    public Responsavel atualizar(String id, Responsavel responsavelParaAtualizar) throws UsuarioNaoEncontradoException {
        for (Responsavel r : responsaveis) {
            if (r.getId().equals(id)) {
                r.setNome(responsavelParaAtualizar.getNome());
                r.setEmail(responsavelParaAtualizar.getEmail());
                r.setTelefone(responsavelParaAtualizar.getTelefone());
                r.setParentesco(responsavelParaAtualizar.getParentesco());
                return r;
            }
        }
        throw new UsuarioNaoEncontradoException("Responsável de id: " + id+" não encontrado!");
    }

    @Override
    public Responsavel remover(String id) throws UsuarioNaoEncontradoException {
        for (Responsavel r : responsaveis){
            if(r.getId().equals(id)){
                responsaveis.remove(r);
                return r;
            }
        }
        throw new UsuarioNaoEncontradoException("Responsável de id: " + id+" não encontrado!");
    }

    @Override
    public Responsavel procurar(String id) throws UsuarioNaoEncontradoException {
        for (Responsavel r : responsaveis) {
            if (r.getId().equals(id)) {
                return r;
            }
        }
        throw new UsuarioNaoEncontradoException("Responsável de id: " + id+" não encontrado!");
    }

    @Override
    public Responsavel procurarPorNome(String nome) throws UsuarioNaoEncontradoException {
        for (Responsavel r : responsaveis) {
            if (r.getNome() != null && r.getNome().equalsIgnoreCase(nome)) {
                return r;
            }
        }
        throw new UsuarioNaoEncontradoException("Responsável de nome: " + nome+" não encontrado!");
    }

    @Override
    public Responsavel procurarPorTelefone(String telefone) throws UsuarioNaoEncontradoException {
        for (Responsavel r : responsaveis) {
            if (r.getTelefone() != null && r.getTelefone().equals(telefone)) {
                return r;
            }
        }
        throw new UsuarioNaoEncontradoException("Responsável de telefone: " + telefone+" não encontrado!");
    }

    @Override
    public Responsavel procurarPorEmail(String email) throws UsuarioNaoEncontradoException {
        for (Responsavel r : responsaveis) {
            if (r.getEmail() != null && r.getEmail().equalsIgnoreCase(email)) {
                return r;
            }
        }
        throw new UsuarioNaoEncontradoException("Responsável de email: " + email+" não encontrado!");
    }

    @Override
    public List<Responsavel> listarTodos() {
        return responsaveis;
    }

    @Override
    public List<Responsavel> listarPorParentesco(String parentesco) {
        List<Responsavel> resultado = new ArrayList<>();
        for (Responsavel r : responsaveis) {
            if (r.getParentesco() != null && r.getParentesco().equalsIgnoreCase(parentesco)) {
                resultado.add(r);
            }
        }
        return resultado;
    }
}
