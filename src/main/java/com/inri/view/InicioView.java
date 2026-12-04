package com.inri.view;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/** Painel inicial: saudação, indicadores clicáveis, acesso rápido e agenda. */
public class InicioView extends ScrollPane {

    private final Consumer<String> ir;

    public InicioView(Consumer<String> ir) {
        this.ir = ir;
        getStyleClass().add("rolagem");
        setFitToWidth(true);

        VBox raiz = new VBox(24);
        raiz.setPadding(new Insets(32, 36, 32, 36));
        raiz.getChildren().addAll(hero(), indicadores(), colunas());
        setContent(raiz);

        int i = 0;
        for (Node n : raiz.getChildren()) {
            Tema.entrar(n, 90 * i++);
        }
    }

    private Node hero() {
        int h = LocalTime.now().getHour();
        String saudacao = h < 12 ? "Bom dia" : h < 18 ? "Boa tarde" : "Boa noite";
        String data = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", new Locale("pt", "BR")));

        Label titulo = new Label(saudacao + ", coordenação");
        titulo.getStyleClass().add("titulo-grande");
        Label sub = new Label("Acompanhe jovens, encontros e eventos do grupo em um só lugar.");
        sub.getStyleClass().add("subtitulo");
        sub.setWrapText(true);
        Label dataLbl = new Label(data.substring(0, 1).toUpperCase() + data.substring(1));
        dataLbl.getStyleClass().add("chip");

        Button novoJovem = Tema.botao("Cadastrar jovem", "botao-primario", "fas-plus");
        novoJovem.setOnAction(e -> ir.accept("Jovens"));
        Button agendar = Tema.botao("Agendar encontro", "botao-secundario");
        agendar.setOnAction(e -> ir.accept("Encontros"));

        VBox texto = new VBox(10, dataLbl, titulo, sub, new HBox(10, novoJovem, agendar));
        ((HBox) texto.getChildren().get(3)).setPadding(new Insets(8, 0, 0, 0));
        texto.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(texto, Priority.ALWAYS);

        ImageView logo = Tema.logoView(190);
        logo.setEffect(new DropShadow(24, Color.web("#f1d9b8", 0.35)));

        HBox hero = new HBox(24, texto, logo);
        hero.getStyleClass().addAll("card", "hero");
        hero.setAlignment(Pos.CENTER_LEFT);
        return hero;
    }

    private Node indicadores() {
        HBox linha = new HBox(16,
                indicador("fas-user-friends", "Jovens", "Jovens", "cadastrados"),
                indicador("fas-hands-helping", "Responsáveis", "Responsáveis", "vinculados"),
                indicador("fas-calendar-alt", "Encontros", "Encontros", "agendados"),
                indicador("fas-star", "Eventos", "Eventos", "programados"));
        return linha;
    }

    private Node indicador(String icone, String titulo, String destino, String legenda) {
        Label ic = new Label();
        ic.setGraphic(Tema.icone(icone));
        ic.getStyleClass().add("indicador-icone");
        Label numero = new Label("0");
        numero.getStyleClass().add("card-numero");
        Label rotulo = new Label(titulo);
        rotulo.getStyleClass().add("indicador-titulo");
        Label leg = new Label(legenda);
        leg.getStyleClass().add("subtitulo");

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(ic, espaco, numero);
        topo.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(8, topo, new VBox(0, rotulo, leg));
        card.getStyleClass().addAll("card", "card-clicavel");
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setOnMouseClicked(e -> ir.accept(destino));
        Tema.efeitoHover(card);
        return card;
    }

    private Node colunas() {
        VBox acesso = secao("Acesso rápido", "Atalhos para as tarefas mais comuns",
                atalho("fas-calendar-plus", "Agendar encontro", "Encontros"),
                atalho("fas-clipboard-check", "Registrar presença", "Presenças"),
                atalho("fas-star", "Criar evento", "Eventos"),
                atalho("fas-ticket-alt", "Inscrever em evento", "Participações"),
                atalho("fas-users", "Gerenciar grupos", "Grupos"));

        VBox agenda = secao("Próximos encontros", "O que está marcado para os próximos dias",
                vazio("Nenhum encontro agendado", "Quando houver encontros, eles aparecem aqui."));
        VBox pendencias = secao("Avisos", "Pendências e lembretes",
                vazio("Tudo em dia", "Nenhum aviso no momento."));

        VBox direita = new VBox(16, agenda, pendencias);
        HBox.setHgrow(direita, Priority.ALWAYS);
        HBox.setHgrow(acesso, Priority.ALWAYS);
        acesso.setPrefWidth(10);
        direita.setPrefWidth(10);
        return new HBox(16, acesso, direita);
    }

    private VBox secao(String titulo, String subtitulo, Node... filhos) {
        Label t = new Label(titulo);
        t.getStyleClass().add("secao-titulo");
        Label s = new Label(subtitulo);
        s.getStyleClass().add("subtitulo");
        VBox caixa = new VBox(10, new VBox(2, t, s));
        caixa.getChildren().addAll(filhos);
        caixa.getStyleClass().add("card");
        return caixa;
    }

    private Node atalho(String icone, String texto, String destino) {
        Label ic = new Label();
        ic.setGraphic(Tema.icone(icone));
        ic.getStyleClass().add("atalho-icone");
        Label t = new Label(texto);
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        Label seta = new Label();
        seta.setGraphic(Tema.icone("fas-chevron-right"));
        seta.getStyleClass().add("atalho-seta");
        HBox linha = new HBox(12, ic, t, espaco, seta);
        linha.setAlignment(Pos.CENTER_LEFT);
        linha.getStyleClass().add("atalho");
        linha.setOnMouseClicked(e -> ir.accept(destino));
        return linha;
    }

    private Node vazio(String titulo, String texto) {
        Label t = new Label(titulo);
        t.getStyleClass().add("indicador-titulo");
        Label s = new Label(texto);
        s.getStyleClass().add("subtitulo");
        VBox v = new VBox(4, t, s);
        v.setAlignment(Pos.CENTER);
        v.setPadding(new Insets(18));
        v.getStyleClass().add("vazio");
        return v;
    }
}
