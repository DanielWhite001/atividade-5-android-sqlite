package com.example.atividade5;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;

import java.util.ArrayList;
import java.util.List;

public final class ClienteDao {
    private final DbHelper helper;

    public ClienteDao(Context contexto) {
        this(new DbHelper(contexto));
    }

    ClienteDao(DbHelper helper) {
        this.helper = helper;
    }

    public void adicionar(String nome, String telefone) {
        ContentValues valores = new ContentValues();
        valores.put("nome", nome);
        valores.put("telefone", telefone);

        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            long id = db.insert("cliente", null, valores);
            if (id == -1) {
                throw new SQLiteException("Falha ao inserir cliente");
            }
        } finally {
            helper.close(); // Fecha o banco aberto pelo SQLiteOpenHelper.
        }
    }

    public List<Cliente> listar() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id, nome, telefone FROM cliente ORDER BY nome COLLATE NOCASE, id";
        try {
            SQLiteDatabase db = helper.getReadableDatabase();
            try (Cursor cursor = db.rawQuery(sql, null)) {
                int id = cursor.getColumnIndexOrThrow("id");
                int nome = cursor.getColumnIndexOrThrow("nome");
                int telefone = cursor.getColumnIndexOrThrow("telefone");
                while (cursor.moveToNext()) {
                    clientes.add(new Cliente(cursor.getInt(id), cursor.getString(nome),
                            cursor.getString(telefone)));
                }
            }
            return clientes;
        } finally {
            helper.close();
        }
    }
}
