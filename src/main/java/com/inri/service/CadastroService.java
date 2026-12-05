package com.inri.service;

import com.inri.exceptions.DadosInvalidosException;
import com.inri.exceptions.EmailJaCadastradoException;
import com.inri.interfaces.SistemaGerenciamentoCoordenadorI;
import com.inri.interfaces.SistemaGerenciamentoJovemI;
import com.inri.interfaces.SistemaGerenciamentoResponsavelI;
import com.inri.model.Usuario;
import com.inri.validator.EmailValidator;
import com.inri.validator.NomeValidator;
import com.inri.validator.SenhaValidator;
import com.inri.validator.TelefoneValidator;

import java.util.ArrayList;
import java.util.List;

public class CadastroService {

    private final SistemaGerenciamentoJovemI jovens;
    private final SistemaGerenciamentoResponsavelI responsaveis;
    private final SistemaGerenciamentoCoordenadorI coordenadores;

    public CadastroService(SistemaGerenciamentoJovemI jovens,
                           SistemaGerenciamentoResponsavelI responsaveis,
                           SistemaGerenciamentoCoordenadorI coordenadores) {
        this.jovens = jovens;
        this.responsaveis = responsaveis;
        this.coordenadores = coordenadores;
    }

    public void validarDadosBasicos(String nome, String email, String telefone, String senha,
                                    boolean senhaObrigatoria) throws DadosInvalidosException {
        if (!NomeValidator.validar(nome)) {
            throw new DadosInvalidosException("Nome inválido: use apenas letras (2 a 100 caracteres).");
        }
        if (!EmailValidator.validar(email)) {
            throw new DadosInvalidosException("E-mail inválido.");
        }
        if (!TelefoneValidator.validar(telefone)) {
            throw new DadosInvalidosException("Telefone inválido: use DDD + número, ex.: (81) 99999-0000.");
        }
        boolean semSenha = senha == null || senha.isEmpty();
        if ((senhaObrigatoria || !semSenha) && !SenhaValidator.validar(senha)) {
            throw new DadosInvalidosException(
                    "Senha inválida: 8 a 64 caracteres, com maiúscula, minúscula e número, sem espaços.");
        }
    }

    public void verificarEmailLivre(String email, String idIgnorado) {
        List<Usuario> todos = new ArrayList<>();
        todos.addAll(jovens.listarTodos());
        todos.addAll(responsaveis.listarTodos());
        todos.addAll(coordenadores.listarTodos());
        for (Usuario u : todos) {
            if (u.getEmail() != null && u.getEmail().equalsIgnoreCase(email)
                    && !u.getId().equals(idIgnorado)) {
                throw new EmailJaCadastradoException("Já existe uma conta com o e-mail: " + email);
            }
        }
    }
}
