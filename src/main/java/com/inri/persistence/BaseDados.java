package com.inri.persistence;

import java.util.ArrayList;
import java.util.List;

import com.inri.model.Coordenador;
import com.inri.model.Encontro;
import com.inri.model.Evento;
import com.inri.model.GrupoJovem;
import com.inri.model.Jovem;
import com.inri.model.Participacao;
import com.inri.model.Presenca;
import com.inri.model.Responsavel;

public class BaseDados {

    public final List<Jovem> jovens = new ArrayList<>();
    public final List<Responsavel> responsaveis = new ArrayList<>();
    public final List<Coordenador> coordenadores = new ArrayList<>();
    public final List<GrupoJovem> grupos = new ArrayList<>();
    public final List<Encontro> encontros = new ArrayList<>();
    public final List<Evento> eventos = new ArrayList<>();
    public final List<Presenca> presencas = new ArrayList<>();
    public final List<Participacao> participacoes = new ArrayList<>();
}
