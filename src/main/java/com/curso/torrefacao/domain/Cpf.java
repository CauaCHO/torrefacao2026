package com.curso.torrefacao.domain;

public final class Cpf {
    private Cpf() {}

    public static String normalizar(String valor) {
        if (valor == null || !valor.matches("[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2}")) {
            throw new IllegalArgumentException("CPF inválido");
        }
        String digitos = valor.replace(".", "").replace("-", "");
        if (digitos.chars().distinct().count() == 1
                || calcularDigito(digitos, 9) != digitos.charAt(9) - '0'
                || calcularDigito(digitos, 10) != digitos.charAt(10) - '0') {
            throw new IllegalArgumentException("CPF inválido");
        }
        return digitos;
    }

    private static int calcularDigito(String cpf, int tamanho) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += (cpf.charAt(i) - '0') * (tamanho + 1 - i);
        }
        return (soma * 10 % 11) % 10;
    }
}
