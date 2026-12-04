package com.inri.view;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.util.Duration;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MenuPrincipal extends Application {

    private final StackPane conteudo = new StackPane();
    private final Map<String, Node> cache = new LinkedHashMap<>();
    private final Map<String, ToggleButton> botoes = new LinkedHashMap<>();
    private Map<String, Supplier<Node>> telas;

    /** Usado pela tela inicial para abrir outras áreas (e marcar o item do menu). */
    private void navegarPara(String nome) {
        ToggleButton b = botoes.get(nome);
        if (b != null) {
            b.setSelected(true);
            abrir(nome, telas.get(nome));
        }
    }

    @Override
    public void start(Stage stage) {
        // Sem implementação de SistemaGerenciamento*I por enquanto: as telas recebem null.
        Map<String, Supplier<Node>> telas = new LinkedHashMap<>();
        telas.put("Início", () -> new InicioView(this::navegarPara));
        telas.put("Jovens", () -> new JovemView(null));
        telas.put("Responsáveis", () -> new ResponsavelView(null));
        telas.put("Coordenadores", () -> new CoordenadorView(null));
        telas.put("Grupos", GrupoJovemView::new);
        telas.put("Encontros", EncontroView::new);
        telas.put("Eventos", EventoView::new);
        telas.put("Presenças", PresencaView::new);
        telas.put("Participações", ParticipacaoView::new);

        Map<String, String> icones = Map.of(
                "Início", "fas-home", "Jovens", "fas-user-friends", "Responsáveis", "fas-hands-helping",
                "Coordenadores", "fas-user-tie", "Grupos", "fas-users", "Encontros", "fas-calendar-alt",
                "Eventos", "fas-star", "Presenças", "fas-clipboard-check", "Participações", "fas-ticket-alt");

        ToggleGroup grupo = new ToggleGroup();
        VBox menu = new VBox(4);
        menu.getStyleClass().add("sidebar");
        menu.setPadding(new Insets(20, 14, 18, 14));
        menu.setPrefWidth(250);
        menu.setMinWidth(250);

        ImageView logo = Tema.logoView(150);
        VBox topo = new VBox(logo);
        topo.setAlignment(Pos.CENTER);
        topo.setPadding(new Insets(0, 0, 10, 0));
        menu.getChildren().add(topo);

        Button login = Tema.botao("Entrar", "botao-primario", "fas-sign-in-alt");
        login.setMaxWidth(Double.MAX_VALUE);
        login.setOnAction(e -> {
            grupo.selectToggle(null);
            abrir("Login", LoginView::new);
        });
        VBox.setMargin(login, new Insets(0, 0, 6, 0));
        menu.getChildren().add(login);

        for (var entrada : telas.entrySet()) {
            if (entrada.getKey().equals("Jovens")) {
                menu.getChildren().add(secao("PESSOAS"));
            } else if (entrada.getKey().equals("Grupos")) {
                menu.getChildren().add(secao("ATIVIDADES"));
            }
            ToggleButton b = new ToggleButton(entrada.getKey(), Tema.icone(icones.get(entrada.getKey())));
            b.getStyleClass().add("nav-botao");
            b.setToggleGroup(grupo);
            b.setMaxWidth(Double.MAX_VALUE);
            deslizarAoPassar(b);
            botoes.put(entrada.getKey(), b);
            b.setOnAction(e -> {
                if (!b.isSelected()) { // impede ficar sem seleção
                    b.setSelected(true);
                }
                abrir(entrada.getKey(), entrada.getValue());
            });
            menu.getChildren().add(b);
            if (entrada.getKey().equals("Início")) {
                b.setSelected(true);
                abrir(entrada.getKey(), entrada.getValue());
            }
        }
        this.telas = telas;

        Button tela = new Button("Tela cheia (F11)", Tema.icone("fas-expand"));
        tela.getStyleClass().add("nav-botao-discreto");
        tela.setMaxWidth(Double.MAX_VALUE);
        tela.setOnAction(e -> alternarTelaCheia(stage));
        Region espaco = new Region();
        VBox.setVgrow(espaco, Priority.ALWAYS);
        menu.getChildren().addAll(espaco, tela);

        BorderPane raiz = new BorderPane(conteudo);
        raiz.setLeft(menu);

        Scene cena = new Scene(raiz, 1280, 800);
        cena.getStylesheets().add(Tema.css());
        stage.setTitle("INRI — Gestão de Jovens");
        stage.getIcons().add(Tema.logo());
        stage.setMinWidth(1000);
        stage.setMinHeight(640);
        stage.setScene(cena);
        stage.setFullScreenExitHint("F11 ou Esc para sair da tela cheia");
        stage.setFullScreenExitKeyCombination(KeyCombination.valueOf("Esc"));
        cena.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.F11) {
                alternarTelaCheia(stage);
            }
        });
        configurarMaximizar(stage);
        stage.setMaximized(true);
        stage.show();
    }

    private boolean telaCheiaManual = false;
    private boolean ajustando = false;
    private double[] boundsAnteriores;

    private void ocuparTela(Stage stage) {
        ajustando = true;
        boundsAnteriores = new double[] { stage.getX(), stage.getY(), stage.getWidth(), stage.getHeight() };
        stage.setMaximized(false);
        Rectangle2D tela = Screen.getPrimary().getVisualBounds();
        stage.setX(tela.getMinX());
        stage.setY(tela.getMinY());
        stage.setWidth(tela.getWidth());
        stage.setHeight(tela.getHeight());
        telaCheiaManual = true;
        ajustando = false;
    }

    private void restaurarTela(Stage stage) {
        ajustando = true;
        telaCheiaManual = false;
        stage.setMaximized(false);
        stage.setX(boundsAnteriores[0]);
        stage.setY(boundsAnteriores[1]);
        stage.setWidth(boundsAnteriores[2]);
        stage.setHeight(boundsAnteriores[3]);
        ajustando = false;
    }

    /**
     * No WSLg o gerenciador de janelas costuma ignorar "maximizar" e "tela cheia".
     * Aqui, se o pedido não surtir efeito, a janela é redimensionada manualmente.
     */
    private void configurarMaximizar(Stage stage) {
        stage.maximizedProperty().addListener((obs, antes, agora) -> {
            if (ajustando) {
                return;
            }
            if (agora) {
                if (telaCheiaManual) { // segundo clique no botão: volta ao normal
                    restaurarTela(stage);
                    return;
                }
                PauseTransition espera = new PauseTransition(Duration.millis(300));
                espera.setOnFinished(e -> {
                    double largura = Screen.getPrimary().getVisualBounds().getWidth();
                    if (stage.getWidth() < largura - 20 && !stage.isFullScreen()) {
                        ocuparTela(stage);
                    }
                });
                espera.play();
            }
        });
    }

    private void alternarTelaCheia(Stage stage) {
        if (telaCheiaManual) {
            restaurarTela(stage);
            return;
        }
        if (stage.isFullScreen()) {
            stage.setFullScreen(false);
            return;
        }
        stage.setFullScreen(true);
        PauseTransition espera = new PauseTransition(Duration.millis(400));
        espera.setOnFinished(e -> {
            if (!stage.isFullScreen()) {
                ocuparTela(stage);
            }
        });
        espera.play();
    }

    private void deslizarAoPassar(Node n) {
        TranslateTransition entra = new TranslateTransition(Duration.millis(150), n);
        entra.setToX(6);
        TranslateTransition sai = new TranslateTransition(Duration.millis(150), n);
        sai.setToX(0);
        n.setOnMouseEntered(e -> {
            sai.stop();
            entra.playFromStart();
        });
        n.setOnMouseExited(e -> {
            entra.stop();
            sai.playFromStart();
        });
    }

    private Label secao(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("sidebar-titulo");
        return l;
    }

    private void abrir(String nome, Supplier<Node> fabrica) {
        Node tela = cache.computeIfAbsent(nome, k -> fabrica.get());
        conteudo.getChildren().setAll(tela);
        tela.setOpacity(0);
        FadeTransition f = new FadeTransition(Duration.millis(350), tela);
        f.setToValue(1);
        f.play();
    }
}
