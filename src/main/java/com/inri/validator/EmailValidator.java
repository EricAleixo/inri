package com.inri.validator;

import java.util.regex.Pattern;

public class EmailValidator {

    private static final Pattern PADRAO = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)*\\.[A-Za-z]{2,}$");

    private EmailValidator() {
    }

    public static boolean validar(String email) {
        if (email == null) {
            return false;
        }
        String valor = email.trim();
        return valor.length() <= 254
                && !valor.contains("..")
                && PADRAO.matcher(valor).matches();
    }

    public static String normalizar(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
