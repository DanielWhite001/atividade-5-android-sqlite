package com.example.atividade5;

import java.util.ArrayList;
import java.util.List;

public final class ClienteRepositorio {
    private final List<Cliente> clientes = new ArrayList<>();
    private int proximoId = 1;

    public void adicionar(String nome, String telefone) {
        clientes.add(new Cliente(proximoId++, nome, telefone));
    }

    public List<Cliente> listar() {
        return new ArrayList<>(clientes);
    }
}
