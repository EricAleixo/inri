package com.inri.boot;

import java.time.LocalDate;
import java.util.ArrayList;

import com.inri.model.Coordenador;
import com.inri.model.Encontro;
import com.inri.model.Evento;
import com.inri.model.GrupoJovem;
import com.inri.model.Jovem;
import com.inri.model.Participacao;
import com.inri.model.Perfil;
import com.inri.model.Presenca;
import com.inri.model.Responsavel;
import com.inri.persistence.BaseDados;
import com.inri.service.SenhaHash;

public final class DadosIniciais {

    public static final String SENHA_DEMO = "Senha123";

    private DadosIniciais() {
    }

    public static BaseDados criar() {
        BaseDados base = new BaseDados();
        String senha = SenhaHash.gerar(SENHA_DEMO);

        Coordenador coord = new Coordenador("c1", "Daniel Bedregras", "coordenador@inri.com", "81999990001",
                senha, new Perfil("Coordena o grupo há 5 anos.", null, "João Pessoa - PB", LocalDate.of(1985, 3, 12)),
                new ArrayList<>(), new ArrayList<>());

        GrupoJovem grupo = new GrupoJovem("g1", "Jovens INRI", "Grupo principal de jovens",
                LocalDate.of(2020, 2, 1), coord, new ArrayList<>(), new ArrayList<>());
        coord.getGrupos().add(grupo);

        Responsavel resp = new Responsavel("r1", "Edimilson Fabrício", "responsavel@inri.com", "81999990002",
                senha, new Perfil("Pai de Eric.", null, "Guarabira - PB", LocalDate.of(1978, 7, 4)),
                "Pai", new ArrayList<>());

        Jovem jovem = new Jovem("j1", "Eric Aleixo", "jovem@inri.com", "81999990003",
                senha, new Perfil("Toco violão nos encontros.", null, "Guarabira - PB", LocalDate.of(2007, 5, 20)),
                LocalDate.of(2007, 5, 20), "Rua das Flores, 100 - Olinda", "Ativo", resp, grupo,
                new ArrayList<>(), new ArrayList<>());
        resp.getJovens().add(jovem);
        grupo.getJovens().add(jovem);

        Encontro encontro = new Encontro();
        encontro.setId("e1");
        encontro.setTema("Primeiro encontro do ano");
        encontro.setData(LocalDate.of(2027, 1, 10));
        encontro.setHorario("19:00");
        encontro.setLocal("Salão paroquial");
        encontro.setDescricao("Acolhida e planejamento");
        encontro.setGrupo(grupo);
        encontro.setCoordenador(coord);
        encontro.setPresencas(new ArrayList<>());
        grupo.getEncontros().add(encontro);
        coord.getEncontros().add(encontro);

        Evento evento = new Evento();
        evento.setId("v1");
        evento.setNome("Retiro de verão");
        evento.setDescricao("Fim de semana de retiro");
        evento.setData(LocalDate.of(2027, 2, 20));
        evento.setLocal("Sítio Esperança");
        evento.setTipo("Retiro");
        evento.setParticipacoes(new ArrayList<>());

        Presenca presenca = new Presenca("p1", LocalDate.of(2027, 1, 10), "Presente", encontro, jovem);
        encontro.getPresencas().add(presenca);
        jovem.getPresencas().add(presenca);

        Participacao participacao = new Participacao("pt1", LocalDate.of(2027, 1, 5), "Confirmada", jovem, evento);
        evento.getParticipacoes().add(participacao);
        jovem.getParticipacoes().add(participacao);

        base.coordenadores.add(coord);
        base.responsaveis.add(resp);
        base.jovens.add(jovem);
        base.grupos.add(grupo);
        base.encontros.add(encontro);
        base.eventos.add(evento);
        base.presencas.add(presenca);
        base.participacoes.add(participacao);
        return base;
    }
}
