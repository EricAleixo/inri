package com.inri.view;

import java.util.List;

import com.inri.model.Participacao;

import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;

public class ParticipacaoView extends CrudView<Participacao> {

    private final DatePicker dataInscricao = new DatePicker();
    private final ComboBox<String> status = new ComboBox<>(
            FXCollections.observableArrayList("Inscrito", "Confirmado", "Cancelado"));

    public ParticipacaoView() {
        super("Participações", "Inscrições dos jovens nos eventos");
        montar();
    }

    @Override
    protected List<TableColumn<Participacao, ?>> colunas() {
        return List.of(
                Tema.coluna("ID", 120, Participacao::getId),
                Tema.coluna("Data de inscrição", 140, Participacao::getDataInscricao),
                Tema.coluna("Status", 120, Participacao::getStatus));
    }

    @Override
    protected void camposDoFormulario() {
        dataInscricao.setMaxWidth(Double.MAX_VALUE);
        status.setMaxWidth(Double.MAX_VALUE);
        adicionarCampo("Data de inscrição", dataInscricao);
        adicionarCampo("Status", status);
    }

    @Override
    protected Node filtros() {
        return barraBusca("ID", "Status");
    }
}
