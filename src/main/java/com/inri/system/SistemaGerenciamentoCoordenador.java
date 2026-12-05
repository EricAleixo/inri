package com.inri.system;

import com.inri.exceptions.EmailJaCadastradoException;
import com.inri.exceptions.UsuarioJaExistenteException;
import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoCoordenadorI;
import com.inri.model.Coordenador;
import com.inri.model.Encontro;
import com.inri.model.GrupoJovem;

import java.util.ArrayList;
import java.util.List;

public class SistemaGerenciamentoCoordenador implements SistemaGerenciamentoCoordenadorI {
    private List<Coordenador> coordenadores;

    private Runnable aoAlterar = () -> { };

    public void setAoAlterar(Runnable aoAlterar) {
        this.aoAlterar = aoAlterar;
    }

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
        verificarEmail(coordenador.getEmail(), null);
        coordenadores.add(coordenador);
        aoAlterar.run();
        return coordenador;
    }

    @Override
    public Coordenador atualizar(String id, Coordenador coordenadorParaAtualizar) throws UsuarioNaoEncontradoException {
        for (Coordenador c : coordenadores) {
            if (c.getId().equals(id)) {
                verificarEmail(coordenadorParaAtualizar.getEmail(), id);
                c.setNome(coordenadorParaAtualizar.getNome());
                if (coordenadorParaAtualizar.getSenha() != null) {
                    c.setSenha(coordenadorParaAtualizar.getSenha());
                }
                c.setEmail(coordenadorParaAtualizar.getEmail());
                c.setTelefone(coordenadorParaAtualizar.getTelefone());
                aoAlterar.run();
                return c;
            }
        }
        throw new UsuarioNaoEncontradoException("Coordenador de id: " + id+" não encontrado!");
    }

    @Override
    public Coordenador remover(String id) throws UsuarioNaoEncontradoException {
        for(Coordenador c : coordenadores){
            if(c.getId().equals(id)){
                if (c.getGrupos() != null) {
                    for (GrupoJovem g : c.getGrupos()) {
                        g.setCoordenador(null);
                    }
                }
                if (c.getEncontros() != null) {
                    for (Encontro e : c.getEncontros()) {
                        e.setCoordenador(null);
                    }
                }
                coordenadores.remove(c);
                aoAlterar.run();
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

    private void verificarEmail(String email, String idIgnorado) {
        for (Coordenador x : coordenadores) {
            if (x.getEmail() != null && x.getEmail().equalsIgnoreCase(email)
                    && !x.getId().equals(idIgnorado)) {
                throw new EmailJaCadastradoException("Já existe um coordenador com o e-mail: " + email);
            }
        }
    }

    @Override
    public List<Coordenador> listarTodos() {
        return coordenadores;
    }
}
