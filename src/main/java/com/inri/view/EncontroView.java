package com.inri.view;

import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

import com.inri.exceptions.DadosInvalidosException;
import com.inri.exceptions.RegistroJaExistenteException;
import com.inri.exceptions.RegistroNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoCoordenadorI;
import com.inri.interfaces.SistemaGerenciamentoEncontroI;
import com.inri.interfaces.SistemaGerenciamentoGrupoI;
import com.inri.model.Coordenador;
import com.inri.model.Encontro;
import com.inri.model.GrupoJovem;

import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class EncontroView extends CrudView<Encontro> {

    private static final Pattern HORARIO = Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d$");

    private final SistemaGerenciamentoEncontroI sistema;
    private final SistemaGerenciamentoGrupoI grupos;
    private final SistemaGerenciamentoCoordenadorI coordenadores;

    private final TextField tema = new TextField();
    private final DatePicker data = new DatePicker();
    private final TextField horario = new TextField();
    private final TextField local = new TextField();
    private final TextArea descricao = new TextArea();
    private final ComboBox<GrupoJovem> grupo = new ComboBox<>();
    private final ComboBox<Coordenador> coordenador = new ComboBox<>();

    public EncontroView(SistemaGerenciamentoEncontroI sistema, SistemaGerenciamentoGrupoI grupos,
                        SistemaGerenciamentoCoordenadorI coordenadores) {
        super("Encontros", "Agendamento e cancelamento de encontros do grupo");
        this.sistema = sistema;
        this.grupos = grupos;
        this.coordenadores = coordenadores;
        montar();
    }

    @Override
    protected List<TableColumn<Encontro, ?>> colunas() {
        return List.of(
                Tema.coluna("Tema", 180, Encontro::getTema),
                Tema.coluna("Data", 100, Encontro::getData),
                Tema.coluna("Horário", 70, Encontro::getHorario),
                Tema.coluna("Local", 140, Encontro::getLocal),
                Tema.coluna("Grupo", 130, e -> e.getGrupo() == null ? null : e.getGrupo().getNome()));
    }

    @Override
    protected void camposDoFormulario() {
        descricao.setPrefRowCount(3);
        descricao.setWrapText(true);
        data.setMaxWidth(Double.MAX_VALUE);
        grupo.setMaxWidth(Double.MAX_VALUE);
        coordenador.setMaxWidth(Double.MAX_VALUE);
        horario.setPromptText("19:30");
        Tema.exibir(grupo, GrupoJovem::getNome);
        Tema.exibir(coordenador, Coordenador::getNome);
        grupo.setOnShowing(e -> Tema.atualizarItens(grupo, grupos.listarTodos()));
        coordenador.setOnShowing(e -> Tema.atualizarItens(coordenador, coordenadores.listarTodos()));
        Tema.atualizarItens(grupo, grupos.listarTodos());
        Tema.atualizarItens(coordenador, coordenadores.listarTodos());

        adicionarCampo("Tema", tema);
        adicionarCampo("Data", data);
        adicionarCampo("Horário", horario);
        adicionarCampo("Local", local);
        adicionarCampo("Grupo", grupo);
        adicionarCampo("Coordenador", coordenador);
        adicionarCampo("Descrição", descricao);
    }

    @Override
    protected Node filtros() {
        return barraBusca("Tema", "Local", "ID");
    }

    @Override
    protected void recarregar() {
        itens.setAll(sistema.listarTodos());
    }

    @Override
    protected void preencher(Encontro e) {
        tema.setText(e.getTema());
        data.setValue(e.getData());
        horario.setText(e.getHorario());
        local.setText(e.getLocal());
        descricao.setText(e.getDescricao());
        Tema.atualizarItens(grupo, grupos.listarTodos());
        Tema.atualizarItens(coordenador, coordenadores.listarTodos());
        grupo.setValue(e.getGrupo());
        coordenador.setValue(e.getCoordenador());
    }

    @Override
    protected void limpar() {
        tema.clear();
        data.setValue(null);
        horario.clear();
        local.clear();
        descricao.clear();
        grupo.setValue(null);
        coordenador.setValue(null);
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
                case "Tema" -> itens.setAll(sistema.procurarPorTema(texto));
                case "Local" -> itens.setAll(sistema.procurarPorLocal(texto));
                default -> itens.setAll(sistema.procurar(texto));
            }
            sucesso(itens.size() + " encontro(s) encontrado(s).");
        } catch (RegistroNaoEncontradoException e) {
            itens.clear();
            erro(e.getMessage());
        }
    }

    @Override
    protected void salvar() {
        try {
            if (tema.getText().trim().length() < 2) {
                throw new DadosInvalidosException("Informe o tema do encontro.");
            }
            if (data.getValue() == null) {
                throw new DadosInvalidosException("Informe a data do encontro.");
            }
            if (!HORARIO.matcher(horario.getText().trim()).matches()) {
                throw new DadosInvalidosException("Horário inválido: use o formato HH:mm, ex.: 19:30.");
            }
            if (local.getText().trim().isEmpty()) {
                throw new DadosInvalidosException("Informe o local do encontro.");
            }
            if (grupo.getValue() == null) {
                throw new DadosInvalidosException("Escolha o grupo do encontro.");
            }
            if (coordenador.getValue() == null) {
                throw new DadosInvalidosException("Escolha o coordenador responsável.");
            }
            Encontro atual = selecionado();
            String id = atual == null ? UUID.randomUUID().toString().substring(0, 8) : atual.getId();
            Encontro dados = new Encontro(id, tema.getText().trim(), data.getValue(), horario.getText().trim(),
                    local.getText().trim(), descricao.getText().trim(), grupo.getValue(), coordenador.getValue(), null);
            if (atual == null) {
                sistema.cadastrar(dados);
                sucesso("Encontro agendado.");
            } else {
                sistema.atualizar(id, dados);
                sucesso("Encontro atualizado.");
            }
            recarregar();
            novoSemMensagem();
        } catch (DadosInvalidosException | RegistroJaExistenteException | RegistroNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }

    @Override
    protected void excluir() {
        Encontro atual = selecionado();
        if (atual == null) {
            erro("Selecione um encontro na tabela para excluir.");
            return;
        }
        int presencas = atual.getPresencas() == null ? 0 : atual.getPresencas().size();
        String aviso = presencas > 0 ? "\n" + presencas + " presença(s) registrada(s) também serão excluídas." : "";
        if (!confirmar("Excluir o encontro \"" + atual.getTema() + "\"?" + aviso)) {
            return;
        }
        try {
            sistema.remover(atual.getId());
            recarregar();
            novoSemMensagem();
            sucesso("Encontro excluído.");
        } catch (RegistroNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }
}
