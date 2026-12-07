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
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import com.inri.exceptions.PersistenciaException;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.util.Duration;
import com.inri.model.Coordenador;
import com.inri.model.Usuario;
import com.inri.service.AutenticacaoService;
import com.inri.service.CadastroService;
import com.inri.service.FotoService;
import com.inri.persistence.ArquivoDados;
import com.inri.persistence.Persistencia;
import java.nio.file.Path;
import com.inri.boot.DadosIniciais;
import com.inri.system.SistemaGerenciamentoCoordenador;
import com.inri.system.SistemaGerenciamentoEncontro;
import com.inri.system.SistemaGerenciamentoEvento;
import com.inri.system.SistemaGerenciamentoGrupo;
import com.inri.system.SistemaGerenciamentoParticipacao;
import com.inri.system.SistemaGerenciamentoPresenca;
import com.inri.system.SistemaGerenciamentoJovem;
import com.inri.system.SistemaGerenciamentoResponsavel;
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
    private final Map<String, ToggleButton> botoes = new LinkedHashMap<>();
    private Map<String, Supplier<Node>> telas;

    private void navegarPara(String nome) {
        ToggleButton b = botoes.get(nome);
        if (b != null) {
            b.setSelected(true);
            abrir(nome, telas.get(nome));
        }
    }

    private final SistemaGerenciamentoJovem jovens = new SistemaGerenciamentoJovem();
    private final SistemaGerenciamentoResponsavel responsaveis = new SistemaGerenciamentoResponsavel();
    private final SistemaGerenciamentoCoordenador coordenadores = new SistemaGerenciamentoCoordenador();
    private final SistemaGerenciamentoGrupo grupos = new SistemaGerenciamentoGrupo();
    private final SistemaGerenciamentoEncontro encontros = new SistemaGerenciamentoEncontro();
    private final SistemaGerenciamentoEvento eventos = new SistemaGerenciamentoEvento();
    private final SistemaGerenciamentoPresenca presencas = new SistemaGerenciamentoPresenca(encontros);
    private final SistemaGerenciamentoParticipacao participacoes = new SistemaGerenciamentoParticipacao(eventos);
    private final CadastroService cadastro = new CadastroService(jovens, responsaveis, coordenadores);
    private final FotoService fotos = new FotoService();
    private final Persistencia persistencia = new Persistencia(
            new ArquivoDados(Path.of("dados", "dados.txt")),
            jovens, responsaveis, coordenadores, grupos, encontros, eventos);
    private final AutenticacaoService autenticacao = new AutenticacaoService(jovens, responsaveis, coordenadores);

    private Stage stage;
    private BorderPane raiz;
    private Usuario usuarioLogado;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        persistencia.iniciar(DadosIniciais::criar);
        jovens.setAoAlterar(persistencia::salvar);
        responsaveis.setAoAlterar(persistencia::salvar);
        coordenadores.setAoAlterar(persistencia::salvar);
        grupos.setAoAlterar(persistencia::salvar);
        encontros.setAoAlterar(persistencia::salvar);
        eventos.setAoAlterar(persistencia::salvar);
        presencas.setAoAlterar(persistencia::salvar);
        participacoes.setAoAlterar(persistencia::salvar);

        raiz = new BorderPane(conteudo);
        mostrarLogin();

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

    @Override
    public void stop() {
        persistencia.salvar();
    }

    private void salvarManualmente() {
        Alert alerta;
        try {
            persistencia.salvarOuFalhar();
            alerta = new Alert(Alert.AlertType.INFORMATION, "Dados salvos com sucesso.");
        } catch (PersistenciaException e) {
            alerta = new Alert(Alert.AlertType.ERROR, "Erro ao salvar: " + e.getMessage());
        }
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private void mostrarLogin() {
        usuarioLogado = null;
        botoes.clear();
        raiz.setLeft(construirMenu(null));
        abrir("Login", () -> new LoginView(autenticacao, this::entrar));
    }

    private void entrar(Usuario usuario) {
        usuarioLogado = usuario;
        botoes.clear();
        raiz.setLeft(construirMenu(usuario));
    }

    private VBox construirMenu(Usuario usuario) {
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

        if (usuario != null) {
            Label ola = new Label("Olá, " + usuario.getNome());
            ola.getStyleClass().add("sidebar-titulo");
            ola.setWrapText(true);
            menu.getChildren().add(ola);

            Button sair = Tema.botao("Sair", "botao-secundario", "fas-sign-out-alt");
            sair.setMaxWidth(Double.MAX_VALUE);
            sair.setOnAction(e -> mostrarLogin());
            VBox.setMargin(sair, new Insets(0, 0, 6, 0));

            Button salvar = Tema.botao("Salvar dados", "botao-secundario", "fas-save");
            salvar.setMaxWidth(Double.MAX_VALUE);
            salvar.setOnAction(e -> salvarManualmente());
            VBox.setMargin(salvar, new Insets(0, 0, 6, 0));
            menu.getChildren().addAll(salvar, sair);

            ToggleGroup grupo = new ToggleGroup();
            Map<String, Supplier<Node>> telas = new LinkedHashMap<>();
            telas.put("Início", () -> new InicioView(this::navegarPara, usuarioLogado.getNome(),
                    usuarioLogado instanceof Coordenador ? contagens() : null));
            telas.put("Meu perfil", () -> new PerfilView(usuarioLogado, fotos, persistencia::salvar));
            if (usuario instanceof Coordenador) {
                telas.put("Jovens", () -> new JovemView(jovens, responsaveis, cadastro));
                telas.put("Responsáveis", () -> new ResponsavelView(responsaveis, cadastro));
                telas.put("Coordenadores", () -> new CoordenadorView(coordenadores, cadastro, usuarioLogado.getId()));
                telas.put("Grupos", () -> new GrupoJovemView(grupos, coordenadores, jovens));
                telas.put("Encontros", () -> new EncontroView(encontros, grupos, coordenadores));
                telas.put("Eventos", () -> new EventoView(eventos));
                telas.put("Presenças", () -> new PresencaView(presencas, encontros, jovens));
                telas.put("Participações", () -> new ParticipacaoView(participacoes, eventos, jovens));
            }
            this.telas = telas;

            Map<String, String> icones = Map.of(
                    "Início", "fas-home", "Meu perfil", "fas-id-card", "Jovens", "fas-user-friends",
                    "Responsáveis", "fas-hands-helping", "Coordenadores", "fas-user-tie", "Grupos", "fas-users",
                    "Encontros", "fas-calendar-alt", "Eventos", "fas-star", "Presenças", "fas-clipboard-check",
                    "Participações", "fas-ticket-alt");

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
                    if (!b.isSelected()) {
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
        }

        Button tela = new Button("Tela cheia (F11)", Tema.icone("fas-expand"));
        tela.getStyleClass().add("nav-botao-discreto");
        tela.setMaxWidth(Double.MAX_VALUE);
        tela.setOnAction(e -> alternarTelaCheia(stage));
        Region espaco = new Region();
        VBox.setVgrow(espaco, Priority.ALWAYS);
        menu.getChildren().addAll(espaco, tela);
        return menu;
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

    private void configurarMaximizar(Stage stage) {
        stage.maximizedProperty().addListener((obs, antes, agora) -> {
            if (ajustando) {
                return;
            }
            if (agora) {
                if (telaCheiaManual) {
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

    private Map<String, Integer> contagens() {
        return Map.of("Jovens", jovens.listarTodos().size(),
                "Responsáveis", responsaveis.listarTodos().size(),
                "Encontros", encontros.listarTodos().size(),
                "Eventos", eventos.listarTodos().size());
    }

    private void abrir(String nome, Supplier<Node> fabrica) {
        Node tela = fabrica.get();
        conteudo.getChildren().setAll(tela);
        tela.setOpacity(0);
        FadeTransition f = new FadeTransition(Duration.millis(350), tela);
        f.setToValue(1);
        f.play();
    }
}
