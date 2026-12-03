package com.inri.model;

public class Coordenador extends Usuario {

    public Coordenador() {
    }

    public Coordenador(String id, String nome, String telefone, String email) {
        super(id, nome, email, telefone, null, null);
    }
}

