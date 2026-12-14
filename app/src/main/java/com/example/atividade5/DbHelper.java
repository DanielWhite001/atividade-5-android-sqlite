package com.example.atividade5;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public final class DbHelper extends SQLiteOpenHelper {
    static final String BANCO = "agenda.db";
    static final int VERSAO = 2;

    private static final String INDICE_NOME =
            "CREATE INDEX IF NOT EXISTS idx_cliente_nome ON cliente(nome COLLATE NOCASE, id)";

    public DbHelper(Context contexto) {
        this(contexto, BANCO);
    }

    // Os testes podem usar um arquivo separado da agenda do usuário.
    DbHelper(Context contexto, String arquivo) {
        super(contexto.getApplicationContext(), arquivo, null, VERSAO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE cliente ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome TEXT NOT NULL, "
                + "telefone TEXT NOT NULL)");
        db.execSQL(INDICE_NOME);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int antiga, int nova) {
        // A versão 1 já tem os três campos. A versão 2 acelera a consulta por nome.
        if (antiga < 2 && nova >= 2) {
            db.execSQL(INDICE_NOME);
        }
    }
}
