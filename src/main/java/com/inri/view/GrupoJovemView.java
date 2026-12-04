package com.inri.view;

import java.util.List;

import com.inri.model.GrupoJovem;

import javafx.scene.Node;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class GrupoJovemView extends CrudView<GrupoJovem> {

    private final TextField nome = new TextField();
    private final TextArea descricao = new TextArea();
    private final DatePicker dataCriacao = new DatePicker();

    public GrupoJovemView() {
        super("Grupos de Jovens", "Grupos coordenados e seus participantes");
        montar();
    }

    @Override
    protected List<TableColumn<GrupoJovem, ?>> colunas() {
        return List.of(
                Tema.coluna("Nome", 200, GrupoJovem::getNome),
                Tema.coluna("Descrição", 280, GrupoJovem::getDescricao),
                Tema.coluna("Criado em", 100, GrupoJovem::getDataCriacao));
    }

    @Override
    protected void camposDoFormulario() {
        descricao.setPrefRowCount(3);
        descricao.setWrapText(true);
        dataCriacao.setMaxWidth(Double.MAX_VALUE);
        adicionarCampo("Nome", nome);
        adicionarCampo("Descrição", descricao);
        adicionarCampo("Data de criação", dataCriacao);
    }

    @Override
    protected Node filtros() {
        return barraBusca("Nome", "ID");
    }
}
