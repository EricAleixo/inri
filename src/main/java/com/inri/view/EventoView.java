package com.inri.view;

import java.util.List;
import java.util.UUID;

import com.inri.exceptions.DadosInvalidosException;
import com.inri.exceptions.RegistroJaExistenteException;
import com.inri.exceptions.RegistroNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoEventoI;
import com.inri.model.Evento;

import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class EventoView extends CrudView<Evento> {

    private final SistemaGerenciamentoEventoI sistema;

    private final TextField nome = new TextField();
    private final TextArea descricao = new TextArea();
    private final DatePicker data = new DatePicker();
    private final TextField local = new TextField();
    private final ComboBox<String> tipo = new ComboBox<>(
            FXCollections.observableArrayList("Retiro", "Missa", "Oração", "Social", "Formação"));

    public EventoView(SistemaGerenciamentoEventoI sistema) {
        super("Eventos", "Criação, edição e cancelamento de eventos");
        this.sistema = sistema;
        montar();
    }

    @Override
    protected List<TableColumn<Evento, ?>> colunas() {
        return List.of(
                Tema.coluna("Nome", 200, Evento::getNome),
                Tema.coluna("Tipo", 100, Evento::getTipo),
                Tema.coluna("Data", 100, Evento::getData),
                Tema.coluna("Local", 160, Evento::getLocal),
                Tema.coluna("Inscritos", 80, e -> e.getParticipacoes() == null ? 0 : e.getParticipacoes().size()));
    }

    @Override
    protected void camposDoFormulario() {
        descricao.setPrefRowCount(3);
        descricao.setWrapText(true);
        data.setMaxWidth(Double.MAX_VALUE);
        tipo.setMaxWidth(Double.MAX_VALUE);
        adicionarCampo("Nome", nome);
        adicionarCampo("Tipo", tipo);
        adicionarCampo("Data", data);
        adicionarCampo("Local", local);
        adicionarCampo("Descrição", descricao);
    }

    @Override
    protected Node filtros() {
        return barraBusca("Nome", "Tipo", "Local", "ID");
    }

    @Override
    protected void recarregar() {
        itens.setAll(sistema.listarTodos());
    }

    @Override
    protected void preencher(Evento e) {
        nome.setText(e.getNome());
        tipo.setValue(e.getTipo());
        data.setValue(e.getData());
        local.setText(e.getLocal());
        descricao.setText(e.getDescricao());
    }

    @Override
    protected void limpar() {
        nome.clear();
        tipo.setValue(null);
        data.setValue(null);
        local.clear();
        descricao.clear();
    }

    @Override
    protected void buscar() {
        String texto = textoBusca.getText().trim();
        if (texto.isEmpty()) {
            recarregar();
            return;
        }
        try {
            switch (criterioBusca.getValue()) {
                case "Nome" -> itens.setAll(sistema.procurarPorNome(texto));
                case "Tipo" -> itens.setAll(sistema.listarPorTipo(texto));
                case "Local" -> itens.setAll(sistema.procurarPorLocal(texto));
                default -> itens.setAll(sistema.procurar(texto));
            }
            sucesso(itens.size() + " evento(s) encontrado(s).");
        } catch (RegistroNaoEncontradoException e) {
            itens.clear();
            erro(e.getMessage());
        }
    }

    @Override
    protected void salvar() {
        try {
            if (nome.getText().trim().length() < 2) {
                throw new DadosInvalidosException("Informe o nome do evento.");
            }
            if (tipo.getValue() == null) {
                throw new DadosInvalidosException("Escolha o tipo do evento.");
            }
            if (data.getValue() == null) {
                throw new DadosInvalidosException("Informe a data do evento.");
            }
            if (local.getText().trim().isEmpty()) {
                throw new DadosInvalidosException("Informe o local do evento.");
            }
            Evento atual = selecionado();
            String id = atual == null ? UUID.randomUUID().toString().substring(0, 8) : atual.getId();
            Evento dados = new Evento(id, nome.getText().trim(), descricao.getText().trim(), data.getValue(),
                    local.getText().trim(), tipo.getValue(), null);
            if (atual == null) {
                sistema.cadastrar(dados);
                sucesso("Evento criado.");
            } else {
                sistema.atualizar(id, dados);
                sucesso("Evento atualizado.");
            }
            recarregar();
            novoSemMensagem();
        } catch (DadosInvalidosException | RegistroJaExistenteException | RegistroNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }

    @Override
    protected void excluir() {
        Evento atual = selecionado();
        if (atual == null) {
            erro("Selecione um evento na tabela para excluir.");
            return;
        }
        int inscritos = atual.getParticipacoes() == null ? 0 : atual.getParticipacoes().size();
        String aviso = inscritos > 0 ? "\n" + inscritos + " inscrição(ões) também serão excluídas." : "";
        if (!confirmar("Excluir o evento \"" + atual.getNome() + "\"?" + aviso)) {
            return;
        }
        try {
            sistema.remover(atual.getId());
            recarregar();
            novoSemMensagem();
            sucesso("Evento excluído.");
        } catch (RegistroNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }
}
