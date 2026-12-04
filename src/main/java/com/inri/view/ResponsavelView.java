package com.inri.view;

import java.util.List;

import com.inri.interfaces.SistemaGerenciamentoResponsavelI;
import com.inri.model.Responsavel;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ResponsavelView extends CrudView<Responsavel> {

    private final SistemaGerenciamentoResponsavelI sistema;

    private final TextField nome = new TextField();
    private final TextField telefone = new TextField();
    private final TextField email = new TextField();
    private final ComboBox<String> parentesco = new ComboBox<>(
            FXCollections.observableArrayList("Pai", "Mãe", "Avô/Avó", "Tio/Tia", "Outro"));

    public ResponsavelView(SistemaGerenciamentoResponsavelI sistema) {
        super("Responsáveis", "Responsáveis vinculados aos jovens");
        this.sistema = sistema;
        montar();
    }

    @Override
    protected List<TableColumn<Responsavel, ?>> colunas() {
        return List.of(
                Tema.coluna("Nome", 220, Responsavel::getNome),
                Tema.coluna("Telefone", 130, Responsavel::getTelefone),
                Tema.coluna("E-mail", 180, Responsavel::getEmail),
                Tema.coluna("Parentesco", 110, Responsavel::getParentesco));
    }

    @Override
    protected void camposDoFormulario() {
        parentesco.setMaxWidth(Double.MAX_VALUE);
        adicionarCampo("Nome", nome);
        adicionarCampo("Telefone", telefone);
        adicionarCampo("E-mail", email);
        adicionarCampo("Parentesco", parentesco);
    }

    @Override
    protected Node filtros() {
        // listarPorParentesco
        ComboBox<String> filtroParentesco = new ComboBox<>(
                FXCollections.observableArrayList("Todos", "Pai", "Mãe", "Avô/Avó", "Tio/Tia", "Outro"));
        filtroParentesco.getSelectionModel().selectFirst();
        Button filtrar = Tema.botao("Filtrar", "botao-secundario");
        filtrar.setOnAction(e -> buscar());
        HBox filtro = new HBox(8, Tema.rotulo("Parentesco"), filtroParentesco, filtrar);
        filtro.setAlignment(Pos.CENTER_LEFT);
        return new VBox(10, barraBusca("Nome", "Telefone", "E-mail", "ID"), filtro);
    }
}
