package com.inri.view;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.inri.exceptions.DadosInvalidosException;
import com.inri.exceptions.RegistroJaExistenteException;
import com.inri.exceptions.RegistroNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoEncontroI;
import com.inri.interfaces.SistemaGerenciamentoJovemI;
import com.inri.interfaces.SistemaGerenciamentoPresencaI;
import com.inri.model.Encontro;
import com.inri.model.Jovem;
import com.inri.model.Presenca;

import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;

public class PresencaView extends CrudView<Presenca> {

    private final SistemaGerenciamentoPresencaI sistema;
    private final SistemaGerenciamentoEncontroI encontros;
    private final SistemaGerenciamentoJovemI jovens;

    private final ComboBox<Encontro> encontro = new ComboBox<>();
    private final ComboBox<Jovem> jovem = new ComboBox<>();
    private final DatePicker dataRegistro = new DatePicker();
    private final ComboBox<String> status = new ComboBox<>(
            FXCollections.observableArrayList("Presente", "Ausente", "Justificado"));

    public PresencaView(SistemaGerenciamentoPresencaI sistema, SistemaGerenciamentoEncontroI encontros,
                        SistemaGerenciamentoJovemI jovens) {
        super("Presenças", "Registro de presença dos jovens nos encontros");
        this.sistema = sistema;
        this.encontros = encontros;
        this.jovens = jovens;
        montar();
    }

    @Override
    protected List<TableColumn<Presenca, ?>> colunas() {
        return List.of(
                Tema.coluna("Jovem", 180, p -> p.getJovem().getNome()),
                Tema.coluna("Encontro", 200, p -> p.getEncontro().getTema()),
                Tema.coluna("Data do registro", 130, Presenca::getDataRegistro),
                Tema.coluna("Status", 100, Presenca::getStatus));
    }

    @Override
    protected void camposDoFormulario() {
        dataRegistro.setMaxWidth(Double.MAX_VALUE);
        status.setMaxWidth(Double.MAX_VALUE);
        encontro.setMaxWidth(Double.MAX_VALUE);
        jovem.setMaxWidth(Double.MAX_VALUE);
        Tema.exibir(encontro, e -> e.getTema() + " (" + e.getData() + ")");
        Tema.exibir(jovem, Jovem::getNome);
        encontro.setOnShowing(e -> Tema.atualizarItens(encontro, encontros.listarTodos()));
        jovem.setOnShowing(e -> Tema.atualizarItens(jovem, jovens.listarTodos()));
        Tema.atualizarItens(encontro, encontros.listarTodos());
        Tema.atualizarItens(jovem, jovens.listarTodos());
        dataRegistro.setValue(LocalDate.now());
        status.getSelectionModel().selectFirst();

        adicionarCampo("Encontro", encontro);
        adicionarCampo("Jovem", jovem);
        adicionarCampo("Data do registro", dataRegistro);
        adicionarCampo("Status", status);
    }

    @Override
    protected Node filtros() {
        return barraBusca("Jovem", "Encontro", "Status", "ID");
    }

    @Override
    protected void recarregar() {
        itens.setAll(sistema.listarTodos());
    }

    @Override
    protected void preencher(Presenca p) {
        Tema.atualizarItens(encontro, encontros.listarTodos());
        Tema.atualizarItens(jovem, jovens.listarTodos());
        encontro.setValue(p.getEncontro());
        jovem.setValue(p.getJovem());
        encontro.setDisable(true);
        jovem.setDisable(true);
        dataRegistro.setValue(p.getDataRegistro());
        status.setValue(p.getStatus());
    }

    @Override
    protected void limpar() {
        encontro.setDisable(false);
        jovem.setDisable(false);
        encontro.setValue(null);
        jovem.setValue(null);
        dataRegistro.setValue(LocalDate.now());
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
                case "Encontro" -> itens.setAll(sistema.listarTodos().stream()
                        .filter(p -> p.getEncontro().getTema().toLowerCase().contains(t)).toList());
                case "Status" -> itens.setAll(sistema.listarPorStatus(texto));
                default -> itens.setAll(sistema.procurar(texto));
            }
            sucesso(itens.size() + " presença(s) encontrada(s).");
        } catch (RegistroNaoEncontradoException e) {
            itens.clear();
            erro(e.getMessage());
        }
    }

    @Override
    protected void salvar() {
        try {
            Presenca atual = selecionado();
            if (atual == null && (encontro.getValue() == null || jovem.getValue() == null)) {
                throw new DadosInvalidosException("Escolha o encontro e o jovem.");
            }
            if (dataRegistro.getValue() == null) {
                throw new DadosInvalidosException("Informe a data do registro.");
            }
            if (status.getValue() == null) {
                throw new DadosInvalidosException("Escolha o status.");
            }
            if (atual == null) {
                sistema.cadastrar(new Presenca(UUID.randomUUID().toString().substring(0, 8), dataRegistro.getValue(),
                        status.getValue(), encontro.getValue(), jovem.getValue()));
                sucesso("Presença registrada.");
            } else {
                sistema.atualizar(atual.getId(), new Presenca(atual.getId(), dataRegistro.getValue(),
                        status.getValue(), atual.getEncontro(), atual.getJovem()));
                sucesso("Presença atualizada.");
            }
            recarregar();
            novoSemMensagem();
        } catch (DadosInvalidosException | RegistroJaExistenteException | RegistroNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }

    @Override
    protected void excluir() {
        Presenca atual = selecionado();
        if (atual == null) {
            erro("Selecione uma presença na tabela para excluir.");
            return;
        }
        if (!confirmar("Excluir a presença de " + atual.getJovem().getNome() + "?")) {
            return;
        }
        try {
            sistema.remover(atual.getId());
            recarregar();
            novoSemMensagem();
            sucesso("Presença excluída.");
        } catch (RegistroNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }
}
