package com.inri.view;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.inri.exceptions.DadosInvalidosException;
import com.inri.exceptions.EmailJaCadastradoException;
import com.inri.exceptions.UsuarioJaExistenteException;
import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoResponsavelI;
import com.inri.model.Responsavel;
import com.inri.service.CadastroService;
import com.inri.service.SenhaHash;
import com.inri.validator.EmailValidator;
import com.inri.validator.NomeValidator;
import com.inri.validator.TelefoneValidator;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ResponsavelView extends CrudView<Responsavel> {

    private final SistemaGerenciamentoResponsavelI sistema;
    private final CadastroService cadastro;

    private final TextField nome = new TextField();
    private final TextField telefone = new TextField();
    private final TextField email = new TextField();
    private final PasswordField senha = new PasswordField();
    private final ComboBox<String> parentesco = new ComboBox<>(
            FXCollections.observableArrayList("Pai", "Mãe", "Avô/Avó", "Tio/Tia", "Outro"));
    private final ComboBox<String> filtroParentesco = new ComboBox<>(
            FXCollections.observableArrayList("Todos", "Pai", "Mãe", "Avô/Avó", "Tio/Tia", "Outro"));

    public ResponsavelView(SistemaGerenciamentoResponsavelI sistema, CadastroService cadastro) {
        super("Responsáveis", "Responsáveis vinculados aos jovens");
        this.sistema = sistema;
        this.cadastro = cadastro;
        montar();
    }

    @Override
    protected List<TableColumn<Responsavel, ?>> colunas() {
        return List.of(
                Tema.coluna("Nome", 220, Responsavel::getNome),
                Tema.coluna("Telefone", 130, Responsavel::getTelefone),
                Tema.coluna("E-mail", 180, Responsavel::getEmail),
                Tema.coluna("Parentesco", 110, Responsavel::getParentesco));
    }

    @Override
    protected void camposDoFormulario() {
        parentesco.setMaxWidth(Double.MAX_VALUE);
        senha.setPromptText("Em branco = manter a atual");
        adicionarCampo("Nome", nome);
        adicionarCampo("Telefone", telefone);
        adicionarCampo("E-mail", email);
        adicionarCampo("Senha", senha);
        adicionarCampo("Parentesco", parentesco);
    }

    @Override
    protected Node filtros() {
        filtroParentesco.getSelectionModel().selectFirst();
        Button filtrar = Tema.botao("Filtrar", "botao-secundario");
        filtrar.setOnAction(e -> {
            String p = filtroParentesco.getValue();
            if (p == null || p.equals("Todos")) {
                recarregar();
            } else {
                itens.setAll(sistema.listarPorParentesco(p));
                sucesso(itens.size() + " responsável(is) no filtro.");
            }
        });
        HBox filtro = new HBox(8, Tema.rotulo("Parentesco"), filtroParentesco, filtrar);
        filtro.setAlignment(Pos.CENTER_LEFT);
        return new VBox(10, barraBusca("Nome", "Telefone", "E-mail", "ID"), filtro);
    }

    @Override
    protected void recarregar() {
        itens.setAll(sistema.listarTodos());
    }

    @Override
    protected void preencher(Responsavel r) {
        nome.setText(r.getNome());
        telefone.setText(r.getTelefone());
        email.setText(r.getEmail());
        senha.clear();
        parentesco.setValue(r.getParentesco());
    }

    @Override
    protected void limpar() {
        nome.clear();
        telefone.clear();
        email.clear();
        senha.clear();
        parentesco.setValue(null);
    }

    @Override
    protected void buscar() {
        String texto = textoBusca.getText().trim();
        if (texto.isEmpty()) {
            recarregar();
            return;
        }
        try {
            Responsavel achado = switch (criterioBusca.getValue()) {
                case "Nome" -> sistema.procurarPorNome(texto);
                case "Telefone" -> sistema.procurarPorTelefone(TelefoneValidator.normalizar(texto));
                case "E-mail" -> sistema.procurarPorEmail(texto);
                default -> sistema.procurar(texto);
            };
            itens.setAll(achado);
            sucesso("1 responsável encontrado.");
        } catch (UsuarioNaoEncontradoException e) {
            itens.clear();
            erro(e.getMessage());
        }
    }

    @Override
    protected void salvar() {
        try {
            Responsavel atual = selecionado();
            cadastro.validarDadosBasicos(nome.getText(), email.getText(), telefone.getText(),
                    senha.getText(), atual == null);
            if (parentesco.getValue() == null) {
                throw new DadosInvalidosException("Escolha o parentesco.");
            }
            String nomeOk = NomeValidator.normalizar(nome.getText());
            String emailOk = EmailValidator.normalizar(email.getText());
            String telOk = TelefoneValidator.normalizar(telefone.getText());
            String senhaOk = senha.getText().isEmpty() ? null : SenhaHash.gerar(senha.getText());
            cadastro.verificarEmailLivre(emailOk, atual == null ? null : atual.getId());

            if (atual == null) {
                sistema.cadastrar(new Responsavel(UUID.randomUUID().toString().substring(0, 8), nomeOk, emailOk,
                        telOk, senhaOk, null, parentesco.getValue(), new ArrayList<>()));
                sucesso("Responsável cadastrado.");
            } else {
                sistema.atualizar(atual.getId(), new Responsavel(atual.getId(), nomeOk, emailOk, telOk, senhaOk,
                        null, parentesco.getValue(), null));
                sucesso("Responsável atualizado.");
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
        Responsavel atual = selecionado();
        if (atual == null) {
            erro("Selecione um responsável na tabela para excluir.");
            return;
        }
        int filhos = atual.getJovens() == null ? 0 : atual.getJovens().size();
        String aviso = filhos > 0 ? "\n" + filhos + " jovem(ns) ficarão sem responsável." : "";
        if (!confirmar("Excluir o responsável " + atual.getNome() + "?" + aviso)) {
            return;
        }
        try {
            sistema.remover(atual.getId());
            recarregar();
            novoSemMensagem();
            sucesso("Responsável excluído.");
        } catch (UsuarioNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }
}
