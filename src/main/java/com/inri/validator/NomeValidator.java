package com.inri.validator;

import java.util.regex.Pattern;

public class NomeValidator {

    private static final int TAMANHO_MINIMO = 2;
    private static final int TAMANHO_MAXIMO = 100;
    // Letras (com acentos), espaços, apóstrofo e hífen.
    private static final Pattern PADRAO = Pattern.compile("^[\\p{L}]+(?:[ '\\-][\\p{L}]+)*$");

    private NomeValidator() {
    }

    public static boolean validar(String nome) {
        if (nome == null) {
            return false;
        }
        String valor = normalizar(nome);
        return valor.length() >= TAMANHO_MINIMO
                && valor.length() <= TAMANHO_MAXIMO
                && PADRAO.matcher(valor).matches();
    }

    /** Remove espaços nas pontas e colapsa espaços repetidos. */
    public static String normalizar(String nome) {
        return nome == null ? null : nome.trim().replaceAll("\\s+", " ");
    }
}
