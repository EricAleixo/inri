package com.inri.view;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.inri.exceptions.DadosInvalidosException;
import com.inri.exceptions.EmailJaCadastradoException;
import com.inri.exceptions.UsuarioJaExistenteException;
import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoJovemI;
import com.inri.interfaces.SistemaGerenciamentoResponsavelI;
import com.inri.model.Jovem;
import com.inri.model.Responsavel;
import com.inri.service.CadastroService;
import com.inri.service.SenhaHash;
import com.inri.validator.DataNascimentoValidator;
import com.inri.validator.EmailValidator;
import com.inri.validator.NomeValidator;
import com.inri.validator.TelefoneValidator;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class JovemView extends CrudView<Jovem> {

    private final SistemaGerenciamentoJovemI sistema;
    private final SistemaGerenciamentoResponsavelI responsaveis;
    private final CadastroService cadastro;

    private final TextField nome = new TextField();
    private final DatePicker nascimento = new DatePicker();
    private final TextField telefone = new TextField();
    private final TextField email = new TextField();
    private final PasswordField senha = new PasswordField();
    private final TextField endereco = new TextField();
    private final ComboBox<String> situacao = new ComboBox<>(
            FXCollections.observableArrayList("Ativo", "Inativo", "Afastado"));
    private final ComboBox<Responsavel> responsavel = new ComboBox<>();

    private final ComboBox<String> filtroSituacao = new ComboBox<>(
            FXCollections.observableArrayList("Todas", "Ativo", "Inativo", "Afastado"));
    private final Spinner<Integer> idadeMin = campoIdade(0);
    private final Spinner<Integer> idadeMax = campoIdade(120);

    public JovemView(SistemaGerenciamentoJovemI sistema, SistemaGerenciamentoResponsavelI responsaveis,
                     CadastroService cadastro) {
        super("Jovens", "Cadastro e acompanhamento dos jovens do grupo");
        this.sistema = sistema;
        this.responsaveis = responsaveis;
        this.cadastro = cadastro;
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
        responsavel.setMaxWidth(Double.MAX_VALUE);
        responsavel.setPromptText("Sem responsável");
        responsavel.setConverter(new StringConverter<>() {
            @Override
            public String toString(Responsavel r) {
                return r == null ? "" : r.getNome() + " (" + r.getParentesco() + ")";
            }

            @Override
            public Responsavel fromString(String texto) {
                return null;
            }
        });
        responsavel.setOnShowing(e -> carregarResponsaveis());
        senha.setPromptText("Em branco = manter a atual");
        situacao.getSelectionModel().selectFirst();
        carregarResponsaveis();

        adicionarCampo("Nome", nome);
        adicionarCampo("Data de nascimento", nascimento);
        adicionarCampo("Telefone", telefone);
        adicionarCampo("E-mail", email);
        adicionarCampo("Senha", senha);
        adicionarCampo("Endereço", endereco);
        adicionarCampo("Situação", situacao);
        adicionarCampo("Responsável", responsavel);
    }

    private void carregarResponsaveis() {
        Responsavel atual = responsavel.getValue();
        responsavel.getItems().setAll(responsaveis.listarTodos());
        responsavel.setValue(atual != null && responsavel.getItems().contains(atual) ? atual : null);
    }

    @Override
    protected Node filtros() {
        filtroSituacao.getSelectionModel().selectFirst();

        // A idade máxima nunca fica abaixo da mínima (e vice-versa).
        idadeMin.valueProperty().addListener((o, antes, novo) -> {
            if (novo != null && idadeMax.getValue() != null && novo > idadeMax.getValue()) {
                idadeMax.getValueFactory().setValue(novo);
            }
        });
        idadeMax.valueProperty().addListener((o, antes, novo) -> {
            if (novo != null && idadeMin.getValue() != null && novo < idadeMin.getValue()) {
                idadeMin.getValueFactory().setValue(novo);
            }
        });

        Button filtrar = Tema.botao("Filtrar", "botao-secundario");
        filtrar.setOnAction(e -> filtrar());

        HBox filtro = new HBox(8, Tema.rotulo("Situação"), filtroSituacao,
                Tema.rotulo("Idade de"), idadeMin, Tema.rotulo("até"), idadeMax, Tema.rotulo("anos"), filtrar);
        filtro.setAlignment(Pos.CENTER_LEFT);
        return new VBox(10, barraBusca("Nome", "Telefone", "E-mail", "ID"), filtro);
    }

    /** Spinner de idade: largo, editável e que confirma o valor digitado ao sair do campo. */
    private static Spinner<Integer> campoIdade(int inicial) {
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

    @Override
    protected void recarregar() {
        itens.setAll(sistema.listarTodos());
    }

    @Override
    protected void preencher(Jovem j) {
        nome.setText(j.getNome());
        nascimento.setValue(j.getDataNascimento());
        telefone.setText(j.getTelefone());
        email.setText(j.getEmail());
        senha.clear();
        endereco.setText(j.getEndereco());
        situacao.setValue(j.getSituacao());
        carregarResponsaveis();
        responsavel.setValue(j.getResponsavel());
    }

    @Override
    protected void limpar() {
        nome.clear();
        nascimento.setValue(null);
        telefone.clear();
        email.clear();
        senha.clear();
        endereco.clear();
        situacao.getSelectionModel().selectFirst();
        responsavel.setValue(null);
    }

    @Override
    protected void buscar() {
        String texto = textoBusca.getText().trim();
        if (texto.isEmpty()) {
            recarregar();
            return;
        }
        try {
            Jovem achado = switch (criterioBusca.getValue()) {
                case "Nome" -> sistema.procurarPorNome(texto);
                case "Telefone" -> sistema.procurarPorTelefone(TelefoneValidator.normalizar(texto));
                case "E-mail" -> sistema.procurarPorEmail(texto);
                default -> sistema.procurar(texto);
            };
            itens.setAll(achado);
            sucesso("1 jovem encontrado.");
        } catch (UsuarioNaoEncontradoException e) {
            itens.clear();
            erro(e.getMessage());
        }
    }

    private void filtrar() {
        List<Jovem> resultado = new ArrayList<>(sistema.listarPorFaixaEtaria(idadeMin.getValue(), idadeMax.getValue()));
        String sit = filtroSituacao.getValue();
        if (sit != null && !sit.equals("Todas")) {
            resultado.retainAll(sistema.listarPorSituacao(sit));
        }
        itens.setAll(resultado);
        sucesso(resultado.size() + " jovem(ns) no filtro.");
    }

    @Override
    protected void salvar() {
        try {
            Jovem atual = selecionado();
            cadastro.validarDadosBasicos(nome.getText(), email.getText(), telefone.getText(),
                    senha.getText(), atual == null);
            if (!DataNascimentoValidator.validar(nascimento.getValue())) {
                throw new DadosInvalidosException("Data de nascimento inválida.");
            }
            if (situacao.getValue() == null) {
                throw new DadosInvalidosException("Escolha a situação do jovem.");
            }

            String nomeOk = NomeValidator.normalizar(nome.getText());
            String emailOk = EmailValidator.normalizar(email.getText());
            String telOk = TelefoneValidator.normalizar(telefone.getText());
            String senhaOk = senha.getText().isEmpty() ? null : SenhaHash.gerar(senha.getText());
            cadastro.verificarEmailLivre(emailOk, atual == null ? null : atual.getId());

            if (atual == null) {
                Jovem novo = new Jovem(UUID.randomUUID().toString().substring(0, 8), nomeOk, emailOk, telOk,
                        senhaOk, null, nascimento.getValue(), endereco.getText().trim(), situacao.getValue(),
                        responsavel.getValue(), null, new ArrayList<>(), new ArrayList<>());
                sistema.cadastrar(novo);
                sucesso("Jovem cadastrado.");
            } else {
                Jovem dados = new Jovem(atual.getId(), nomeOk, emailOk, telOk, senhaOk, null,
                        nascimento.getValue(), endereco.getText().trim(), situacao.getValue(),
                        responsavel.getValue(), null, null, null);
                sistema.atualizar(atual.getId(), dados);
                sucesso("Jovem atualizado.");
            }
            recarregar();
            novoSemMensagem();
        } catch (DadosInvalidosException | EmailJaCadastradoException
                 | UsuarioJaExistenteException | UsuarioNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }

    @Override
    protected void excluir() {
        Jovem atual = selecionado();
        if (atual == null) {
            erro("Selecione um jovem na tabela para excluir.");
            return;
        }
        if (!confirmar("Excluir o jovem " + atual.getNome() + "?")) {
            return;
        }
        try {
            sistema.remover(atual.getId());
            recarregar();
            novoSemMensagem();
            sucesso("Jovem excluído.");
        } catch (UsuarioNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }
}
