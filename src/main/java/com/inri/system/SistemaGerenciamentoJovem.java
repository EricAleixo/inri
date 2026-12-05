package com.inri.system;

import com.inri.exceptions.EmailJaCadastradoException;
import com.inri.exceptions.UsuarioJaExistenteException;
import com.inri.exceptions.UsuarioNaoEncontradoException;
import com.inri.interfaces.SistemaGerenciamentoJovemI;
import com.inri.model.Jovem;
import com.inri.model.Participacao;
import com.inri.model.Presenca;
import com.inri.model.Responsavel;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

public class SistemaGerenciamentoJovem implements SistemaGerenciamentoJovemI {

    private List<Jovem> jovens;

    private Runnable aoAlterar = () -> { };

    public void setAoAlterar(Runnable aoAlterar) {
        this.aoAlterar = aoAlterar;
    }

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
        verificarEmail(jovem.getEmail(), null);
        jovens.add(jovem);
        if (jovem.getResponsavel() != null && jovem.getResponsavel().getJovens() != null
                && !jovem.getResponsavel().getJovens().contains(jovem)) {
            jovem.getResponsavel().getJovens().add(jovem);
        }
        aoAlterar.run();
        return jovem;
    }

    @Override
    public Jovem atualizar(String id, Jovem jovemParaAtualizar) throws UsuarioNaoEncontradoException {
        for (Jovem j : jovens) {
            if (j.getId().equals(id)) {
                verificarEmail(jovemParaAtualizar.getEmail(), id);
                j.setNome(jovemParaAtualizar.getNome());
                if (jovemParaAtualizar.getSenha() != null) {
                    j.setSenha(jovemParaAtualizar.getSenha());
                }
                trocarResponsavel(j, jovemParaAtualizar.getResponsavel());
                j.setEmail(jovemParaAtualizar.getEmail());
                j.setTelefone(jovemParaAtualizar.getTelefone());
                j.setDataNascimento(jovemParaAtualizar.getDataNascimento());
                j.setEndereco(jovemParaAtualizar.getEndereco());
                j.setSituacao(jovemParaAtualizar.getSituacao());
                aoAlterar.run();
                return j;
            }
        }
        throw new UsuarioNaoEncontradoException("Jovem não encontrado com o id: " + id);
    }

    @Override
    public Jovem remover(String id) throws UsuarioNaoEncontradoException {
        for(Jovem j : jovens){
            if(j.getId().equals(id)){
                trocarResponsavel(j, null);
                if (j.getPresencas() != null) {
                    for (Presenca p : new ArrayList<>(j.getPresencas())) {
                        p.getEncontro().getPresencas().remove(p);
                    }
                }
                if (j.getParticipacoes() != null) {
                    for (Participacao p : new ArrayList<>(j.getParticipacoes())) {
                        p.getEvento().getParticipacoes().remove(p);
                    }
                }
                if (j.getGrupo() != null) {
                    j.getGrupo().getJovens().remove(j);
                }
                jovens.remove(j);
                aoAlterar.run();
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

    private void verificarEmail(String email, String idIgnorado) {
        for (Jovem x : jovens) {
            if (x.getEmail() != null && x.getEmail().equalsIgnoreCase(email)
                    && !x.getId().equals(idIgnorado)) {
                throw new EmailJaCadastradoException("Já existe um jovem com o e-mail: " + email);
            }
        }
    }

    private void trocarResponsavel(Jovem jovem, Responsavel novo) {
        Responsavel antigo = jovem.getResponsavel();
        if (antigo == novo) {
            return;
        }
        if (antigo != null && antigo.getJovens() != null) {
            antigo.getJovens().remove(jovem);
        }
        jovem.setResponsavel(novo);
        if (novo != null && novo.getJovens() != null && !novo.getJovens().contains(jovem)) {
            novo.getJovens().add(jovem);
        }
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

        LocalDate hoje = LocalDate.now();

        for (Jovem j : jovens) {
            if (j.getDataNascimento() == null) {
                continue;
            }

            int idade = Period.between(j.getDataNascimento(), hoje).getYears();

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
                aoAlterar.run();
                return j;
            }
        }
        throw new UsuarioNaoEncontradoException("Jovem não encontrado com o id: " + id);
    }
}
