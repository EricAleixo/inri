package com.inri.view;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.inri.exceptions.DadosInvalidosException;
import com.inri.exceptions.RegistroJaExistenteException;
import com.inri.exceptions.RegistroNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoCoordenadorI;
import com.inri.interfaces.SistemaGerenciamentoGrupoI;
import com.inri.interfaces.SistemaGerenciamentoJovemI;
import com.inri.model.Coordenador;
import com.inri.model.GrupoJovem;
import com.inri.model.Jovem;

import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class GrupoJovemView extends CrudView<GrupoJovem> {

    private final SistemaGerenciamentoGrupoI sistema;
    private final SistemaGerenciamentoCoordenadorI coordenadores;
    private final SistemaGerenciamentoJovemI jovens;

    private final TextField nome = new TextField();
    private final TextArea descricao = new TextArea();
    private final DatePicker dataCriacao = new DatePicker();
    private final ComboBox<Coordenador> coordenador = new ComboBox<>();
    private final ListView<Jovem> membros = new ListView<>();

    public GrupoJovemView(SistemaGerenciamentoGrupoI sistema, SistemaGerenciamentoCoordenadorI coordenadores,
                          SistemaGerenciamentoJovemI jovens) {
        super("Grupos de Jovens", "Grupos coordenados e seus participantes");
        this.sistema = sistema;
        this.coordenadores = coordenadores;
        this.jovens = jovens;
        montar();
    }

    @Override
    protected List<TableColumn<GrupoJovem, ?>> colunas() {
        return List.of(
                Tema.coluna("Nome", 180, GrupoJovem::getNome),
                Tema.coluna("Descrição", 240, GrupoJovem::getDescricao),
                Tema.coluna("Coordenador", 150, g -> g.getCoordenador() == null ? null : g.getCoordenador().getNome()),
                Tema.coluna("Jovens", 70, g -> g.getJovens() == null ? 0 : g.getJovens().size()),
                Tema.coluna("Criado em", 100, GrupoJovem::getDataCriacao));
    }

    @Override
    protected void camposDoFormulario() {
        descricao.setPrefRowCount(3);
        descricao.setWrapText(true);
        dataCriacao.setMaxWidth(Double.MAX_VALUE);
        coordenador.setMaxWidth(Double.MAX_VALUE);
        Tema.exibir(coordenador, Coordenador::getNome);
        coordenador.setOnShowing(e -> Tema.atualizarItens(coordenador, coordenadores.listarTodos()));
        Tema.atualizarItens(coordenador, coordenadores.listarTodos());

        membros.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        membros.setPrefHeight(170);
        membros.setCellFactory(l -> new ListCell<>() {
            @Override
            protected void updateItem(Jovem j, boolean vazio) {
                super.updateItem(j, vazio);
                setText(vazio || j == null ? null : j.getNome());
            }
        });
        membros.getItems().setAll(jovens.listarTodos());

        adicionarCampo("Nome", nome);
        adicionarCampo("Descrição", descricao);
        adicionarCampo("Data de criação", dataCriacao);
        adicionarCampo("Coordenador", coordenador);
        adicionarCampo("Jovens do grupo (Ctrl para vários)", membros);
    }

    @Override
    protected Node filtros() {
        return barraBusca("Nome", "ID");
    }

    @Override
    protected void recarregar() {
        itens.setAll(sistema.listarTodos());
    }

    @Override
    protected void preencher(GrupoJovem g) {
        nome.setText(g.getNome());
        descricao.setText(g.getDescricao());
        dataCriacao.setValue(g.getDataCriacao());
        Tema.atualizarItens(coordenador, coordenadores.listarTodos());
        coordenador.setValue(g.getCoordenador());
        membros.getItems().setAll(jovens.listarTodos());
        membros.getSelectionModel().clearSelection();
        if (g.getJovens() != null) {
            g.getJovens().forEach(j -> membros.getSelectionModel().select(j));
        }
    }

    @Override
    protected void limpar() {
        nome.clear();
        descricao.clear();
        dataCriacao.setValue(null);
        coordenador.setValue(null);
        membros.getItems().setAll(jovens.listarTodos());
        membros.getSelectionModel().clearSelection();
    }

    @Override
    protected void buscar() {
        String texto = textoBusca.getText().trim();
        if (texto.isEmpty()) {
            recarregar();
            return;
        }
        try {
            if (criterioBusca.getValue().equals("ID")) {
                itens.setAll(sistema.procurar(texto));
            } else {
                itens.setAll(sistema.procurarPorNome(texto));
            }
            sucesso(itens.size() + " grupo(s) encontrado(s).");
        } catch (RegistroNaoEncontradoException e) {
            itens.clear();
            erro(e.getMessage());
        }
    }

    @Override
    protected void salvar() {
        try {
            String nomeOk = nome.getText().trim();
            if (nomeOk.length() < 2 || nomeOk.length() > 100) {
                throw new DadosInvalidosException("Informe o nome do grupo (2 a 100 caracteres).");
            }
            if (dataCriacao.getValue() == null) {
                throw new DadosInvalidosException("Informe a data de criação.");
            }
            if (coordenador.getValue() == null) {
                throw new DadosInvalidosException("Escolha o coordenador do grupo.");
            }
            List<Jovem> escolhidos = new ArrayList<>(membros.getSelectionModel().getSelectedItems());
            GrupoJovem atual = selecionado();
            String id = atual == null ? UUID.randomUUID().toString().substring(0, 8) : atual.getId();
            GrupoJovem dados = new GrupoJovem(id, nomeOk, descricao.getText().trim(), dataCriacao.getValue(),
                    coordenador.getValue(), null, null);
            dados.setJovens(escolhidos);
            if (atual == null) {
                sistema.cadastrar(dados);
                sucesso("Grupo cadastrado.");
            } else {
                sistema.atualizar(id, dados);
                sucesso("Grupo atualizado.");
            }
            recarregar();
            novoSemMensagem();
        } catch (DadosInvalidosException | RegistroJaExistenteException | RegistroNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }

    @Override
    protected void excluir() {
        GrupoJovem atual = selecionado();
        if (atual == null) {
            erro("Selecione um grupo na tabela para excluir.");
            return;
        }
        int encontros = atual.getEncontros() == null ? 0 : atual.getEncontros().size();
        String aviso = encontros > 0 ? "\n" + encontros + " encontro(s) ficarão sem grupo." : "";
        if (!confirmar("Excluir o grupo " + atual.getNome() + "?" + aviso)) {
            return;
        }
        try {
            sistema.remover(atual.getId());
            recarregar();
            novoSemMensagem();
            sucesso("Grupo excluído.");
        } catch (RegistroNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }
}
