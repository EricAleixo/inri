package com.inri.view;

import java.util.List;

import com.inri.model.Encontro;

import javafx.scene.Node;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class EncontroView extends CrudView<Encontro> {

    private final TextField tema = new TextField();
    private final DatePicker data = new DatePicker();
    private final TextField horario = new TextField();
    private final TextField local = new TextField();
    private final TextArea descricao = new TextArea();

    public EncontroView() {
        super("Encontros", "Agendamento e cancelamento de encontros do grupo");
        montar();
    }

    @Override
    protected List<TableColumn<Encontro, ?>> colunas() {
        return List.of(
                Tema.coluna("Tema", 200, Encontro::getTema),
                Tema.coluna("Data", 100, Encontro::getData),
                Tema.coluna("Horário", 80, Encontro::getHorario),
                Tema.coluna("Local", 160, Encontro::getLocal));
    }

    @Override
    protected void camposDoFormulario() {
        descricao.setPrefRowCount(3);
        descricao.setWrapText(true);
        data.setMaxWidth(Double.MAX_VALUE);
        horario.setPromptText("19:30");
        adicionarCampo("Tema", tema);
        adicionarCampo("Data", data);
        adicionarCampo("Horário", horario);
        adicionarCampo("Local", local);
        adicionarCampo("Descrição", descricao);
    }

    @Override
    protected Node filtros() {
        return barraBusca("Tema", "Local", "ID");
    }
}
