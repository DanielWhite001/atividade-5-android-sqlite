package com.example.atividade5;

import static org.junit.Assert.*;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class ClienteDaoTest {
    private static final String TESTE = "agenda_teste.db";
    private Context contexto;

    @Before public void preparar() {
        contexto = InstrumentationRegistry.getInstrumentation().getTargetContext();
        contexto.deleteDatabase(TESTE);
    }

    @After public void limpar() { contexto.deleteDatabase(TESTE); }

    private ClienteDao novoDao() { return new ClienteDao(new DbHelper(contexto, TESTE)); }

    @Test public void reabreOrdenaEPreservaTextoLiteral() {
        ClienteDao dao = novoDao();
        assertTrue(dao.listar().isEmpty());
        dao.adicionar("Zeca", "71900000001");
        dao.adicionar("ana", "0133334444");
        dao.adicionar("D'Ávila'); DROP TABLE cliente; --", "71900000002");
        dao.adicionar("Ana", "71900000003");

        List<Cliente> clientes = novoDao().listar();
        assertEquals(4, clientes.size());
        assertEquals("ana", clientes.get(0).getNome());
        assertEquals("0133334444", clientes.get(0).getTelefone());
        assertEquals(2, clientes.get(0).getId());
        assertEquals(4, clientes.get(1).getId());
        assertEquals("D'Ávila'); DROP TABLE cliente; --", clientes.get(2).getNome());
        assertEquals("Zeca", clientes.get(3).getNome());
    }

    @Test public void migracaoConservaDadosECriaIndice() {
        try (SQLiteDatabase db = contexto.openOrCreateDatabase(TESTE, Context.MODE_PRIVATE, null)) {
            db.execSQL("CREATE TABLE cliente (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "nome TEXT NOT NULL, telefone TEXT NOT NULL)");
            db.execSQL("INSERT INTO cliente (nome, telefone) VALUES (?, ?)",
                    new Object[]{"Lia", "71900000004"});
            db.setVersion(1);
        }
        assertEquals("Lia", novoDao().listar().get(0).getNome());
        DbHelper helper = new DbHelper(contexto, TESTE);
        try {
            SQLiteDatabase db = helper.getReadableDatabase();
            assertEquals(2, db.getVersion());
            try (Cursor c = db.rawQuery("SELECT name FROM sqlite_master WHERE type='index' "
                    + "AND name='idx_cliente_nome'", null)) {
                assertTrue(c.moveToFirst());
            }
        } finally {
            helper.close();
        }
    }
}
