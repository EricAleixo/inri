package com.inri.validator;

import java.time.LocalDate;
import java.time.Period;

public class DataNascimentoValidator {

    private static final int IDADE_MAXIMA = 120;

    private DataNascimentoValidator() {
    }

    public static boolean validar(LocalDate dataNascimento) {
        if (dataNascimento == null) {
            return false;
        }
        LocalDate hoje = LocalDate.now();
        return !dataNascimento.isAfter(hoje) && calcularIdade(dataNascimento) <= IDADE_MAXIMA;
    }
    
    public static boolean validarFaixaEtaria(LocalDate dataNascimento, int idadeMinima, int idadeMaxima) {
        if (!validar(dataNascimento)) {
            return false;
        }
        int idade = calcularIdade(dataNascimento);
        return idade >= idadeMinima && idade <= idadeMaxima;
    }

    public static int calcularIdade(LocalDate dataNascimento) {
        return Period.between(dataNascimento, LocalDate.now()).getYears();
    }
}
