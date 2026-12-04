package com.inri.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Jovem extends Usuario {

    private LocalDate dataNascimento;
    private String endereco;
    private String situacao;

    private Responsavel responsavel;
    private GrupoJovem grupo;
    private List<Presenca> presencas;
    private List<Participacao> participacoes;

    public Jovem(LocalDate dataNascimento, String endereco, String situacao, Responsavel responsavel,
                 GrupoJovem grupo, List<Presenca> presencas, List<Participacao> participacoes) {
        this.dataNascimento = dataNascimento;
        this.endereco = endereco;
        this.situacao = situacao;
        this.responsavel = responsavel;
        this.grupo = grupo;
        this.presencas = new ArrayList<>();
        this.participacoes = new ArrayList<>();
    }

    public Jovem(String id, String nome, String email, String telefone, String senha, Perfil perfil,
                 LocalDate dataNascimento, String endereco, String situacao, Responsavel responsavel,
                 GrupoJovem grupo, List<Presenca> presencas, List<Participacao> participacoes) {
        super(id, nome, email, telefone, senha, perfil);
        this.dataNascimento = dataNascimento;
        this.endereco = endereco;
        this.situacao = situacao;
        this.responsavel = responsavel;
        this.grupo = grupo;
        this.presencas = presencas;
        this.participacoes = participacoes;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getSituacao() {
        return situacao;
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }

    public Responsavel getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(Responsavel responsavel) {
        this.responsavel = responsavel;
    }

    public GrupoJovem getGrupo() {
        return grupo;
    }

    public void setGrupo(GrupoJovem grupo) {
        this.grupo = grupo;
    }

    public List<Presenca> getPresencas() {
        return presencas;
    }

    public void setPresencas(List<Presenca> presencas) {
        this.presencas = presencas;
    }

    public List<Participacao> getParticipacoes() {
        return participacoes;
    }

    public void setParticipacoes(List<Participacao> participacoes) {
        this.participacoes = participacoes;
    }
}