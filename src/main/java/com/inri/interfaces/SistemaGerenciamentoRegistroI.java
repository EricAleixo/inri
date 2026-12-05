package com.inri.interfaces;

import java.util.List;

import com.inri.exceptions.RegistroJaExistenteException;
import com.inri.exceptions.RegistroNaoEncontradoException;

public interface SistemaGerenciamentoRegistroI<T> {
    public T cadastrar(T registro) throws RegistroJaExistenteException;
    public T atualizar(String id, T dados) throws RegistroNaoEncontradoException;
    public T remover(String id) throws RegistroNaoEncontradoException;
    public T procurar(String id) throws RegistroNaoEncontradoException;
    public List<T> listarTodos();
}
