package com.inri.validator;

public class SenhaValidator {

    private static final int TAMANHO_MINIMO = 8;
    private static final int TAMANHO_MAXIMO = 64;

    private SenhaValidator() {
    }

    /** Mínimo de 8 caracteres, sem espaços, com maiúscula, minúscula e dígito. */
    public static boolean validar(String senha) {
        if (senha == null || senha.length() < TAMANHO_MINIMO || senha.length() > TAMANHO_MAXIMO) {
            return false;
        }
        boolean maiuscula = false;
        boolean minuscula = false;
        boolean digito = false;
        for (char c : senha.toCharArray()) {
            if (Character.isWhitespace(c)) {
                return false;
            }
            if (Character.isUpperCase(c)) {
                maiuscula = true;
            } else if (Character.isLowerCase(c)) {
                minuscula = true;
            } else if (Character.isDigit(c)) {
                digito = true;
            }
        }
        return maiuscula && minuscula && digito;
    }
}
