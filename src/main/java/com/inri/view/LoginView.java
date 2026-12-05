package com.inri.view;

import java.util.function.Consumer;

import com.inri.exceptions.EmailNaoEncontradoException;
import com.inri.exceptions.SenhaInvalidaException;
import com.inri.model.Usuario;
import com.inri.service.AutenticacaoService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class LoginView extends StackPane {

    public LoginView(AutenticacaoService autenticacao, Consumer<Usuario> aoEntrar) {
        ImageView logo = Tema.logoView(150);

        Label titulo = new Label("Bem-vindo");
        titulo.getStyleClass().add("titulo");
        Label sub = new Label("Entre para ver as suas informações");
        sub.getStyleClass().add("subtitulo");

        TextField email = new TextField();
        email.setPrefHeight(48);
        email.setPromptText("seu@email.com");
        PasswordField senha = new PasswordField();
        senha.setPrefHeight(48);
        senha.setPromptText("Sua senha");

        Button entrar = Tema.botao("Entrar", "botao-primario", "fas-sign-in-alt");
        entrar.setMaxWidth(Double.MAX_VALUE);
        entrar.setPrefHeight(48);

        Label erro = new Label();
        erro.getStyleClass().add("status-aviso");
        erro.setWrapText(true);

        Runnable tentar = () -> {
            try {
                Usuario u = autenticacao.autenticar(email.getText(), senha.getText());
                senha.clear();
                erro.setText("");
                aoEntrar.accept(u);
            } catch (EmailNaoEncontradoException | SenhaInvalidaException ex) {
                erro.setText(ex.getMessage());
            }
        };
        entrar.setOnAction(e -> tentar.run());
        email.setOnAction(e -> senha.requestFocus());
        senha.setOnAction(e -> tentar.run());

        VBox logoBox = new VBox(logo);
        logoBox.setAlignment(Pos.CENTER);

        VBox card = new VBox(10, logoBox, titulo, sub,
                Tema.rotulo("E-mail"), email,
                Tema.rotulo("Senha"), senha,
                entrar, erro);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(560);
        card.setMaxHeight(VBox.USE_PREF_SIZE);
        card.setPadding(new Insets(48, 56, 48, 56));
        VBox.setMargin(entrar, new Insets(24, 0, 0, 0));
        VBox.setMargin(logoBox, new Insets(0, 0, 8, 0));
        card.setFillWidth(true);
        titulo.setMaxWidth(Double.MAX_VALUE);
        sub.setMaxWidth(Double.MAX_VALUE);
        titulo.setAlignment(Pos.CENTER);
        sub.setAlignment(Pos.CENTER);

        VBox centro = new VBox(card);
        centro.setAlignment(Pos.CENTER);
        getChildren().add(centro);
        Tema.entrar(card, 0);
    }
}
