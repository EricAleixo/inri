package com.inri.view;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.inri.exceptions.DadosInvalidosException;
import com.inri.exceptions.EmailJaCadastradoException;
import com.inri.exceptions.UsuarioJaExistenteException;
import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoCoordenadorI;
import com.inri.model.Coordenador;
import com.inri.service.CadastroService;
import com.inri.service.SenhaHash;
import com.inri.validator.EmailValidator;
import com.inri.validator.NomeValidator;
import com.inri.validator.TelefoneValidator;

import javafx.scene.Node;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;

public class CoordenadorView extends CrudView<Coordenador> {

    private final SistemaGerenciamentoCoordenadorI sistema;
    private final CadastroService cadastro;
    private final String idLogado;

    private final TextField nome = new TextField();
    private final TextField telefone = new TextField();
    private final TextField email = new TextField();
    private final PasswordField senha = new PasswordField();

    public CoordenadorView(SistemaGerenciamentoCoordenadorI sistema, CadastroService cadastro, String idLogado) {
        super("Coordenadores", "Quem organiza os grupos, encontros e eventos");
        this.sistema = sistema;
        this.cadastro = cadastro;
        this.idLogado = idLogado;
        montar();
    }

    @Override
    protected List<TableColumn<Coordenador, ?>> colunas() {
        return List.of(
                Tema.coluna("Nome", 240, Coordenador::getNome),
                Tema.coluna("Telefone", 140, Coordenador::getTelefone),
                Tema.coluna("E-mail", 220, Coordenador::getEmail));
    }

    @Override
    protected void camposDoFormulario() {
        senha.setPromptText("Em branco = manter a atual");
        adicionarCampo("Nome", nome);
        adicionarCampo("Telefone", telefone);
        adicionarCampo("E-mail", email);
        adicionarCampo("Senha", senha);
    }

    @Override
    protected Node filtros() {
        return barraBusca("Nome", "Telefone", "E-mail", "ID");
    }

    @Override
    protected void recarregar() {
        itens.setAll(sistema.listarTodos());
    }

    @Override
    protected void preencher(Coordenador c) {
        nome.setText(c.getNome());
        telefone.setText(c.getTelefone());
        email.setText(c.getEmail());
        senha.clear();
    }

    @Override
    protected void limpar() {
        nome.clear();
        telefone.clear();
        email.clear();
        senha.clear();
    }

    @Override
    protected void buscar() {
        String texto = textoBusca.getText().trim();
        if (texto.isEmpty()) {
            recarregar();
            return;
        }
        try {
            Coordenador achado = switch (criterioBusca.getValue()) {
                case "Nome" -> sistema.procurarPorNome(texto);
                case "Telefone" -> sistema.procurarPorTelefone(TelefoneValidator.normalizar(texto));
                case "E-mail" -> sistema.procurarPorEmail(texto);
                default -> sistema.procurar(texto);
            };
            itens.setAll(achado);
            sucesso("1 coordenador encontrado.");
        } catch (UsuarioNaoEncontradoException e) {
            itens.clear();
            erro(e.getMessage());
        }
    }

    @Override
    protected void salvar() {
        try {
            Coordenador atual = selecionado();
            cadastro.validarDadosBasicos(nome.getText(), email.getText(), telefone.getText(),
                    senha.getText(), atual == null);
            String nomeOk = NomeValidator.normalizar(nome.getText());
            String emailOk = EmailValidator.normalizar(email.getText());
            String telOk = TelefoneValidator.normalizar(telefone.getText());
            String senhaOk = senha.getText().isEmpty() ? null : SenhaHash.gerar(senha.getText());
            cadastro.verificarEmailLivre(emailOk, atual == null ? null : atual.getId());

            if (atual == null) {
                sistema.cadastrar(new Coordenador(UUID.randomUUID().toString().substring(0, 8), nomeOk, emailOk,
                        telOk, senhaOk, null, new ArrayList<>(), new ArrayList<>()));
                sucesso("Coordenador cadastrado.");
            } else {
                sistema.atualizar(atual.getId(), new Coordenador(atual.getId(), nomeOk, emailOk, telOk, senhaOk,
                        null, null, null));
                sucesso("Coordenador atualizado.");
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
        Coordenador atual = selecionado();
        if (atual == null) {
            erro("Selecione um coordenador na tabela para excluir.");
            return;
        }
        if (atual.getId().equals(idLogado)) {
            erro("Você não pode excluir a própria conta enquanto está logado.");
            return;
        }
        if (!confirmar("Excluir o coordenador " + atual.getNome() + "?")) {
            return;
        }
        try {
            sistema.remover(atual.getId());
            recarregar();
            novoSemMensagem();
            sucesso("Coordenador excluído.");
        } catch (UsuarioNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }
}
