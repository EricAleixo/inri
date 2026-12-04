package com.inri.system;

import com.inri.exceptions.UsuarioJaExistenteException;
import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoCoordenadorI;
import com.inri.model.Coordenador;
import com.inri.model.Jovem;

import java.util.ArrayList;
import java.util.List;

public class SistemaGerenciamentoCoordenador implements SistemaGerenciamentoCoordenadorI {
    private List<Coordenador> coordenadores;

    public SistemaGerenciamentoCoordenador(){
        this.coordenadores = new ArrayList<>();
    }

    @Override
    public Coordenador cadastrar(Coordenador coordenador) throws UsuarioJaExistenteException {
        for (Coordenador c : coordenadores) {
            if (c.getId().equals(coordenador.getId())) {
                throw new UsuarioJaExistenteException("Já existe um coordenador com o id: " + coordenador.getId());
            }
        }
        coordenadores.add(coordenador);
        return coordenador;
    }

    @Override
    public Coordenador atualizar(String id, Coordenador coordenadorParaAtualizar) throws UsuarioNaoEncontradoException {
        for (Coordenador c : coordenadores) {
            if (c.getId().equals(id)) {
                c.setNome(coordenadorParaAtualizar.getNome());
                c.setEmail(coordenadorParaAtualizar.getEmail());
                c.setTelefone(coordenadorParaAtualizar.getTelefone());
                return c;
            }
        }
        throw new UsuarioNaoEncontradoException("Coordenador de id: " + id+" não encontrado!");
    }

    @Override
    public Coordenador remover(String id) throws UsuarioNaoEncontradoException {
        for(Coordenador c : coordenadores){
            if(c.getId().equals(id)){
                coordenadores.remove(c);
                return c;
            }
        }
        throw new UsuarioNaoEncontradoException("Coordenador de id: " + id+" não encontrado!");
    }

    @Override
    public Coordenador procurar(String id) throws UsuarioNaoEncontradoException {
        for(Coordenador c : coordenadores){
            if(c.getId().equals(id)){
                return c;
            }
        }
        throw new UsuarioNaoEncontradoException("Coordenador de id: " + id+" não encontrado!");
    }

    @Override
    public Coordenador procurarPorNome(String nome) throws UsuarioNaoEncontradoException {
        for (Coordenador c : coordenadores) {
            if (c.getNome() != null && c.getNome().equalsIgnoreCase(nome)) {
                return c;
            }
        }
        throw new UsuarioNaoEncontradoException("Coordenador de nome: " + nome+" não encontrado!");
    }

    @Override
    public Coordenador procurarPorTelefone(String telefone) throws UsuarioNaoEncontradoException {
        for (Coordenador c : coordenadores) {
            if (c.getTelefone() != null && c.getTelefone().equals(telefone)) {
                return c;
            }
        }
        throw new UsuarioNaoEncontradoException("Coordenador de telefone: " + telefone+" não encontrado!");
    }

    @Override
    public Coordenador procurarPorEmail(String email) throws UsuarioNaoEncontradoException {
        for (Coordenador c : coordenadores) {
            if (c.getEmail() != null && c.getEmail().equalsIgnoreCase(email)) {
                return c;
            }
        }
        throw new UsuarioNaoEncontradoException("Coordenador de email: " + email+" não encontrado!");
    }

    @Override
    public List<Coordenador> listarTodos() {
        return coordenadores;
    }
}
