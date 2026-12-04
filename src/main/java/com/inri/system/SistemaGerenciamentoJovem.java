package com.inri.system;

import com.inri.exceptions.UsuarioJaExistenteException;
import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoJovemI;
import com.inri.model.Jovem;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SistemaGerenciamentoJovem implements SistemaGerenciamentoJovemI {

    private List<Jovem> jovens;

    public SistemaGerenciamentoJovem() {
        this.jovens = new ArrayList<>();
    }

    @Override
    public Jovem cadastrar(Jovem jovem) throws UsuarioJaExistenteException {
        for (Jovem j : jovens) {
            if (j.getId().equals(jovem.getId())) {
                throw new UsuarioJaExistenteException("Já existe um jovem com o id: " + jovem.getId());
            }
        }
        jovens.add(jovem);
        return jovem;
    }

    @Override
    public Jovem atualizar(String id, Jovem jovemParaAtualizar) throws UsuarioNaoEncontradoException {
        for (Jovem j : jovens) {
            if (j.getId().equals(id)) {
                j.setNome(jovemParaAtualizar.getNome());
                j.setEmail(jovemParaAtualizar.getEmail());
                j.setTelefone(jovemParaAtualizar.getTelefone());
                j.setDataNascimento(jovemParaAtualizar.getDataNascimento());
                j.setEndereco(jovemParaAtualizar.getEndereco());
                j.setSituacao(jovemParaAtualizar.getSituacao());
                return j;
            }
        }
        throw new UsuarioNaoEncontradoException("Jovem não encontrado com o id: " + id);
    }

    @Override
    public Jovem remover(String id) throws UsuarioNaoEncontradoException {
        for(Jovem j : jovens){
            if(j.getId().equals(id)){
                jovens.remove(j);
                return j;
            }
        }
        throw new UsuarioNaoEncontradoException("Jovem não encontrado com o id: " + id);
    }

    @Override
    public Jovem procurar(String id) throws UsuarioNaoEncontradoException {
        for (Jovem j : jovens) {
            if (j.getId().equals(id)) {
                return j;
            }
        }
        throw new UsuarioNaoEncontradoException("Jovem não encontrado com o id: " + id);
    }

    @Override
    public Jovem procurarPorNome(String nome) throws UsuarioNaoEncontradoException {
        for (Jovem j : jovens) {
            if (j.getNome() != null && j.getNome().equalsIgnoreCase(nome)) {
                return j;
            }
        }
        throw new UsuarioNaoEncontradoException("Jovem não encontrado com o nome: " + nome);
    }

    @Override
    public Jovem procurarPorTelefone(String telefone) throws UsuarioNaoEncontradoException {
        for (Jovem j : jovens) {
            if (j.getTelefone() != null && j.getTelefone().equals(telefone)) {
                return j;
            }
        }
        throw new UsuarioNaoEncontradoException("Jovem não encontrado com o telefone: " + telefone);
    }

    @Override
    public Jovem procurarPorEmail(String email) throws UsuarioNaoEncontradoException {
        for (Jovem j : jovens) {
            if (j.getEmail() != null && j.getEmail().equalsIgnoreCase(email)) {
                return j;
            }
        }
        throw new UsuarioNaoEncontradoException("Jovem não encontrado com o email: " + email);
    }

    @Override
    public List<Jovem> listarTodos() {
        return jovens;
    }

    @Override
    public List<Jovem> listarPorSituacao(String situacao) {
        List<Jovem> resultado = new ArrayList<>();
        for (Jovem j : jovens) {
            if (j.getSituacao() != null && j.getSituacao().equalsIgnoreCase(situacao)) {
                resultado.add(j);
            }
        }
        return resultado;
    }

    @Override
    public List<Jovem> listarPorFaixaEtaria(int idadeMinima, int idadeMaxima) {
        List<Jovem> resultado = new ArrayList<>();

        Date hoje = new Date();
        int anoAtual = hoje.getYear() + 1900; // getYear() conta a partir de 1900
        int mesAtual = hoje.getMonth() + 1;   // getMonth() começa em 0
        int diaAtual = hoje.getDate();

        for (Jovem j : jovens) {
            if (j.getDataNascimento() == null) {
                continue;
            }

            int anoNasc = j.getDataNascimento().getYear();
            int mesNasc = j.getDataNascimento().getMonthValue();
            int diaNasc = j.getDataNascimento().getDayOfMonth();

            int idade = anoAtual - anoNasc;
            if (mesAtual < mesNasc || (mesAtual == mesNasc && diaAtual < diaNasc)) {
                idade--;
            }

            if (idade >= idadeMinima && idade <= idadeMaxima) {
                resultado.add(j);
            }
        }
        return resultado;
    }

    @Override
    public Jovem alterarSituacao(String id, String novaSituacao) throws UsuarioNaoEncontradoException {
        for (Jovem j : jovens) {
            if (j.getId().equals(id)) {
                j.setSituacao(novaSituacao);
                return j;
            }
        }
        throw new UsuarioNaoEncontradoException("Jovem não encontrado com o id: " + id);
    }
}
