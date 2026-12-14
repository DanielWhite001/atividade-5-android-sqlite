package com.example.atividade5;

public final class ClienteValidador {
    private ClienteValidador() {}

    public static void validar(String nome, String telefone) throws DadosInvalidosException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new DadosInvalidosException("Informe o nome");
        }
        if (telefone == null || !telefone.matches("\\d{10,11}")) {
            throw new DadosInvalidosException("Telefone: 10 ou 11 números");
        }
    }
}
