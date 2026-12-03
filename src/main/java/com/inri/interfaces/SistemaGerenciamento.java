package com.inri.interfaces;

import com.inri.model.Usuario;
import java.util.List;

public interface SistemaGerenciamento {
    public Usuario cadastrar(Usuario usuario);//UsuarioJaExistenteException
    public Usuario atualizar(String id, Usuario usuarioParaAtualizar);//UsuarioNaoEncontrado
    public Usuario remover(String id);//UsuarioNaoEncontrado

    public Usuario procurar(String id); //UsuarioNaoEncontrado
    public Usuario procurarPorNome(String nome); //UsuarioNaoEncontrado
    public Usuario procurarPorTelefone(String telefone); //UsuarioNaoEncontrado
    public Usuario procurarPorEmail(String email); //UsuarioNaoEncontrado

    public List<Usuario> listarTodos();
}
