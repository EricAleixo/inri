package com.inri.system;

import java.util.ArrayList;
import java.util.List;

import com.inri.exceptions.RegistroJaExistenteException;
import com.inri.exceptions.RegistroNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoRegistroI;

public abstract class SistemaGerenciamentoRegistro<T> implements SistemaGerenciamentoRegistroI<T> {

    protected final List<T> registros = new ArrayList<>();
    private Runnable aoAlterar = () -> { };

    protected abstract String idDe(T registro);

    protected abstract String nomeDoTipo();

    protected abstract void copiar(T atual, T novo);

    protected void aoCadastrar(T registro) {
    }

    protected void aoRemover(T registro) {
    }

    public void setAoAlterar(Runnable aoAlterar) {
        this.aoAlterar = aoAlterar;
    }

    protected void alterou() {
        aoAlterar.run();
    }

    @Override
    public T cadastrar(T registro) throws RegistroJaExistenteException {
        for (T r : registros) {
            if (idDe(r).equals(idDe(registro))) {
                throw new RegistroJaExistenteException("Já existe " + nomeDoTipo() + " com o id: " + idDe(registro));
            }
        }
        registros.add(registro);
        aoCadastrar(registro);
        alterou();
        return registro;
    }

    @Override
    public T atualizar(String id, T dados) throws RegistroNaoEncontradoException {
        T atual = procurar(id);
        copiar(atual, dados);
        alterou();
        return atual;
    }

    @Override
    public T remover(String id) throws RegistroNaoEncontradoException {
        T atual = procurar(id);
        registros.remove(atual);
        aoRemover(atual);
        alterou();
        return atual;
    }

    @Override
    public T procurar(String id) throws RegistroNaoEncontradoException {
        for (T r : registros) {
            if (idDe(r).equals(id)) {
                return r;
            }
        }
        throw new RegistroNaoEncontradoException(nomeDoTipo() + " de id: " + id + " não encontrado!");
    }

    @Override
    public List<T> listarTodos() {
        return registros;
    }

    public void carregarTodos(List<T> lista) {
        registros.clear();
        registros.addAll(lista);
    }

    protected static boolean contem(String texto, String trecho) {
        return texto != null && trecho != null && texto.toLowerCase().contains(trecho.trim().toLowerCase());
    }
}
