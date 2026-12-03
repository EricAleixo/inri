package com.inri.interfaces;

import com.inri.exceptions.UsuarioJaExistenteException;
import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.model.Responsavel;
import java.util.List;

public interface SistemaGerenciamentoResponsavelI extends SistemaGerenciamentoI {
    public Responsavel cadastrar(Responsavel responsavel) throws UsuarioJaExistenteException;
    public Responsavel atualizar(String id, Responsavel responsavelParaAtualizar) throws UsuarioNaoEncontradoException;
    public Responsavel remover(String id) throws UsuarioNaoEncontradoException;

    public Responsavel procurar(String id) throws UsuarioNaoEncontradoException;
    public Responsavel procurarPorNome(String nome) throws UsuarioNaoEncontradoException;
    public Responsavel procurarPorTelefone(String telefone) throws UsuarioNaoEncontradoException;
    public Responsavel procurarPorEmail(String email) throws UsuarioNaoEncontradoException;

    public List<Responsavel> listarTodos();

    public List<Responsavel> listarPorParentesco(String parentesco);
}
