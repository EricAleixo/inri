package com.inri.view;

import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

import com.inri.exceptions.DadosInvalidosException;
import com.inri.model.Coordenador;
import com.inri.model.Jovem;
import com.inri.model.Perfil;
import com.inri.model.Responsavel;
import com.inri.model.Usuario;
import com.inri.service.FotoService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

public class PerfilView extends ScrollPane {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final double TAMANHO_FOTO = 140;
    private static final double LARGURA_BOTAO = 170;

    private final Usuario usuario;
    private final FotoService fotos;
    private final Runnable aoAlterar;

    private final StackPane avatar = new StackPane();
    private final Button removerFoto = Tema.botao("Remover foto", "botao-secundario", "fas-trash");
    private final Label statusFoto = new Label();
    private final TextArea biografia = new TextArea();
    private final TextField localizacao = new TextField();
    private final Label statusDados = new Label();
    private final GridPane dados = new GridPane();
    private int linha = 0;

    public PerfilView(Usuario usuario, FotoService fotos, Runnable aoAlterar) {
        this.usuario = usuario;
        this.fotos = fotos;
        this.aoAlterar = aoAlterar;
        getStyleClass().add("rolagem");
        setFitToWidth(true);

        Label tipo = new Label(tipoDe(usuario));
        tipo.getStyleClass().add("chip");
        Label nome = new Label(usuario.getNome());
        nome.getStyleClass().add("titulo-grande");
        Label sub = new Label(usuario.getEmail());
        sub.getStyleClass().add("subtitulo");
        VBox identidade = new VBox(8, tipo, nome, sub);
        identidade.setAlignment(Pos.CENTER_LEFT);

        HBox cabecalho = new HBox(28, blocoFoto(), identidade);
        cabecalho.setAlignment(Pos.CENTER_LEFT);

        VBox cardDados = new VBox(18, titulo("Dados da conta"), dados);
        cardDados.getStyleClass().add("card");
        preencherDados();

        Node cardSobre = blocoSobreMim();
        HBox cards = new HBox(18, cardDados, cardSobre);
        cards.setAlignment(Pos.TOP_LEFT);
        for (Node c : new Node[] { cardDados, cardSobre }) {
            HBox.setHgrow(c, Priority.ALWAYS);
            ((VBox) c).setPrefWidth(0);
            ((VBox) c).setMaxWidth(Double.MAX_VALUE);
        }

        VBox raiz = new VBox(18, cabecalho, cards);
        raiz.setMaxWidth(1100);
        raiz.setPadding(new Insets(32, 36, 32, 36));
        setContent(raiz);

        int i = 0;
        for (Node n : raiz.getChildren()) {
            Tema.entrar(n, 80 * i++);
        }
    }

    private Node blocoFoto() {
        Button alterar = Tema.botao("Alterar foto", "botao-primario", "fas-camera");
        alterar.setOnAction(e -> escolherFoto());
        removerFoto.setOnAction(e -> tirarFoto());
        statusFoto.setWrapText(true);
        statusFoto.setMaxWidth(TAMANHO_FOTO + 40);

        desenharAvatar();
        alterar.setPrefWidth(LARGURA_BOTAO);
        removerFoto.setPrefWidth(LARGURA_BOTAO);
        alterar.setMaxWidth(Double.MAX_VALUE);
        removerFoto.setMaxWidth(Double.MAX_VALUE);
        VBox caixa = new VBox(10, avatar, alterar, removerFoto, statusFoto);
        caixa.setAlignment(Pos.TOP_CENTER);
        return caixa;
    }

    private void desenharAvatar() {
        avatar.getChildren().clear();
        avatar.setPrefSize(TAMANHO_FOTO, TAMANHO_FOTO);
        avatar.setMaxSize(TAMANHO_FOTO, TAMANHO_FOTO);

        String url = usuario.getPerfil() == null ? null : usuario.getPerfil().getFotoDePerfil();
        Image img = null;
        if (url != null && !url.isBlank()) {
            img = new Image(url, TAMANHO_FOTO * 2, TAMANHO_FOTO * 2, false, true);
            if (img.isError()) {
                img = null;
            }
        }

        if (img != null) {
            ImageView v = new ImageView(img);
            v.setFitWidth(TAMANHO_FOTO);
            v.setFitHeight(TAMANHO_FOTO);
            v.setPreserveRatio(false);
            v.setClip(new Circle(TAMANHO_FOTO / 2, TAMANHO_FOTO / 2, TAMANHO_FOTO / 2));
            avatar.getChildren().add(v);
        } else {
            Circle fundo = new Circle(TAMANHO_FOTO / 2);
            fundo.getStyleClass().add("avatar-fundo");
            Label iniciais = new Label(iniciais(usuario.getNome()));
            iniciais.getStyleClass().add("avatar-iniciais");
            avatar.getChildren().addAll(fundo, iniciais);
        }
        removerFoto.setDisable(img == null);
    }

