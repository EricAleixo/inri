package com.inri.interfaces;

import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.model.Usuario;


public interface SistemaGerenciamentoI {
    public Usuario remover(String id) throws UsuarioNaoEncontradoException;

    public Usuario procurar(String id) throws UsuarioNaoEncontradoException;
    public Usuario procurarPorNome(String nome) throws UsuarioNaoEncontradoException;
    public Usuario procurarPorTelefone(String telefone) throws UsuarioNaoEncontradoException;
    public Usuario procurarPorEmail(String email) throws UsuarioNaoEncontradoException;
}
