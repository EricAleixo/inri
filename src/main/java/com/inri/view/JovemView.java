package com.inri.view;

import java.util.List;

import com.inri.interfaces.SistemaGerenciamentoJovemI;
import com.inri.model.Jovem;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class JovemView extends CrudView<Jovem> {

    // Ainda sem implementação concreta: será usada quando as ações forem ligadas.
    private final SistemaGerenciamentoJovemI sistema;

    private final TextField nome = new TextField();
    private final DatePicker nascimento = new DatePicker();
    private final TextField telefone = new TextField();
    private final TextField email = new TextField();
    private final TextField endereco = new TextField();
    private final ComboBox<String> situacao = new ComboBox<>(
            FXCollections.observableArrayList("Ativo", "Inativo", "Afastado"));

    public JovemView(SistemaGerenciamentoJovemI sistema) {
        super("Jovens", "Cadastro e acompanhamento dos jovens do grupo");
        this.sistema = sistema;
        montar();
    }

    @Override
    protected List<TableColumn<Jovem, ?>> colunas() {
        return List.of(
                Tema.coluna("Nome", 200, Jovem::getNome),
                Tema.coluna("Nascimento", 100, Jovem::getDataNascimento),
                Tema.coluna("Telefone", 120, Jovem::getTelefone),
                Tema.coluna("E-mail", 180, Jovem::getEmail),
                Tema.coluna("Situação", 90, Jovem::getSituacao));
    }

    @Override
    protected void camposDoFormulario() {
        situacao.setMaxWidth(Double.MAX_VALUE);
        nascimento.setMaxWidth(Double.MAX_VALUE);
        adicionarCampo("Nome", nome);
        adicionarCampo("Data de nascimento", nascimento);
        adicionarCampo("Telefone", telefone);
        adicionarCampo("E-mail", email);
        adicionarCampo("Endereço", endereco);
        adicionarCampo("Situação", situacao);
    }

    @Override
    protected Node filtros() {
        // listarPorSituacao / listarPorFaixaEtaria
        ComboBox<String> filtroSituacao = new ComboBox<>(
                FXCollections.observableArrayList("Todas", "Ativo", "Inativo", "Afastado"));
        filtroSituacao.getSelectionModel().selectFirst();
        Spinner<Integer> min = campoIdade(12);
        Spinner<Integer> max = campoIdade(30);

        // A idade máxima nunca fica abaixo da mínima (e vice-versa).
        min.valueProperty().addListener((o, antes, novo) -> {
            if (novo != null && max.getValue() != null && novo > max.getValue()) {
                max.getValueFactory().setValue(novo);
            }
        });
        max.valueProperty().addListener((o, antes, novo) -> {
            if (novo != null && min.getValue() != null && novo < min.getValue()) {
                min.getValueFactory().setValue(novo);
            }
        });

        Button filtrar = Tema.botao("Filtrar", "botao-secundario");
        filtrar.setOnAction(e -> buscar());

        HBox filtro = new HBox(8, Tema.rotulo("Situação"), filtroSituacao,
                Tema.rotulo("Idade de"), min, Tema.rotulo("até"), max, Tema.rotulo("anos"), filtrar);
        filtro.setAlignment(Pos.CENTER_LEFT);
        return new VBox(10, barraBusca("Nome", "Telefone", "E-mail", "ID"), filtro);
    }

    /** Spinner de idade: largo, editável e que confirma o valor digitado ao sair do campo. */
    private Spinner<Integer> campoIdade(int inicial) {
        Spinner<Integer> campo = new Spinner<>(0, 120, inicial);
        campo.setEditable(true);
        campo.setPrefWidth(110);
        campo.focusedProperty().addListener((o, antes, focado) -> {
            if (!focado) {
                try {
                    campo.getValueFactory().setValue(Math.max(0, Math.min(120,
                            Integer.parseInt(campo.getEditor().getText().trim()))));
                } catch (NumberFormatException ex) {
                    campo.getEditor().setText(String.valueOf(campo.getValue()));
                }
            }
        });
        return campo;
    }
}
