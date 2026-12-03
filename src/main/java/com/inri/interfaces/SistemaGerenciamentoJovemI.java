package com.inri.interfaces;

import com.inri.exceptions.UsuarioJaExistenteException;
import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.model.Jovem;
import java.util.List;

public interface SistemaGerenciamentoJovemI extends SistemaGerenciamentoI {
    public Jovem cadastrar(Jovem jovem) throws UsuarioJaExistenteException;
    public Jovem atualizar(String id, Jovem jovemParaAtualizar) throws UsuarioNaoEncontradoException;
    public Jovem remover(String id) throws UsuarioNaoEncontradoException;

    public Jovem procurar(String id) throws UsuarioNaoEncontradoException;
    public Jovem procurarPorNome(String nome) throws UsuarioNaoEncontradoException;
    public Jovem procurarPorTelefone(String telefone) throws UsuarioNaoEncontradoException;
    public Jovem procurarPorEmail(String email) throws UsuarioNaoEncontradoException;

    public List<Jovem> listarTodos();

    public List<Jovem> listarPorSituacao(String situacao);
    public List<Jovem> listarPorFaixaEtaria(int idadeMinima, int idadeMaxima);
    public Jovem alterarSituacao(String id, String novaSituacao) throws UsuarioNaoEncontradoException;
}
