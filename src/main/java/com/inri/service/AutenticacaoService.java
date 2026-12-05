package com.inri.service;

import com.inri.exceptions.EmailNaoEncontradoException;
import com.inri.exceptions.SenhaInvalidaException;
import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoCoordenadorI;
import com.inri.interfaces.SistemaGerenciamentoJovemI;
import com.inri.interfaces.SistemaGerenciamentoResponsavelI;
import com.inri.model.Usuario;
import com.inri.validator.EmailValidator;

public class AutenticacaoService {

    private final SistemaGerenciamentoJovemI jovens;
    private final SistemaGerenciamentoResponsavelI responsaveis;
    private final SistemaGerenciamentoCoordenadorI coordenadores;

    public AutenticacaoService(SistemaGerenciamentoJovemI jovens,
                               SistemaGerenciamentoResponsavelI responsaveis,
                               SistemaGerenciamentoCoordenadorI coordenadores) {
        this.jovens = jovens;
        this.responsaveis = responsaveis;
        this.coordenadores = coordenadores;
    }

    public Usuario autenticar(String email, String senha)
            throws EmailNaoEncontradoException, SenhaInvalidaException {
        if (!EmailValidator.validar(email)) {
            throw new EmailNaoEncontradoException("Informe um e-mail válido.");
        }
        if (senha == null || senha.isEmpty()) {
            throw new SenhaInvalidaException("Informe a senha.");
        }
        Usuario usuario = buscarPorEmail(EmailValidator.normalizar(email));
        if (!SenhaHash.confere(senha, usuario.getSenha())) {
            throw new SenhaInvalidaException("Senha incorreta.");
        }
        return usuario;
    }

    private Usuario buscarPorEmail(String email) throws EmailNaoEncontradoException {
        try {
            return jovens.procurarPorEmail(email);
        } catch (UsuarioNaoEncontradoException e) {
        }
        try {
            return responsaveis.procurarPorEmail(email);
        } catch (UsuarioNaoEncontradoException e) {
        }
        try {
            return coordenadores.procurarPorEmail(email);
        } catch (UsuarioNaoEncontradoException e) {
            throw new EmailNaoEncontradoException("Nenhuma conta encontrada com esse e-mail.");
        }
    }
}
