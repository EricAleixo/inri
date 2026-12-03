package com.inri.interfaces;

import com.inri.model.Coordenador;
import java.util.List;

public interface SistemaGerenciamentoCoordenador extends SistemaGerenciamento {
    public List<Coordenador> listarCoordenadores();
}
