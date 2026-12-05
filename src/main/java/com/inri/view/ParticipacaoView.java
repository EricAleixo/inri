package com.inri.view;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.inri.exceptions.DadosInvalidosException;
import com.inri.exceptions.RegistroJaExistenteException;
import com.inri.exceptions.RegistroNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoEventoI;
import com.inri.interfaces.SistemaGerenciamentoJovemI;
import com.inri.interfaces.SistemaGerenciamentoParticipacaoI;
import com.inri.model.Evento;
import com.inri.model.Jovem;
import com.inri.model.Participacao;

import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;

public class ParticipacaoView extends CrudView<Participacao> {

    private final SistemaGerenciamentoParticipacaoI sistema;
    private final SistemaGerenciamentoEventoI eventos;
    private final SistemaGerenciamentoJovemI jovens;

    private final ComboBox<Evento> evento = new ComboBox<>();
    private final ComboBox<Jovem> jovem = new ComboBox<>();
    private final DatePicker dataInscricao = new DatePicker();
    private final ComboBox<String> status = new ComboBox<>(
            FXCollections.observableArrayList("Inscrito", "Confirmado", "Cancelado"));

    public ParticipacaoView(SistemaGerenciamentoParticipacaoI sistema, SistemaGerenciamentoEventoI eventos,
                        SistemaGerenciamentoJovemI jovens) {
        super("Participações", "Inscrições dos jovens nos eventos");
        this.sistema = sistema;
        this.eventos = eventos;
        this.jovens = jovens;
        montar();
    }

    @Override
    protected List<TableColumn<Participacao, ?>> colunas() {
        return List.of(
                Tema.coluna("Jovem", 180, p -> p.getJovem().getNome()),
                Tema.coluna("Evento", 200, p -> p.getEvento().getNome()),
                Tema.coluna("Data de inscrição", 130, Participacao::getDataInscricao),
                Tema.coluna("Status", 100, Participacao::getStatus));
    }

    @Override
    protected void camposDoFormulario() {
        dataInscricao.setMaxWidth(Double.MAX_VALUE);
        status.setMaxWidth(Double.MAX_VALUE);
        evento.setMaxWidth(Double.MAX_VALUE);
        jovem.setMaxWidth(Double.MAX_VALUE);
        Tema.exibir(evento, e -> e.getNome() + " (" + e.getData() + ")");
        Tema.exibir(jovem, Jovem::getNome);
        evento.setOnShowing(e -> Tema.atualizarItens(evento, eventos.listarTodos()));
        jovem.setOnShowing(e -> Tema.atualizarItens(jovem, jovens.listarTodos()));
        Tema.atualizarItens(evento, eventos.listarTodos());
        Tema.atualizarItens(jovem, jovens.listarTodos());
        dataInscricao.setValue(LocalDate.now());
        status.getSelectionModel().selectFirst();

        adicionarCampo("Evento", evento);
        adicionarCampo("Jovem", jovem);
        adicionarCampo("Data de inscrição", dataInscricao);
        adicionarCampo("Status", status);
    }

    @Override
    protected Node filtros() {
        return barraBusca("Jovem", "Evento", "Status", "ID");
    }

    @Override
    protected void recarregar() {
        itens.setAll(sistema.listarTodos());
    }

    @Override
    protected void preencher(Participacao p) {
        Tema.atualizarItens(evento, eventos.listarTodos());
        Tema.atualizarItens(jovem, jovens.listarTodos());
        evento.setValue(p.getEvento());
        jovem.setValue(p.getJovem());
        evento.setDisable(true);
        jovem.setDisable(true);
        dataInscricao.setValue(p.getDataInscricao());
        status.setValue(p.getStatus());
    }

    @Override
    protected void limpar() {
        evento.setDisable(false);
        jovem.setDisable(false);
        evento.setValue(null);
        jovem.setValue(null);
        dataInscricao.setValue(LocalDate.now());
        status.getSelectionModel().selectFirst();
    }

    @Override
    protected void buscar() {
        String texto = textoBusca.getText().trim();
        if (texto.isEmpty()) {
            recarregar();
            return;
        }
        try {
            String t = texto.toLowerCase();
            switch (criterioBusca.getValue()) {
                case "Jovem" -> itens.setAll(sistema.listarTodos().stream()
                        .filter(p -> p.getJovem().getNome().toLowerCase().contains(t)).toList());
                case "Evento" -> itens.setAll(sistema.listarTodos().stream()
                        .filter(p -> p.getEvento().getNome().toLowerCase().contains(t)).toList());
                case "Status" -> itens.setAll(sistema.listarPorStatus(texto));
                default -> itens.setAll(sistema.procurar(texto));
            }
            sucesso(itens.size() + " participação(ões) encontrada(s).");
        } catch (RegistroNaoEncontradoException e) {
            itens.clear();
            erro(e.getMessage());
        }
    }

    @Override
    protected void salvar() {
        try {
            Participacao atual = selecionado();
            if (atual == null && (evento.getValue() == null || jovem.getValue() == null)) {
                throw new DadosInvalidosException("Escolha o evento e o jovem.");
            }
            if (dataInscricao.getValue() == null) {
                throw new DadosInvalidosException("Informe a data da inscrição.");
            }
            if (status.getValue() == null) {
                throw new DadosInvalidosException("Escolha o status.");
            }
            if (atual == null) {
                sistema.cadastrar(new Participacao(UUID.randomUUID().toString().substring(0, 8), dataInscricao.getValue(),
                        status.getValue(), jovem.getValue(), evento.getValue()));
                sucesso("Inscrição registrada.");
            } else {
                sistema.atualizar(atual.getId(), new Participacao(atual.getId(), dataInscricao.getValue(),
                        status.getValue(), atual.getJovem(), atual.getEvento()));
                sucesso("Participação atualizada.");
            }
            recarregar();
            novoSemMensagem();
        } catch (DadosInvalidosException | RegistroJaExistenteException | RegistroNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }

    @Override
    protected void excluir() {
        Participacao atual = selecionado();
        if (atual == null) {
            erro("Selecione uma participação na tabela para excluir.");
            return;
        }
        if (!confirmar("Excluir a participação de " + atual.getJovem().getNome() + "?")) {
            return;
        }
        try {
            sistema.remover(atual.getId());
            recarregar();
            novoSemMensagem();
            sucesso("Participação excluída.");
        } catch (RegistroNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }
}
