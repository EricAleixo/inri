package com.inri.interfaces;

import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.model.Jovem;
import java.util.List;

public interface SistemaGerenciamentoJovem extends SistemaGerenciamento {
    public List<Jovem> listarJovens();
    public List<Jovem> listarPorSituacao(String situacao);
    public List<Jovem> listarPorFaixaEtaria(int idadeMinima, int idadeMaxima);
    public Jovem alterarSituacao(String id, String novaSituacao) throws UsuarioNaoEncontradoException;
}
