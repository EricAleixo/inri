package com.inri.view;

import java.util.List;

import javafx.animation.FadeTransition;
import javafx.util.Duration;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.Region;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Base das telas de cadastro: filtros no topo, tabela à esquerda e formulário à direita.
 * As subclasses ligam as ações a um sistema de gerenciamento sobrescrevendo
 * {@link #recarregar()}, {@link #preencher}, {@link #limpar()}, {@link #buscar()},
 * {@link #salvar()} e {@link #excluir()}; as que não sobrescrevem apenas avisam que falta implementar.
 * As subclasses devem chamar {@link #montar()} no fim do construtor.
 */
public abstract class CrudView<T> extends VBox {

    protected final TableView<T> tabela = new TableView<>();
    protected final ObservableList<T> itens = FXCollections.observableArrayList();
    protected final GridPane formulario = new GridPane();
    protected ComboBox<String> criterioBusca;
    protected TextField textoBusca;
    private final Label status = new Label();
    private final String titulo;
    private final String subtitulo;
    private int linhaForm = 0;

    protected CrudView(String titulo, String subtitulo) {
        this.titulo = titulo;
        this.subtitulo = subtitulo;
    }

    protected abstract List<TableColumn<T, ?>> colunas();

    protected abstract void camposDoFormulario();

    /** Controles de busca/filtro exibidos acima da tabela. */
    protected Node filtros() {
        return null;
    }

    /** Barra padrão: critério + texto + botão Buscar (mapeia os procurarPor* das interfaces). */
    protected HBox barraBusca(String... criterios) {
        ComboBox<String> criterio = new ComboBox<>(FXCollections.observableArrayList(criterios));
        criterio.getSelectionModel().selectFirst();
        criterioBusca = criterio;
        TextField texto = new TextField();
        textoBusca = texto;
        texto.setOnAction(e -> buscar());
        texto.setPromptText("Digite para buscar...");
        texto.setPrefWidth(280);
        HBox.setHgrow(texto, Priority.ALWAYS);
        Button buscar = Tema.botao("Buscar", "botao-secundario");
        buscar.setOnAction(e -> buscar());
        HBox barra = new HBox(8, Tema.rotulo("Buscar por"), criterio, texto, buscar);
        barra.setAlignment(Pos.CENTER_LEFT);
        return barra;
    }

    protected void buscar() {
        naoImplementado();
    }

    protected void salvar() {
        naoImplementado();
    }

    protected void excluir() {
        naoImplementado();
    }

    protected void novo() {
        tabela.getSelectionModel().clearSelection();
        limpar();
        mensagem("", "");
    }

    protected void novoSemMensagem() {
        tabela.getSelectionModel().clearSelection();
        limpar();
    }

    protected void recarregar() {
    }

    protected void preencher(T item) {
    }

    protected void limpar() {
    }

    protected T selecionado() {
        return tabela.getSelectionModel().getSelectedItem();
    }

    protected void sucesso(String texto) {
        mensagem(texto, "status-ok");
    }

    protected void erro(String texto) {
        mensagem(texto, "status-erro");
    }

    protected boolean confirmar(String pergunta) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, pergunta, ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        a.setTitle("Confirmação");
        return a.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    private void mensagem(String texto, String classe) {
        status.getStyleClass().removeAll("status-ok", "status-erro", "status-aviso");
        status.getStyleClass().add(classe.isEmpty() ? "status-aviso" : classe);
        status.setText(texto);
        status.setOpacity(0);
        FadeTransition f = new FadeTransition(Duration.millis(300), status);
        f.setToValue(1);
        f.play();
    }

    protected void adicionarCampo(String rotulo, Node campo) {
        formulario.add(Tema.rotulo(rotulo), 0, linhaForm++);
        formulario.add(campo, 0, linhaForm++);
    }

    protected void naoImplementado() {
        mensagem("Tela sem funcionalidade: o sistema de gerenciamento ainda não foi implementado.", "");
    }

    protected void montar() {
        setSpacing(18);
        setPadding(new Insets(32, 36, 28, 36));

        Label t = new Label(titulo);
        t.getStyleClass().add("titulo");
        Label s = new Label(subtitulo);
        s.getStyleClass().add("subtitulo");

        Button bNovo = Tema.botao("Novo", "botao-primario", "fas-plus");
        bNovo.setOnAction(e -> novo());
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox cabecalho = new HBox(new VBox(2, t, s), espaco, bNovo);
        cabecalho.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(cabecalho);

        Node f = filtros();
        if (f != null) {
            VBox barra = new VBox(f);
            barra.getStyleClass().add("barra-filtros");
            getChildren().add(barra);
        }

        tabela.getColumns().addAll(colunas());
        tabela.setItems(itens);
        tabela.getSelectionModel().selectedItemProperty().addListener((o, antes, novo) -> {
            if (novo != null) {
                preencher(novo);
            }
        });
        Label vazio = new Label("Nenhum registro para exibir");
        vazio.getStyleClass().add("subtitulo");
        tabela.setPlaceholder(vazio);
        tabela.setFixedCellSize(46);
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Label contador = new Label();
        contador.getStyleClass().add("subtitulo");
        contador.textProperty().bind(Bindings.size(itens).asString("%d registro(s)"));
        VBox esquerda = new VBox(8, tabela, contador);
        VBox.setVgrow(tabela, Priority.ALWAYS);
        HBox.setHgrow(esquerda, Priority.ALWAYS);

        // Formulário (painel lateral)
        Label tf = new Label("Detalhes");
        tf.getStyleClass().add("secao-titulo");
        formulario.setVgap(6);
        formulario.getColumnConstraints().add(new ColumnConstraints(10, 300, Double.MAX_VALUE, Priority.ALWAYS, null, true));
        camposDoFormulario();

        ScrollPane rolagem = new ScrollPane(formulario);
        rolagem.setFitToWidth(true);
        rolagem.getStyleClass().add("rolagem");
        VBox.setVgrow(rolagem, Priority.ALWAYS);

        Button bSalvar = Tema.botao("Salvar", "botao-primario");
        Button bExcluir = Tema.botao("Excluir", "botao-perigo");
        bSalvar.setOnAction(e -> salvar());
        bExcluir.setOnAction(e -> excluir());
        bSalvar.setMaxWidth(Double.MAX_VALUE);
        bExcluir.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(bSalvar, Priority.ALWAYS);
        HBox.setHgrow(bExcluir, Priority.ALWAYS);
        HBox acoes = new HBox(10, bSalvar, bExcluir);

        status.getStyleClass().add("status-aviso");
        status.setWrapText(true);

        VBox card = new VBox(14, tf, rolagem, acoes, status);
        card.getStyleClass().add("card");
        card.setPrefWidth(380);
        card.setMinWidth(340);
        card.setMaxWidth(420);

        HBox corpo = new HBox(20, esquerda, card);
        VBox.setVgrow(corpo, Priority.ALWAYS);
        getChildren().add(corpo);

        recarregar();

        // Animação de entrada em cascata
        int i = 0;
        for (Node filho : getChildren()) {
            Tema.entrar(filho, 60 * i++);
        }
    }
}
