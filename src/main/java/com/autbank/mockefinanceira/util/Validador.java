package com.autbank.mockefinanceira.util;

public class Validador {

    public static boolean ehCnpjValido(String cnpj) {
        if (cnpj == null) return false;

        // Remove caracteres que não são números
        cnpj = cnpj.replaceAll("[^\\d]", "");

        // CNPJ deve ter 14 dígitos
        if (cnpj.length() != 14) return false;

        // Rejeita CNPJs com todos os dígitos iguais (ex: 11111111111111)
        if (cnpj.matches("(\\d)\\1{13}")) return false;

        try {
            int soma = 0;
            int peso = 5;

            // Calcula o primeiro dígito verificador
            for (int i = 0; i < 12; i++) {
                soma += (cnpj.charAt(i) - '0') * peso;
                peso = (peso == 2) ? 9 : peso - 1;
            }

            int digito1 = (soma % 11 < 2) ? 0 : 11 - (soma % 11);

            // Calcula o segundo dígito verificador
            soma = 0;
            peso = 6;

            for (int i = 0; i < 13; i++) {
                soma += (cnpj.charAt(i) - '0') * peso;
                peso = (peso == 2) ? 9 : peso - 1;
            }

            int digito2 = (soma % 11 < 2) ? 0 : 11 - (soma % 11);

            // Confere se os dígitos calculados são iguais aos do CNPJ
            return digito1 == (cnpj.charAt(12) - '0') &&
                    digito2 == (cnpj.charAt(13) - '0');

        } catch (Exception e) {
            return false;
        }
    }

    public static boolean ehCpfValido(String cpf) {
        if (cpf == null) return false;

        // Remove tudo que não for número
        cpf = cpf.replaceAll("\\D", "");

        // Tem que ter 11 dígitos
        if (cpf.length() != 11) return false;

        // Recusa sequências tipo "11111111111"
        if (cpf.matches("(\\d)\\1{10}")) return false;

        try {
            // Valida 1º dígito verificador
            int soma = 0;
            for (int i = 0; i < 9; i++) {
                soma += (cpf.charAt(i) - '0') * (10 - i);
            }
            int primeiroDigito = 11 - (soma % 11);
            if (primeiroDigito >= 10) primeiroDigito = 0;

            // Valida 2º dígito verificador
            soma = 0;
            for (int i = 0; i < 10; i++) {
                soma += (cpf.charAt(i) - '0') * (11 - i);
            }
            int segundoDigito = 11 - (soma % 11);
            if (segundoDigito >= 10) segundoDigito = 0;

            // Compara com os dígitos informados
            return primeiroDigito == (cpf.charAt(9) - '0') &&
                    segundoDigito == (cpf.charAt(10) - '0');

        } catch (Exception e) {
            return false;
        }
    }


}
