package com.inri.interfaces;

import com.inri.exceptions.UsuarioJaExistenteException;
import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.model.Coordenador;
import java.util.List;

public interface SistemaGerenciamentoCoordenadorI extends SistemaGerenciamentoI {
    public Coordenador cadastrar(Coordenador coordenador) throws UsuarioJaExistenteException;
    public Coordenador atualizar(String id, Coordenador coordenadorParaAtualizar) throws UsuarioNaoEncontradoException;
    public Coordenador remover(String id) throws UsuarioNaoEncontradoException;

    public Coordenador procurar(String id) throws UsuarioNaoEncontradoException;
    public Coordenador procurarPorNome(String nome) throws UsuarioNaoEncontradoException;
    public Coordenador procurarPorTelefone(String telefone) throws UsuarioNaoEncontradoException;
    public Coordenador procurarPorEmail(String email) throws UsuarioNaoEncontradoException;

    public List<Coordenador> listarTodos();
}