    private void escolherFoto() {
        FileChooser escolha = new FileChooser();
        escolha.setTitle("Escolha sua foto de perfil");
        escolha.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagens",
                FotoService.EXTENSOES.stream().map(e -> "*." + e).toList()));
        File arquivo = escolha.showOpenDialog(getScene().getWindow());
        if (arquivo == null) {
            return;
        }
        try {
            String url = fotos.salvar(arquivo, usuario.getId());
            garantirPerfil().setFotoDePerfil(url);
            aoAlterar.run();
            desenharAvatar();
            aviso(statusFoto, "Foto atualizada.", true);
        } catch (DadosInvalidosException ex) {
            aviso(statusFoto, ex.getMessage(), false);
        }
    }

    private void tirarFoto() {
        try {
            fotos.remover(usuario.getId());
            garantirPerfil().setFotoDePerfil(null);
            aoAlterar.run();
            desenharAvatar();
            aviso(statusFoto, "Foto removida.", true);
        } catch (IOException ex) {
            aviso(statusFoto, "Não foi possível remover a foto.", false);
        }
    }

    private void preencherDados() {
        dados.setHgap(24);
        dados.setVgap(14);
        linha("Nome", usuario.getNome());
        linha("E-mail", usuario.getEmail());
        linha("Telefone", usuario.getTelefone());

        if (usuario instanceof Jovem j) {
            linha("Data de nascimento", j.getDataNascimento() == null ? null : j.getDataNascimento().format(DATA));
            linha("Endereço", j.getEndereco());
            linha("Situação", j.getSituacao());
            linha("Responsável", j.getResponsavel() == null ? null : j.getResponsavel().getNome());
            linha("Grupo", j.getGrupo() == null ? null : j.getGrupo().getNome());
            linha("Presenças registradas", String.valueOf(j.getPresencas() == null ? 0 : j.getPresencas().size()));
            linha("Participações em eventos",
                    String.valueOf(j.getParticipacoes() == null ? 0 : j.getParticipacoes().size()));
        } else if (usuario instanceof Responsavel r) {
            linha("Parentesco", r.getParentesco());
            linha("Jovens sob responsabilidade", r.getJovens() == null || r.getJovens().isEmpty() ? null
                    : String.join(", ", r.getJovens().stream().map(Jovem::getNome).toList()));
        } else if (usuario instanceof Coordenador c) {
            linha("Grupos", c.getGrupos() == null || c.getGrupos().isEmpty() ? null
                    : String.join(", ", c.getGrupos().stream().map(g -> g.getNome()).toList()));
            linha("Encontros organizados", String.valueOf(c.getEncontros() == null ? 0 : c.getEncontros().size()));
        }
    }

    private Node blocoSobreMim() {
        Perfil p = usuario.getPerfil();
        biografia.setText(p == null || p.getBiografia() == null ? "" : p.getBiografia());
        biografia.setPromptText("Conte um pouco sobre você...");
        biografia.setWrapText(true);
        biografia.setPrefRowCount(4);
        localizacao.setText(p == null || p.getLocalizacao() == null ? "" : p.getLocalizacao());
        localizacao.setPromptText("Cidade - UF");

        Button salvar = Tema.botao("Salvar alterações", "botao-primario", "fas-save");
        salvar.setOnAction(e -> salvarSobreMim());
        statusDados.setWrapText(true);
        HBox acoes = new HBox(14, salvar, statusDados);
        acoes.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(statusDados, Priority.ALWAYS);

        VBox card = new VBox(8, titulo("Sobre mim"), Tema.rotulo("Biografia"), biografia,
                Tema.rotulo("Localização"), localizacao, acoes);
        VBox.setMargin(acoes, new Insets(10, 0, 0, 0));
        card.getStyleClass().add("card");
        return card;
    }

    private void salvarSobreMim() {
        String bio = biografia.getText().trim();
        if (bio.length() > 300) {
            aviso(statusDados, "A biografia deve ter no máximo 300 caracteres.", false);
            return;
        }
        Perfil p = garantirPerfil();
        p.setBiografia(bio);
        p.setLocalizacao(localizacao.getText().trim());
        aoAlterar.run();
        aviso(statusDados, "Perfil atualizado.", true);
    }

    private Perfil garantirPerfil() {
        if (usuario.getPerfil() == null) {
            usuario.setPerfil(new Perfil(null, null, null,
                    usuario instanceof Jovem j ? j.getDataNascimento() : null));
        }
        return usuario.getPerfil();
    }

    private static Label titulo(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("secao-titulo");
        return l;
    }

    private static void aviso(Label alvo, String texto, boolean ok) {
        alvo.getStyleClass().removeAll("status-ok", "status-erro");
        alvo.getStyleClass().add(ok ? "status-ok" : "status-erro");
        alvo.setText(texto);
    }

    private static String iniciais(String nome) {
        if (nome == null || nome.isBlank()) {
            return "?";
        }
        String[] partes = nome.trim().split("\\s+");
        String primeira = partes[0].substring(0, 1);
        String ultima = partes.length > 1 ? partes[partes.length - 1].substring(0, 1) : "";
        return (primeira + ultima).toUpperCase();
    }

    private static String tipoDe(Usuario u) {
        if (u instanceof Jovem) {
            return "Jovem";
        }
        if (u instanceof Responsavel) {
            return "Responsável";
        }
        if (u instanceof Coordenador) {
            return "Coordenador";
        }
        return "Usuário";
    }

    private void linha(String rotulo, String valor) {
        Label v = new Label(valor == null || valor.isBlank() ? "—" : valor);
        v.setWrapText(true);
        dados.add(Tema.rotulo(rotulo), 0, linha);
        dados.add(v, 1, linha++);
    }
}
