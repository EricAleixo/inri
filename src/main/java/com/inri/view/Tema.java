package com.inri.view;

import java.util.function.Function;

import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import org.kordamp.ikonli.javafx.FontIcon;
import javafx.util.Duration;

/** Utilitários de identidade visual compartilhados pelas telas. */
public final class Tema {

    private Tema() {
    }

    public static String css() {
        return Tema.class.getResource("/com/inri/view/inri.css").toExternalForm();
    }

    private static Image logo;

    /** Carrega o logo uma única vez e reaproveita nas telas. */
    public static Image logo() {
        if (logo == null) {
            logo = new Image(Tema.class.getResource("/com/inri/view/logo.png").toExternalForm());
        }
        return logo;
    }

    /** Logo com as bordas arredondadas, na largura pedida. */
    public static ImageView logoView(double largura) {
        Image img = logo();
        ImageView v = new ImageView(img);
        v.setFitWidth(largura);
        v.setPreserveRatio(true);
        double altura = largura * img.getHeight() / img.getWidth();
        double raio = largura * 0.16;
        Rectangle clip = new Rectangle(largura, altura);
        clip.setArcWidth(raio);
        clip.setArcHeight(raio);
        v.setClip(clip);
        return v;
    }

    public static Button botao(String texto, String classeCss) {
        Button b = new Button(texto);
        b.getStyleClass().add(classeCss);
        efeitoHover(b);
        return b;
    }

    /** Leve aumento ao passar o mouse e redução ao clicar. */
    public static void efeitoHover(Node n) {
        n.setOnMouseEntered(e -> escalar(n, 1.05));
        n.setOnMouseExited(e -> escalar(n, 1));
        n.setOnMousePressed(e -> n.setScaleX(0.97));
        n.setOnMouseReleased(e -> n.setScaleX(n.isHover() ? 1.05 : 1));
    }

    private static void escalar(Node n, double alvo) {
        ScaleTransition t = new ScaleTransition(Duration.millis(140), n);
        t.setToX(alvo);
        t.setToY(alvo);
        t.play();
    }

    /** Entrada suave: surge com fade e sobe alguns pixels. */
    public static void entrar(Node n, double atrasoMs) {
        n.setOpacity(0);
        n.setTranslateY(18);
        FadeTransition f = new FadeTransition(Duration.millis(450), n);
        f.setToValue(1);
        f.setDelay(Duration.millis(atrasoMs));
        TranslateTransition t = new TranslateTransition(Duration.millis(450), n);
        t.setToY(0);
        t.setDelay(Duration.millis(atrasoMs));
        f.play();
        t.play();
    }

    public static Button botao(String texto, String classeCss, String icone) {
        Button b = botao(texto, classeCss);
        b.setGraphic(icone(icone));
        b.setGraphicTextGap(10);
        return b;
    }

    /** Ícone vetorial (Font Awesome 5 via Ikonli), ex.: "fas-home". */
    public static FontIcon icone(String literal) {
        return new FontIcon(literal);
    }

    public static Label rotulo(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("rotulo");
        return l;
    }

    public static <T> TableColumn<T, String> coluna(String titulo, double largura, Function<T, ?> extrator) {
        TableColumn<T, String> c = new TableColumn<>(titulo);
        c.setPrefWidth(largura);
        c.setCellValueFactory(d -> {
            Object v = extrator.apply(d.getValue());
            return new javafx.beans.property.SimpleStringProperty(v == null ? "" : v.toString());
        });
        return c;
    }

    public static <T> void exibir(javafx.scene.control.ComboBox<T> combo, Function<T, String> texto) {
        combo.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(T item) {
                return item == null ? "" : texto.apply(item);
            }

            @Override
            public T fromString(String s) {
                return null;
            }
        });
    }

    public static <T> void atualizarItens(javafx.scene.control.ComboBox<T> combo, java.util.List<T> itens) {
        T atual = combo.getValue();
        combo.getItems().setAll(itens);
        combo.setValue(atual != null && combo.getItems().contains(atual) ? atual : null);
    }
}
