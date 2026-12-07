package com.inri.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Supplier;

import com.inri.exceptions.PersistenciaException;
import com.inri.interfaces.SistemaGerenciamentoCoordenadorI;
import com.inri.interfaces.SistemaGerenciamentoEncontroI;
import com.inri.interfaces.SistemaGerenciamentoEventoI;
import com.inri.interfaces.SistemaGerenciamentoGrupoI;
import com.inri.interfaces.SistemaGerenciamentoJovemI;
import com.inri.interfaces.SistemaGerenciamentoResponsavelI;
import com.inri.model.Coordenador;
import com.inri.model.Jovem;
import com.inri.model.Responsavel;

public class Persistencia {

    private final ArquivoDados arquivo;
    private final SistemaGerenciamentoJovemI jovens;
    private final SistemaGerenciamentoResponsavelI responsaveis;
    private final SistemaGerenciamentoCoordenadorI coordenadores;
    private final SistemaGerenciamentoGrupoI grupos;
    private final SistemaGerenciamentoEncontroI encontros;
    private final SistemaGerenciamentoEventoI eventos;
    private BaseDados base = new BaseDados();

    public Persistencia(ArquivoDados arquivo, SistemaGerenciamentoJovemI jovens,
                        SistemaGerenciamentoResponsavelI responsaveis,
                        SistemaGerenciamentoCoordenadorI coordenadores,
                        SistemaGerenciamentoGrupoI grupos, SistemaGerenciamentoEncontroI encontros,
                        SistemaGerenciamentoEventoI eventos) {
        this.arquivo = arquivo;
        this.jovens = jovens;
        this.responsaveis = responsaveis;
        this.coordenadores = coordenadores;
        this.grupos = grupos;
        this.encontros = encontros;
        this.eventos = eventos;
    }

    public void iniciar(Supplier<BaseDados> dadosIniciais) {
        BaseDados lida = null;
        if (arquivo.existe()) {
            try {
                lida = arquivo.carregar();
            } catch (PersistenciaException e) {
                System.err.println("Arquivo de dados inválido (" + e.getMessage() + "). Será guardado como .corrompido.");
                guardarCorrompido();
            }
        }
        boolean primeiraVez = lida == null;
        base = primeiraVez ? dadosIniciais.get() : lida;
        distribuir(base);
        if (primeiraVez) {
            salvar();
        }
    }

    public void salvar() {
        try {
            salvarOuFalhar();
        } catch (PersistenciaException e) {
            System.err.println(e.getMessage());
        }
    }

    public void salvarOuFalhar() throws PersistenciaException {
        BaseDados atual = base;
        atual.jovens.clear();
        atual.jovens.addAll(jovens.listarTodos());
        atual.responsaveis.clear();
        atual.responsaveis.addAll(responsaveis.listarTodos());
        atual.coordenadores.clear();
        atual.coordenadores.addAll(coordenadores.listarTodos());
        atual.grupos.clear();
        atual.grupos.addAll(grupos.listarTodos());
        atual.encontros.clear();
        atual.encontros.addAll(encontros.listarTodos());
        atual.eventos.clear();
        atual.eventos.addAll(eventos.listarTodos());
        atual.presencas.clear();
        atual.encontros.forEach(e -> atual.presencas.addAll(e.getPresencas()));
        atual.participacoes.clear();
        atual.eventos.forEach(e -> atual.participacoes.addAll(e.getParticipacoes()));
        arquivo.salvar(atual);
    }

    private void distribuir(BaseDados dados) {
        grupos.carregarTodos(dados.grupos);
        encontros.carregarTodos(dados.encontros);
        eventos.carregarTodos(dados.eventos);
        try {
            for (Coordenador c : dados.coordenadores) {
                coordenadores.cadastrar(c);
            }
            for (Responsavel r : dados.responsaveis) {
                responsaveis.cadastrar(r);
            }
            for (Jovem j : dados.jovens) {
                jovens.cadastrar(j);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Dados duplicados no arquivo: " + e.getMessage(), e);
        }
    }

    private void guardarCorrompido() {
        Path origem = arquivo.getCaminho();
        Path destino = origem.resolveSibling(origem.getFileName() + ".corrompido");
        try {
            Files.move(origem, destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("Não foi possível guardar o arquivo corrompido: " + e.getMessage());
        }
    }
}
