package com.example.atividade5;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputLayout;

import java.util.Collections;

public class MainActivity extends AppCompatActivity {
    private final ClienteRepositorio repo = new ClienteRepositorio();
    private ClienteAdapter adapter;
    private EditText nome, telefone;
    private TextInputLayout campoNome, campoTelefone;
    private TextView total, vazio;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets area = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(area.left, area.top, area.right, area.bottom);
            return insets;
        });
        nome = findViewById(R.id.etNome);
        telefone = findViewById(R.id.etTelefone);
        campoNome = findViewById(R.id.campoNome);
        campoTelefone = findViewById(R.id.campoTelefone);
        total = findViewById(R.id.tvTotal);
        vazio = findViewById(R.id.tvVazio);

        RecyclerView lista = findViewById(R.id.rvClientes);
        lista.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ClienteAdapter(Collections.emptyList());
        lista.setAdapter(adapter);
        findViewById(R.id.btnSalvar).setOnClickListener(v -> salvar());
        telefone.setOnEditorActionListener((v, acao, evento) -> {
            if (acao != EditorInfo.IME_ACTION_DONE) return false;
            salvar();
            return true;
        });
        atualizarLista();
    }

    private void salvar() {
        String nomeDigitado = nome.getText().toString().trim();
        String numero = telefone.getText().toString().trim();
        campoNome.setError(null);
        campoTelefone.setError(null);
        try {
            ClienteValidador.validar(nomeDigitado, numero);
            repo.adicionar(nomeDigitado, numero);
        } catch (DadosInvalidosException erro) {
            TextInputLayout campo = nomeDigitado.isEmpty() ? campoNome : campoTelefone;
            campo.setError(erro.getMessage());
            return;
        }
        nome.setText("");
        telefone.setText("");
        nome.clearFocus();
        telefone.clearFocus();
        WindowCompat.getInsetsController(getWindow(), telefone).hide(WindowInsetsCompat.Type.ime());
        atualizarLista();
        Toast.makeText(this, R.string.salvo, Toast.LENGTH_SHORT).show();
    }

    private void atualizarLista() {
        adapter.atualizar(repo.listar());
        total.setText(String.valueOf(adapter.getItemCount()));
        vazio.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }
}
