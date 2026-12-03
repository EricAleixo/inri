package com.inri.interfaces;

import com.inri.model.Responsavel;
import java.util.List;

public interface SistemaGerenciamentoResponsavel extends SistemaGerenciamento {
    public List<Responsavel> listarResponsaveis();
    public List<Responsavel> listarPorParentesco(String parentesco);
}
