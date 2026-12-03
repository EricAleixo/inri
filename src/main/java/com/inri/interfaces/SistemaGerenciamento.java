package com.inri.interfaces;

import com.inri.Exceptions.UsuarioJaExistenteException;
import com.inri.Exceptions.UsuarioNaoEncontradoException;
import com.inri.model.Usuario;
import java.util.List;

public interface SistemaGerenciamento {
    public Usuario cadastrar(Usuario usuario) throws UsuarioJaExistenteException;
    public Usuario atualizar(String id, Usuario usuarioParaAtualizar) throws UsuarioNaoEncontradoException;
    public Usuario remover(String id) throws UsuarioNaoEncontradoException;

    public Usuario procurar(String id) throws UsuarioNaoEncontradoException;
    public Usuario procurarPorNome(String nome) throws UsuarioNaoEncontradoException;
    public Usuario procurarPorTelefone(String telefone) throws UsuarioNaoEncontradoException;
    public Usuario procurarPorEmail(String email) throws UsuarioNaoEncontradoException;

    public List<Usuario> listarTodos();
}
