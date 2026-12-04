package com.inri.view;

import java.util.List;

import com.inri.model.Presenca;

import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;

public class PresencaView extends CrudView<Presenca> {

    private final DatePicker dataRegistro = new DatePicker();
    private final ComboBox<String> status = new ComboBox<>(
            FXCollections.observableArrayList("Presente", "Ausente", "Justificado"));

    public PresencaView() {
        super("Presenças", "Registro de presença dos jovens nos encontros");
        montar();
    }

    @Override
    protected List<TableColumn<Presenca, ?>> colunas() {
        return List.of(
                Tema.coluna("ID", 120, Presenca::getId),
                Tema.coluna("Data do registro", 140, Presenca::getDataRegistro),
                Tema.coluna("Status", 120, Presenca::getStatus));
    }

    @Override
    protected void camposDoFormulario() {
        dataRegistro.setMaxWidth(Double.MAX_VALUE);
        status.setMaxWidth(Double.MAX_VALUE);
        adicionarCampo("Data do registro", dataRegistro);
        adicionarCampo("Status", status);
    }

    @Override
    protected Node filtros() {
        return barraBusca("ID", "Status");
    }
}
