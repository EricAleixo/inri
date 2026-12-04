package com.inri.view;

import java.util.List;

import com.inri.model.Evento;

import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class EventoView extends CrudView<Evento> {

    private final TextField nome = new TextField();
    private final TextArea descricao = new TextArea();
    private final DatePicker data = new DatePicker();
    private final TextField local = new TextField();
    private final ComboBox<String> tipo = new ComboBox<>(
            FXCollections.observableArrayList("Retiro", "Missa", "Oração", "Social", "Formação"));

    public EventoView() {
        super("Eventos", "Criação, edição e cancelamento de eventos");
        montar();
    }

    @Override
    protected List<TableColumn<Evento, ?>> colunas() {
        return List.of(
                Tema.coluna("Nome", 200, Evento::getNome),
                Tema.coluna("Tipo", 100, Evento::getTipo),
                Tema.coluna("Data", 100, Evento::getData),
                Tema.coluna("Local", 160, Evento::getLocal));
    }

    @Override
    protected void camposDoFormulario() {
        descricao.setPrefRowCount(3);
        descricao.setWrapText(true);
        data.setMaxWidth(Double.MAX_VALUE);
        tipo.setMaxWidth(Double.MAX_VALUE);
        adicionarCampo("Nome", nome);
        adicionarCampo("Tipo", tipo);
        adicionarCampo("Data", data);
        adicionarCampo("Local", local);
        adicionarCampo("Descrição", descricao);
    }

    @Override
    protected Node filtros() {
        return barraBusca("Nome", "Tipo", "Local", "ID");
    }
}
