package com.inri.view;

import java.util.List;

import com.inri.interfaces.SistemaGerenciamentoCoordenadorI;
import com.inri.model.Coordenador;

import javafx.scene.Node;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;

public class CoordenadorView extends CrudView<Coordenador> {

    private final SistemaGerenciamentoCoordenadorI sistema;

    private final TextField nome = new TextField();
    private final TextField telefone = new TextField();
    private final TextField email = new TextField();

    public CoordenadorView(SistemaGerenciamentoCoordenadorI sistema) {
        super("Coordenadores", "Quem organiza os grupos, encontros e eventos");
        this.sistema = sistema;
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
        adicionarCampo("Nome", nome);
        adicionarCampo("Telefone", telefone);
        adicionarCampo("E-mail", email);
    }

    @Override
    protected Node filtros() {
        return barraBusca("Nome", "Telefone", "E-mail", "ID");
    }
}
