package com.inri.validator;

public class TelefoneValidator {

    private TelefoneValidator() {
    }

    public static String normalizar(String telefone) {
        if (telefone == null) {
            return null;
        }
        String digitos = telefone.replaceAll("\\D", "");
        if ((digitos.length() == 12 || digitos.length() == 13) && digitos.startsWith("55")) {
            digitos = digitos.substring(2);
        }
        return digitos;
    }
    
    public static boolean validar(String telefone) {
        String n = normalizar(telefone);
        if (n == null || (n.length() != 10 && n.length() != 11)) {
            return false;
        }
        if (n.charAt(0) == '0' || n.charAt(1) == '0') {
            return false;
        }
        char primeiro = n.charAt(2);
        if (n.length() == 11) {
            return primeiro == '9';
        }
        return primeiro >= '2' && primeiro <= '5';
    }
}
