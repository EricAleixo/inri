package com.inri.interfaces;

import com.inri.exceptions.UsuarioJaExistenteException;
import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.model.Usuario;
import java.util.List;

public interface SistemaGerenciamento {
    public void cadastrar(Usuario usuario) throws UsuarioJaExistenteException;
    public void atualizar(String id, Usuario usuarioParaAtualizar) throws UsuarioNaoEncontradoException;
    public void remover(String id) throws UsuarioNaoEncontradoException;

    public Usuario procurar(String id) throws UsuarioNaoEncontradoException;
    public Usuario procurarPorNome(String nome) throws UsuarioNaoEncontradoException;
    public Usuario procurarPorTelefone(String telefone) throws UsuarioNaoEncontradoException;
    public Usuario procurarPorEmail(String email) throws UsuarioNaoEncontradoException;

    public List<Usuario> listarTodos();
}
